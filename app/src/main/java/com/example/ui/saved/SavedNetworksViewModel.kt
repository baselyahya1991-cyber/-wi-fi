package com.example.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppError
import com.example.data.SaveNetworkOutcome
import com.example.data.SavedNetwork
import com.example.data.SavedNetworksRepository
import com.example.data.WifiConnectionState
import com.example.network.NetworkMonitor
import com.example.portal.PortalUrlValidator
import com.example.portal.PortalValidationResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.example.utils.AppPreferences

data class SavedNetworksUiState(
    val networks: List<SavedNetwork> = emptyList(),
    val searchQuery: String = "",
    val isWifiConnected: Boolean = true,
    val activeError: AppError? = null,
    val editingNetwork: SavedNetwork? = null,
    val isAddDialogOpen: Boolean = false,
    val dialogError: AppError? = null,
    val networkPendingDelete: SavedNetwork? = null,
)

sealed class SavedNetworksEvent {
    data class OpenPortal(val url: String, val networkName: String) : SavedNetworksEvent()
}

@OptIn(ExperimentalCoroutinesApi::class)
class SavedNetworksViewModel(
    private val repository: SavedNetworksRepository,
    private val networkMonitor: NetworkMonitor,
    private val appPreferences: AppPreferences? = null,
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val _uiState = MutableStateFlow(SavedNetworksUiState())
    val uiState: StateFlow<SavedNetworksUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SavedNetworksEvent>()
    val events: SharedFlow<SavedNetworksEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensurePresetsSeeded()
        }

        viewModelScope.launch {
            combine(
                searchQueryFlow.flatMapLatest { query -> repository.observeNetworks(query) },
                networkMonitor.observeWifiState(),
            ) { networks, wifi ->
                networks to (wifi is WifiConnectionState.Connected)
            }.collect { (networks, isWifiConnected) ->
                _uiState.update {
                    it.copy(
                        networks = networks,
                        isWifiConnected = isWifiConnected,
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQueryFlow.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onOpenAddDialog() {
        _uiState.update {
            it.copy(
                isAddDialogOpen = true,
                editingNetwork = null,
                dialogError = null,
            )
        }
    }

    fun onOpenEditDialog(network: SavedNetwork) {
        _uiState.update {
            it.copy(
                isAddDialogOpen = true,
                editingNetwork = network,
                dialogError = null,
                activeError = null,
            )
        }
    }

    fun onDismissAddEditDialog() {
        _uiState.update {
            it.copy(
                isAddDialogOpen = false,
                editingNetwork = null,
                dialogError = null,
            )
        }
    }

    fun onSaveNetwork(name: String, portalUrl: String) {
        val editing = _uiState.value.editingNetwork
        viewModelScope.launch {
            val outcome = if (editing == null) {
                repository.addNetwork(name, portalUrl)
            } else {
                repository.updateNetwork(editing.id, name, portalUrl)
            }
            when (outcome) {
                is SaveNetworkOutcome.Success -> {
                    _uiState.update {
                        it.copy(
                            isAddDialogOpen = false,
                            editingNetwork = null,
                            dialogError = null,
                            activeError = null,
                        )
                    }
                }
                is SaveNetworkOutcome.Failure -> {
                    _uiState.update { it.copy(dialogError = outcome.error) }
                }
            }
        }
    }

    fun onRequestDelete(network: SavedNetwork) {
        _uiState.update { it.copy(networkPendingDelete = network) }
    }

    fun onDismissDelete() {
        _uiState.update { it.copy(networkPendingDelete = null) }
    }

    fun onConfirmDelete() {
        val target = _uiState.value.networkPendingDelete ?: return
        viewModelScope.launch {
            repository.deleteNetwork(target.id)
            _uiState.update { it.copy(networkPendingDelete = null) }
        }
    }

    fun onSelectNetworkToOpen(network: SavedNetwork) {
        val cleanUrl = network.portalUrl.trim()
        if (cleanUrl.isEmpty()) {
            _uiState.update {
                it.copy(activeError = AppError.PortalAddressMissing(network.name))
            }
            return
        }

        if (PortalUrlValidator.validate(cleanUrl) !is PortalValidationResult.Valid) {
            _uiState.update { it.copy(activeError = AppError.InvalidPortalAddress) }
            return
        }

        if (!_uiState.value.isWifiConnected) {
            _uiState.update { it.copy(activeError = AppError.WifiDisconnected) }
            return
        }

        appPreferences?.saveLastPortalUrl(cleanUrl)
        _uiState.update { it.copy(activeError = null) }
        viewModelScope.launch {
            _events.emit(SavedNetworksEvent.OpenPortal(cleanUrl, network.name))
        }
    }

    fun clearActiveError() {
        _uiState.update { it.copy(activeError = null) }
    }

    class Factory(
        private val repository: SavedNetworksRepository,
        private val networkMonitor: NetworkMonitor,
        private val appPreferences: AppPreferences? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SavedNetworksViewModel(repository, networkMonitor, appPreferences) as T
        }
    }
}
