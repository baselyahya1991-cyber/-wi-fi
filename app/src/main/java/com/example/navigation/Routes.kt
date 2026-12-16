package com.example.navigation

import android.net.Uri

/**
 * Centralized route definitions for Navigation Compose.
 * Add new screen routes here when expanding the application in future versions.
 */
object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val MANUAL_PORTAL = "manual_portal"
    const val SAVED_NETWORKS = "saved_networks"
    const val SETTINGS = "settings"

    const val ARG_PORTAL_URL = "portalUrl"
    const val ARG_NETWORK_TITLE = "networkTitle"
    const val PORTAL_WEBVIEW = "portal_webview?$ARG_PORTAL_URL={$ARG_PORTAL_URL}&$ARG_NETWORK_TITLE={$ARG_NETWORK_TITLE}"

    fun portalWebViewRoute(portalUrl: String, networkTitle: String = ""): String {
        val encodedUrl = Uri.encode(portalUrl)
        val encodedTitle = Uri.encode(networkTitle)
        return "portal_webview?$ARG_PORTAL_URL=$encodedUrl&$ARG_NETWORK_TITLE=$encodedTitle"
    }
}
