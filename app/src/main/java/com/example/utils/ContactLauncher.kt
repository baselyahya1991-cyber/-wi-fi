package com.example.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

enum class ContactChannelType {
    FACEBOOK,
    WHATSAPP,
    PHONE,
    EMAIL,
}

data class ContactChannel(
    val type: ContactChannelType,
    val urlOrUri: String,
    val isEnabled: Boolean,
)

/**
 * Extensible contact-channel registry and launcher.
 * Currently activates Facebook only; WhatsApp, phone, and email can be enabled in
 * future updates by adding active entries to [activeChannels] without redesigning UI.
 */
object ContactLauncher {
    const val FACEBOOK_URL = "https://www.facebook.com/share/1A9NPKwE4C/"

    private val allChannels = listOf(
        ContactChannel(
            type = ContactChannelType.FACEBOOK,
            urlOrUri = FACEBOOK_URL,
            isEnabled = true,
        ),
    )

    val activeChannels: List<ContactChannel>
        get() = allChannels.filter { it.isEnabled }

    fun openFacebook(context: Context): Boolean {
        val uri = Uri.parse(FACEBOOK_URL)
        val facebookPackages = listOf("com.facebook.katana", "com.facebook.lite")

        for (pkg in facebookPackages) {
            if (isPackageInstalled(context, pkg)) {
                val appIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage(pkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (tryStartActivity(context, appIntent)) {
                    return true
                }
            }
        }

        val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(context, browserIntent)
    }

    private fun tryStartActivity(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
