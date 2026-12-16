package com.example.utils

import android.content.Context
import com.example.portal.PortalUrlValidator
import com.example.portal.PortalValidationResult

interface AppPreferences {
    fun getLastPortalUrl(): String?
    fun saveLastPortalUrl(url: String)
    fun isWelcomeDialogDismissed(): Boolean
    fun setWelcomeDialogDismissed(dismissed: Boolean)
}

/**
 * Lightweight SharedPreferences store for non-sensitive UI preferences and
 * preserving the last valid discovered/opened captive portal URL across sessions.
 * Never stores usernames, passwords, recharge cards, or payment details.
 */
class SharedAppPreferences(context: Context) : AppPreferences {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    override fun getLastPortalUrl(): String? {
        val stored = prefs.getString(KEY_LAST_PORTAL_URL, null)?.trim().orEmpty()
        return if (stored.isNotEmpty() &&
            PortalUrlValidator.validate(stored) is PortalValidationResult.Valid
        ) {
            stored
        } else {
            null
        }
    }

    override fun saveLastPortalUrl(url: String) {
        val clean = url.trim()
        if (PortalUrlValidator.validate(clean) is PortalValidationResult.Valid) {
            prefs.edit().putString(KEY_LAST_PORTAL_URL, clean).apply()
        }
    }

    override fun isWelcomeDialogDismissed(): Boolean =
        prefs.getBoolean(KEY_HIDE_WELCOME_DIALOG, false)

    override fun setWelcomeDialogDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_WELCOME_DIALOG, dismissed).apply()
    }

    companion object {
        private const val PREFS_NAME = "wifi_assistant_prefs"
        private const val KEY_LAST_PORTAL_URL = "last_portal_url"
        private const val KEY_HIDE_WELCOME_DIALOG = "hide_welcome_dialog"
    }
}
