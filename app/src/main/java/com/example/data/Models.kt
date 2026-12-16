package com.example.data

/**
 * Domain model representing a locally saved Wi-Fi / MikroTik hotspot entry.
 */
data class SavedNetwork(
    val id: Long = 0L,
    val name: String,
    val portalUrl: String,
    val isPreset: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

/**
 * Current Wi-Fi connectivity status observed from Android ConnectivityManager.
 */
sealed class WifiConnectionState {
    data object Disconnected : WifiConnectionState()

    data class Connected(
        val ssid: String? = null,
        val isSsidHidden: Boolean = false,
        val hasCaptivePortalCapability: Boolean = false,
        val isValidated: Boolean = false,
        val advertisedPortalUrl: String? = null,
        val networkHandle: Long? = null,
    ) : WifiConnectionState()
}

enum class DetectionSource {
    ANDROID_ADVERTISED_API,
    HTTP_REDIRECT_PROBE,
}

/**
 * Outcome of automatic captive portal detection.
 */
sealed class PortalDetectionResult {
    data object Idle : PortalDetectionResult()
    data object Checking : PortalDetectionResult()
    data class PortalFound(
        val url: String,
        val source: DetectionSource,
    ) : PortalDetectionResult()
    data object AlreadyOnline : PortalDetectionResult()
    data class NotDetected(val error: AppError) : PortalDetectionResult()
    data object WifiDisconnected : PortalDetectionResult()
}

/**
 * Typed domain errors mapped to clear, actionable Arabic UI messages.
 */
sealed class AppError {
    data object WifiDisconnected : AppError()
    data object CaptivePortalNotDetected : AppError()
    data class PortalAddressMissing(val networkName: String? = null) : AppError()
    data object InvalidPortalAddress : AppError()
    data object EmptyPortalAddress : AppError()
    data object EmptyNetworkName : AppError()
    data object DuplicateNetwork : AppError()
    data class LoginPageLoadFailed(val detail: String? = null) : AppError()
    data object NetworkUnavailable : AppError()
    data object UnsupportedOrRestrictedNetwork : AppError()
    data object NoSavedNetworks : AppError()
    data object ExternalBrowserUnavailable : AppError()
}
