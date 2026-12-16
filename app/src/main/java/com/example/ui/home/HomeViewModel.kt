package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppError
import com.example.data.PortalDetectionResult
import com.example.data.WifiConnectionState
import com.example.network.NetworkMonitor
import com.example.network.SpeedMeasurement
import com.example.network.SpeedMonitor
import com.example.network.WifiScanOutcome
import com.example.network.WifiScanner
import com.example.utils.AppPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val wifiState: WifiConnectionState = WifiConnectionState.Disconnected,
    val detectionResult: PortalDetectionResult = PortalDetectionResult.Idle,
    val activeError: AppError? = null,
    val speedMeasurement: SpeedMeasurement = SpeedMeasurement.Active(0L, 0L),
    val wifiScanOutcome: WifiScanOutcome = WifiScanOutcome.Idle,
    val showAvailableNetworks: Boolean = false,
    val lastSavedPortalUrl: String? = null,
    val showWelcomeDialog: Boolean = false,
)

sealed class HomeEvent {
    data class OpenPortalUrl(val url: String) : HomeEvent()
}

class HomeViewModel(
    private val networkMonitor: NetworkMonitor,
    private val speedMonitor: SpeedMonitor? = null,
    private val wifiScanner: WifiScanner? = null,
    private val appPreferences: AppPreferences? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            lastSavedPortalUrl = appPreferences?.getLastPortalUrl(),
            showWelcomeDialog = appPreferences?.let { !it.isWelcomeDialogDismissed() } ?: false,
        ),
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            networkMonitor.observeWifiState().collect { wifi ->
                _uiState.update { current ->
                    val resetDetection = if (wifi is WifiConnectionState.Disconnected) {
                        PortalDetectionResult.WifiDisconnected
                    } else if (current.detectionResult is PortalDetectionResult.WifiDisconnected) {
                        PortalDetectionResult.Idle
                    } else {
                        current.detectionResult
                    }
                    val clearedError = if (wifi is WifiConnectionState.Connected &&
                        current.activeError == AppError.WifiDisconnected
                    ) {
                        null
                    } else {
                        current.activeError
                    }
                    current.copy(
                        wifiState = wifi,
                        detectionResult = resetDetection,
                        activeError = clearedError,
                        // Always sync latest preserved portal URL without erasing it
                        lastSavedPortalUrl = appPreferences?.getLastPortalUrl()
                            ?: current.lastSavedPortalUrl,
                    )
                }
            }
        }

        if (speedMonitor != null) {
            viewModelScope.launch {
                speedMonitor.observeThroughput().collect { measurement ->
                    _uiState.update { it.copy(speedMeasurement = measurement) }
                }
            }
        }
    }

    /**
     * Opens the login portal manually at any time — even after successful authentication.
     * Preserves the last valid discovered portal URL and never disconnects Wi-Fi or clears credentials.
     */
    fun onOpenLoginPageClicked() {
        val currentWifi = _uiState.value.wifiState
        if (currentWifi !is WifiConnectionState.Connected) {
            _uiState.update {
                it.copy(
                    detectionResult = PortalDetectionResult.WifiDisconnected,
                    activeError = AppError.WifiDisconnected,
                )
            }
            return
        }

        val currentDetection = _uiState.value.detectionResult
        if (currentDetection is PortalDetectionResult.PortalFound) {
            preservePortalUrl(currentDetection.url)
            viewModelScope.launch {
                _events.emit(HomeEvent.OpenPortalUrl(currentDetection.url))
            }
            return
        }

        detectAndOptionallyOpen(openOnSuccess = true, fallbackToPreservedPortal = true)
    }

    fun onDetectNetworkPageClicked() {
        val currentWifi = _uiState.value.wifiState
        if (currentWifi !is WifiConnectionState.Connected) {
            _uiState.update {
                it.copy(
                    detectionResult = PortalDetectionResult.WifiDisconnected,
                    activeError = AppError.WifiDisconnected,
                )
            }
            return
        }
        detectAndOptionallyOpen(openOnSuccess = false, fallbackToPreservedPortal = false)
    }

    fun onRefreshNetworksClicked() {
        val scanner = wifiScanner ?: return
        if (_uiState.value.wifiScanOutcome is WifiScanOutcome.Scanning) return

        val connectedSsid = (_uiState.value.wifiState as? WifiConnectionState.Connected)?.ssid
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    wifiScanOutcome = WifiScanOutcome.Scanning,
                    showAvailableNetworks = true,
                )
            }
            val outcome = scanner.refreshNetworks(connectedSsid)
            _uiState.update {
                it.copy(
                    wifiScanOutcome = outcome,
                    showAvailableNetworks = true,
                )
            }
        }
    }

    fun onPermissionResultForScan(granted: Boolean) {
        if (granted) {
            onRefreshNetworksClicked()
        } else {
            _uiState.update {
                it.copy(
                    wifiScanOutcome = WifiScanOutcome.PermissionRequired,
                    showAvailableNetworks = true,
                )
            }
        }
    }

    fun toggleAvailableNetworksVisibility() {
        _uiState.update { it.copy(showAvailableNetworks = !it.showAvailableNetworks) }
    }

    fun onReopenSavedPortalClicked() {
        val currentWifi = _uiState.value.wifiState
        if (currentWifi !is WifiConnectionState.Connected) {
            _uiState.update { it.copy(activeError = AppError.WifiDisconnected) }
            return
        }
        val url = _uiState.value.lastSavedPortalUrl ?: appPreferences?.getLastPortalUrl() ?: return
        viewModelScope.launch {
            _events.emit(HomeEvent.OpenPortalUrl(url))
        }
    }

    fun onConfirmWelcomeDialog(dontShowAgain: Boolean) {
        appPreferences?.setWelcomeDialogDismissed(dontShowAgain)
        _uiState.update { it.copy(showWelcomeDialog = false) }
    }

    fun onDismissWelcomeDialog() {
        _uiState.update { it.copy(showWelcomeDialog = false) }
    }

    fun onShowWelcomeDialogRequested() {
        _uiState.update { it.copy(showWelcomeDialog = true) }
    }

    fun clearError() {
        _uiState.update { it.copy(activeError = null) }
    }

    private fun preservePortalUrl(url: String) {
        appPreferences?.saveLastPortalUrl(url)
        _uiState.update { it.copy(lastSavedPortalUrl = url) }
    }

    private fun detectAndOptionallyOpen(
        openOnSuccess: Boolean,
        fallbackToPreservedPortal: Boolean,
    ) {
        if (_uiState.value.detectionResult is PortalDetectionResult.Checking) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    detectionResult = PortalDetectionResult.Checking,
                    activeError = null,
                )
            }

            val result = networkMonitor.detectCaptivePortal()
            if (result is PortalDetectionResult.PortalFound) {
                preservePortalUrl(result.url)
            }

            _uiState.update {
                it.copy(
                    detectionResult = result,
                    activeError = if (result is PortalDetectionResult.WifiDisconnected) {
                        AppError.WifiDisconnected
                    } else {
                        null
                    },
                )
            }

            if (openOnSuccess) {
                when (result) {
                    is PortalDetectionResult.PortalFound -> {
                        _events.emit(HomeEvent.OpenPortalUrl(result.url))
                    }
                    PortalDetectionResult.AlreadyOnline,
                    is PortalDetectionResult.NotDetected, -> {
                        if (fallbackToPreservedPortal) {
                            val preserved = _uiState.value.lastSavedPortalUrl
                                ?: appPreferences?.getLastPortalUrl()
                            if (!preserved.isNullOrBlank()) {
                                _events.emit(HomeEvent.OpenPortalUrl(preserved))
                            }
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    class Factory(
        private val networkMonitor: NetworkMonitor,
        private val speedMonitor: SpeedMonitor,
        private val wifiScanner: WifiScanner,
        private val appPreferences: AppPreferences,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(
                networkMonitor = networkMonitor,
                speedMonitor = speedMonitor,
                wifiScanner = wifiScanner,
                appPreferences = appPreferences,
            ) as T
        }
    }
}
