package com.example.utils

import com.example.R
import com.example.data.AppError
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorMessagesTest {

    @Test
    fun `all error variants map to expected Arabic string resources`() {
        assertEquals(R.string.error_wifi_disconnected, ErrorMessages.resolve(AppError.WifiDisconnected).messageRes)
        assertEquals(R.string.portal_not_detected_hint, ErrorMessages.resolve(AppError.CaptivePortalNotDetected).messageRes)
        assertEquals(
            R.string.error_portal_address_missing,
            ErrorMessages.resolve(AppError.PortalAddressMissing("Sky Net")).messageRes,
        )
        assertEquals(R.string.error_invalid_portal_url, ErrorMessages.resolve(AppError.InvalidPortalAddress).messageRes)
        assertEquals(R.string.webview_error_hint, ErrorMessages.resolve(AppError.LoginPageLoadFailed("timeout")).messageRes)
        assertEquals(R.string.error_network_unavailable, ErrorMessages.resolve(AppError.NetworkUnavailable).messageRes)
        assertEquals(R.string.error_restricted_network, ErrorMessages.resolve(AppError.UnsupportedOrRestrictedNetwork).messageRes)
        assertEquals(R.string.no_saved_networks, ErrorMessages.resolve(AppError.NoSavedNetworks).messageRes)
    }
}
