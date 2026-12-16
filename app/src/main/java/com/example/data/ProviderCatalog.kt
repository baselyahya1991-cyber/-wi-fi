package com.example.data

/**
 * Central catalog of initial/supported Wi-Fi hotspot providers.
 *
 * Developers can add new providers or supply official portal URLs here in future versions
 * without modifying UI, navigation, or core database logic.
 * Initial preset portal URLs remain intentionally blank until supplied by the developer or user.
 */
object ProviderCatalog {

    data class ProviderPreset(
        val presetKey: String,
        val displayName: String,
        val defaultPortalUrl: String = "",
    )

    val initialPresets: List<ProviderPreset> = listOf(
        ProviderPreset(
            presetKey = "newvision",
            displayName = "NewVision (نيوفيجن)",
            defaultPortalUrl = "",
        ),
        ProviderPreset(
            presetKey = "bin_saleh",
            displayName = "Bin Saleh (بن صالح)",
            defaultPortalUrl = "",
        ),
        ProviderPreset(
            presetKey = "sky_net",
            displayName = "Sky Net (سكاي نت)",
            defaultPortalUrl = "",
        ),
    )
}
