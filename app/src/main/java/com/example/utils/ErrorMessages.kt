package com.example.utils

import androidx.annotation.StringRes
import com.example.R
import com.example.data.AppError

data class ErrorDisplay(
    @StringRes val messageRes: Int,
    val detail: String? = null,
)

/**
 * Maps domain [AppError] cases to localized Arabic string resources.
 */
object ErrorMessages {
    fun resolve(error: AppError): ErrorDisplay = when (error) {
        AppError.WifiDisconnected -> ErrorDisplay(R.string.error_wifi_disconnected)
        AppError.CaptivePortalNotDetected -> ErrorDisplay(R.string.portal_not_detected_hint)
        is AppError.PortalAddressMissing -> ErrorDisplay(
            messageRes = R.string.error_portal_address_missing,
            detail = error.networkName,
        )
        AppError.InvalidPortalAddress -> ErrorDisplay(R.string.error_invalid_portal_url)
        AppError.EmptyPortalAddress -> ErrorDisplay(R.string.error_empty_url)
        AppError.EmptyNetworkName -> ErrorDisplay(R.string.error_empty_network_name)
        AppError.DuplicateNetwork -> ErrorDisplay(R.string.error_duplicate_network)
        is AppError.LoginPageLoadFailed -> ErrorDisplay(
            messageRes = R.string.webview_error_hint,
            detail = error.detail,
        )
        AppError.NetworkUnavailable -> ErrorDisplay(R.string.error_network_unavailable)
        AppError.UnsupportedOrRestrictedNetwork -> ErrorDisplay(R.string.error_restricted_network)
        AppError.NoSavedNetworks -> ErrorDisplay(R.string.no_saved_networks)
        AppError.ExternalBrowserUnavailable -> ErrorDisplay(R.string.error_external_browser_failed)
    }
}
