package com.example.ui.manual

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppError
import com.example.data.SaveNetworkOutcome
import com.example.data.SavedNetworksRepository
import com.example.data.WifiConnectionState
import com.example.network.NetworkMonitor
import com.example.portal.PortalUrlValidator
import com.example.portal.PortalValidationResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.example.utils.AppPreferences

data class ManualPortalUiState(
    val urlInput: String = "",
    val networkNameInput: String = "",
    val suggestedHttpUrl: String? = null,
    val error: AppError? = null,
    val savedSuccessfully: Boolean = false,
    val isWifiConnected: Boolean = true,
)

sealed class ManualPortalEvent {
    data class OpenPortalUrl(val url: String, val title: String) : ManualPortalEvent()
}

class ManualPortalViewModel(
    private val repository: SavedNetworksRepository,
    private val networkMonitor: NetworkMonitor,
    private val appPreferences: AppPreferences? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManualPortalUiState())
    val uiState: StateFlow<ManualPortalUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ManualPortalEvent>()
    val events: SharedFlow<ManualPortalEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            networkMonitor.observeWifiState().collect { wifi ->
                _uiState.update {
                    it.copy(isWifiConnected = wifi is WifiConnectionState.Connected)
                }
            }
        }
    }

    fun onUrlChanged(value: String) {
        _uiState.update {
            it.copy(
                urlInput = value,
                suggestedHttpUrl = PortalUrlValidator.suggestHttpPrefixIfBareHost(value),
                error = null,
                savedSuccessfully = false,
            )
        }
    }

    fun onApplySuggestedHttpUrl() {
        val suggestion = _uiState.value.suggestedHttpUrl ?: return
        _uiState.update {
            it.copy(
                urlInput = suggestion,
                suggestedHttpUrl = null,
                error = null,
                savedSuccessfully = false,
            )
        }
    }

    fun onNetworkNameChanged(value: String) {
        _uiState.update {
            it.copy(
                networkNameInput = value,
                error = null,
                savedSuccessfully = false,
            )
        }
    }

    fun onOpenPortalClicked() {
        val current = _uiState.value
        if (!current.isWifiConnected) {
            _uiState.update { it.copy(error = AppError.WifiDisconnected) }
            return
        }

        when (val result = PortalUrlValidator.validate(current.urlInput)) {
            is PortalValidationResult.Valid -> {
                appPreferences?.saveLastPortalUrl(result.url)
                val title = current.networkNameInput.trim()
                viewModelScope.launch {
                    _events.emit(ManualPortalEvent.OpenPortalUrl(result.url, title))
                }
            }
            is PortalValidationResult.Invalid -> {
                _uiState.update { it.copy(error = result.error) }
            }
        }
    }

    fun onSaveNetworkClicked() {
        val current = _uiState.value
        when (val urlResult = PortalUrlValidator.validate(current.urlInput)) {
            is PortalValidationResult.Invalid -> {
                _uiState.update { it.copy(error = urlResult.error, savedSuccessfully = false) }
                return
            }
            is PortalValidationResult.Valid -> {
                val cleanName = current.networkNameInput.trim()
                if (cleanName.isEmpty()) {
                    _uiState.update {
                        it.copy(error = AppError.EmptyNetworkName, savedSuccessfully = false)
                    }
                    return
                }

                viewModelScope.launch {
                    when (val outcome = repository.addNetwork(cleanName, urlResult.url)) {
                        is SaveNetworkOutcome.Success -> {
                            _uiState.update {
                                it.copy(error = null, savedSuccessfully = true)
                            }
                        }
                        is SaveNetworkOutcome.Failure -> {
                            _uiState.update {
                                it.copy(error = outcome.error, savedSuccessfully = false)
                            }
                        }
                    }
                }
            }
        }
    }

    class Factory(
        private val repository: SavedNetworksRepository,
        private val networkMonitor: NetworkMonitor,
        private val appPreferences: AppPreferences? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ManualPortalViewModel(repository, networkMonitor, appPreferences) as T
        }
    }
}
