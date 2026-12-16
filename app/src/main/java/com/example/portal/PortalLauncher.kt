package com.example.portal

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.example.data.AppError

/**
 * Handles external browser launching and system Wi-Fi settings fallback safely.
 */
object PortalLauncher {

    fun openInExternalBrowser(context: Context, url: String): AppError? {
        if (PortalUrlValidator.validate(url) !is PortalValidationResult.Valid) {
            return AppError.InvalidPortalAddress
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            null
        } catch (_: Exception) {
            AppError.ExternalBrowserUnavailable
        }
    }

    fun openWifiSettings(context: Context): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
