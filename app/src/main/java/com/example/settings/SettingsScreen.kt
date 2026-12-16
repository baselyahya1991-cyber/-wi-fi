package com.example.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.AppIcons
import com.example.ui.components.NetLoginTopBar
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceButton
import com.example.ui.components.TactileVisualState
import com.example.ui.components.TechnicalBlueBackground
import com.example.ui.components.WelcomeGuideDialog
import com.example.ui.theme.MonoUrlTextStyle
import com.example.ui.theme.NeutralBorderSubtle
import com.example.ui.theme.NeutralSlateLight
import com.example.ui.theme.NeutralSlateMuted
import com.example.ui.theme.SilverMetallicBorder
import com.example.ui.theme.SilverMetallicLight
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.TechCyanAccent
import com.example.ui.theme.TechCyanSoft
import com.example.utils.AppPreferences
import com.example.utils.ContactChannelType
import com.example.utils.ContactLauncher

@Composable
fun SettingsScreen(
    appPreferences: AppPreferences,
    onNavigateHome: () -> Unit,
) {
    val context = LocalContext.current
    var showWelcomeGuide by remember { mutableStateOf(false) }
    var contactOpenError by remember { mutableStateOf(false) }

    if (showWelcomeGuide) {
        WelcomeGuideDialog(
            initialDontShowAgain = appPreferences.isWelcomeDialogDismissed(),
            onConfirm = { dontShowAgain ->
                appPreferences.setWelcomeDialogDismissed(dontShowAgain)
                showWelcomeGuide = false
            },
            onDismiss = { showWelcomeGuide = false },
        )
    }

    TechnicalBlueBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .testTag("settings_screen"),
        ) {
            NetLoginTopBar(
                title = stringResource(R.string.settings_title),
                onBackClick = onNavigateHome,
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SettingsSectionCard(
                        title = stringResource(R.string.settings_app_info_title),
                        icon = Icons.Rounded.Info,
                    ) {
                        SettingsInfoRow(
                            label = "الاسم",
                            value = stringResource(R.string.app_name),
                        )
                        HorizontalDivider(color = NeutralBorderSubtle)
                        SettingsInfoRow(
                            label = stringResource(R.string.settings_version_label),
                            value = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            isMonospace = true,
                        )
                        HorizontalDivider(color = NeutralBorderSubtle)
                        SettingsInfoRow(
                            label = stringResource(R.string.settings_package_label),
                            value = BuildConfig.APPLICATION_ID,
                            isMonospace = true,
                        )
                        HorizontalDivider(color = NeutralBorderSubtle)
                        SettingsInfoRow(
                            label = stringResource(R.string.settings_developer_label),
                            value = stringResource(R.string.developer_credit),
                        )
                    }

                    // Help & Welcome Guide Replay
                    SettingsSectionCard(
                        title = stringResource(R.string.settings_help_title),
                        icon = AppIcons.HelpOutline,
                    ) {
                        TactileSurfaceButton(
                            onClick = { showWelcomeGuide = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_show_welcome_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Icon(
                                imageVector = AppIcons.HelpOutline,
                                contentDescription = null,
                                tint = TechCyanSoft,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.settings_show_welcome_button),
                                style = MaterialTheme.typography.titleSmall,
                                color = SilverMetallicLight,
                            )
                        }
                    }

                    // Contact Us Section (Extensible: currently Facebook only)
                    SettingsSectionCard(
                        title = stringResource(R.string.contact_us_title),
                        icon = AppIcons.ContactSupport,
                    ) {
                        Text(
                            text = stringResource(R.string.contact_us_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralSlateMuted,
                        )

                        ContactLauncher.activeChannels.forEach { channel ->
                            if (channel.type == ContactChannelType.FACEBOOK) {
                                TactileSurfaceButton(
                                    onClick = {
                                        val opened = ContactLauncher.openFacebook(context)
                                        contactOpenError = !opened
                                    },
                                    visualState = if (contactOpenError) {
                                        TactileVisualState.ERROR
                                    } else {
                                        TactileVisualState.NORMAL
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("contact_facebook_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Public,
                                        contentDescription = null,
                                        tint = TechCyanAccent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.contact_facebook_action),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SilverMetallicLight,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = AppIcons.OpenInNew,
                                        contentDescription = null,
                                        tint = TechCyanSoft,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        if (contactOpenError) {
                            Text(
                                text = stringResource(R.string.contact_open_failed),
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusErrorRed,
                            )
                        }
                    }

                    SettingsSectionCard(
                        title = stringResource(R.string.settings_privacy_title),
                        icon = AppIcons.Security,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_privacy_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralSlateLight,
                        )
                    }

                    SettingsSectionCard(
                        title = stringResource(R.string.settings_permissions_title),
                        icon = AppIcons.VerifiedUser,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_permissions_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralSlateLight,
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    TactilePrimaryButton(
                        onClick = onNavigateHome,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("settings_back_home_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_back_home),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, SilverMetallicBorder),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TechCyanSoft,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SilverMetallicLight,
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsInfoRow(
    label: String,
    value: String,
    isMonospace: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = NeutralSlateLight,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = if (isMonospace) MonoUrlTextStyle else MaterialTheme.typography.titleSmall,
            color = SilverMetallicLight,
        )
    }
}
