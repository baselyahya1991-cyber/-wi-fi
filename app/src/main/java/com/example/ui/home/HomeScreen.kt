package com.example.ui.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppError
import com.example.data.PortalDetectionResult
import com.example.data.WifiConnectionState
import com.example.network.ScannedWifiNetwork
import com.example.network.SpeedFormatter
import com.example.network.SpeedMeasurement
import com.example.network.WifiScanOutcome
import com.example.portal.PortalLauncher
import com.example.ui.components.AppIcons
import com.example.ui.components.TactileIconButton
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
import com.example.ui.theme.StatusConnectedContainer
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusPortalAmber
import com.example.ui.theme.StatusPortalContainer
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceElevatedDark
import com.example.ui.theme.TechCyanAccent
import com.example.ui.theme.TechCyanSoft
import com.example.utils.ErrorMessages

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    hasScanPermission: () -> Boolean,
    onOpenPortalWebView: (String) -> Unit,
    onNavigateToManualPortal: () -> Unit,
    onNavigateToSavedNetworks: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showScanPermissionRationale by remember { mutableStateOf(false) }

    val permissionsToRequest = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
        arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION)
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        )
    }

    val scanPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val fineGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val granted = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            fineGranted || coarseGranted
        } else {
            fineGranted
        }
        viewModel.onPermissionResultForScan(granted)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.OpenPortalUrl -> onOpenPortalWebView(event.url)
            }
        }
    }

    if (state.showWelcomeDialog) {
        WelcomeGuideDialog(
            onConfirm = { dontShowAgain ->
                viewModel.onConfirmWelcomeDialog(dontShowAgain)
            },
            onDismiss = {
                viewModel.onDismissWelcomeDialog()
            },
        )
    }

    if (showScanPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showScanPermissionRationale = false },
            containerColor = SurfaceCardDark,
            title = {
                Text(
                    text = stringResource(R.string.scan_permission_rationale_title),
                    color = SilverMetallicLight,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.scan_permission_rationale_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralSlateLight,
                )
            },
            confirmButton = {
                TactilePrimaryButton(
                    onClick = {
                        showScanPermissionRationale = false
                        scanPermissionLauncher.launch(permissionsToRequest)
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("confirm_scan_permission_button"),
                ) {
                    Text(stringResource(R.string.btn_allow_permission))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showScanPermissionRationale = false
                        viewModel.onPermissionResultForScan(false)
                    },
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }

    TechnicalBlueBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .testTag("home_screen"),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header with official logo emblem + app name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.splash_brand_logo),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(44.dp),
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall,
                                color = SilverMetallicLight,
                            )
                            Text(
                                text = stringResource(R.string.home_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralSlateMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    TactileIconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier.testTag("home_header_settings_icon"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.btn_settings),
                            tint = SilverMetallicLight,
                        )
                    }
                }

                // Wi-Fi Status & Refresh Networks Card
                WifiStatusCard(
                    wifiState = state.wifiState,
                    isScanning = state.wifiScanOutcome is WifiScanOutcome.Scanning,
                    onRefreshNetworksClick = {
                        if (hasScanPermission()) {
                            viewModel.onRefreshNetworksClicked()
                        } else {
                            showScanPermissionRationale = true
                        }
                    },
                    onOpenWifiSettings = { PortalLauncher.openWifiSettings(context) },
                )

                // Available Wi-Fi Networks List (when refreshed)
                AnimatedVisibility(
                    visible = state.showAvailableNetworks && state.wifiScanOutcome !is WifiScanOutcome.Idle,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    AvailableWifiNetworksCard(
                        scanOutcome = state.wifiScanOutcome,
                        onToggleVisibility = { viewModel.toggleAvailableNetworksVisibility() },
                        onRequestPermission = { showScanPermissionRationale = true },
                    )
                }

                // Compact Live Traffic Speed Card
                CompactSpeedCard(
                    wifiState = state.wifiState,
                    speedMeasurement = state.speedMeasurement,
                )

                // Detection Feedback Card
                AnimatedVisibility(
                    visible = state.detectionResult !is PortalDetectionResult.Idle || state.activeError != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    DetectionFeedbackCard(
                        detectionResult = state.detectionResult,
                        activeError = state.activeError,
                        onOpenPortalWebView = onOpenPortalWebView,
                        onOpenExternalBrowser = { url ->
                            PortalLauncher.openInExternalBrowser(context, url)
                        },
                        onGoManualIp = onNavigateToManualPortal,
                        onGoSavedNetworks = onNavigateToSavedNetworks,
                    )
                }

                // Primary Prominent CTA: Manual Captive Portal Login Button (always available)
                val primaryButtonState = when (state.detectionResult) {
                    is PortalDetectionResult.Checking -> TactileVisualState.LOADING
                    is PortalDetectionResult.PortalFound -> TactileVisualState.SUCCESS
                    else -> TactileVisualState.NORMAL
                }
                TactilePrimaryButton(
                    onClick = { viewModel.onOpenLoginPageClicked() },
                    visualState = primaryButtonState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("open_login_page_button"),
                ) {
                    if (state.detectionResult is PortalDetectionResult.Checking) {
                        Text(
                            text = stringResource(R.string.detecting_portal),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    } else {
                        Icon(
                            imageVector = AppIcons.Login,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.btn_open_login_page),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Subtle preserved portal indicator so user can see/reopen last portal URL anytime
                val preservedPortal = state.lastSavedPortalUrl
                if (!preservedPortal.isNullOrBlank()) {
                    TactileSurfaceButton(
                        onClick = { viewModel.onReopenSavedPortalClicked() },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preserved_portal_quick_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.saved_portal_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = NeutralSlateLight,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = preservedPortal,
                            style = MonoUrlTextStyle,
                            color = TechCyanSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Secondary Actions
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeActionButton(
                        title = stringResource(R.string.btn_detect_network_page),
                        icon = AppIcons.Radar,
                        onClick = { viewModel.onDetectNetworkPageClicked() },
                        testTag = "detect_network_button",
                        enabled = state.detectionResult !is PortalDetectionResult.Checking,
                        visualState = if (state.detectionResult is PortalDetectionResult.Checking) {
                            TactileVisualState.LOADING
                        } else {
                            TactileVisualState.NORMAL
                        },
                    )

                    HomeActionButton(
                        title = stringResource(R.string.btn_manual_ip),
                        icon = AppIcons.EditLocationAlt,
                        onClick = onNavigateToManualPortal,
                        testTag = "manual_ip_button",
                    )

                    HomeActionButton(
                        title = stringResource(R.string.btn_saved_networks),
                        icon = AppIcons.Bookmark,
                        onClick = onNavigateToSavedNetworks,
                        testTag = "saved_networks_button",
                    )

                    HomeActionButton(
                        title = stringResource(R.string.btn_settings),
                        icon = Icons.Rounded.Settings,
                        onClick = onNavigateToSettings,
                        testTag = "settings_button",
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = stringResource(R.string.developer_credit),
                    style = MaterialTheme.typography.labelMedium,
                    color = NeutralSlateMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}

@Composable
private fun WifiStatusCard(
    wifiState: WifiConnectionState,
    isScanning: Boolean,
    onRefreshNetworksClick: () -> Unit,
    onOpenWifiSettings: () -> Unit,
) {
    val isConnected = wifiState is WifiConnectionState.Connected
    val accentColor = when {
        wifiState !is WifiConnectionState.Connected -> StatusErrorRed
        wifiState.hasCaptivePortalCapability -> StatusPortalAmber
        else -> StatusConnectedGreen
    }
    val badgeBg = when {
        wifiState !is WifiConnectionState.Connected -> StatusErrorContainer
        wifiState.hasCaptivePortalCapability -> StatusPortalContainer
        else -> StatusConnectedContainer
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wifi_status_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark.copy(alpha = 0.94f)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = badgeBg,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isConnected) AppIcons.Wifi else AppIcons.WifiOff,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.wifi_status_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = NeutralSlateLight,
                    )
                    Text(
                        text = stringResource(
                            if (isConnected) R.string.wifi_connected else R.string.wifi_disconnected,
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = accentColor,
                    )
                }

                TactileSurfaceButton(
                    onClick = onRefreshNetworksClick,
                    visualState = if (isScanning) TactileVisualState.LOADING else TactileVisualState.NORMAL,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("refresh_networks_button"),
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = TechCyanSoft,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = TechCyanSoft,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_refresh_networks),
                        style = MaterialTheme.typography.labelMedium,
                        color = SilverMetallicLight,
                    )
                }
            }

            if (wifiState is WifiConnectionState.Connected) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevatedDark.copy(alpha = 0.72f),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = AppIcons.Router,
                                contentDescription = null,
                                tint = TechCyanSoft,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.wifi_ssid_label) + ":",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeutralSlateLight,
                            )
                            Text(
                                text = wifiState.ssid ?: "Wi-Fi",
                                style = MaterialTheme.typography.titleSmall,
                                color = SilverMetallicLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (wifiState.isSsidHidden) {
                            Text(
                                text = stringResource(R.string.wifi_ssid_hidden_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralSlateMuted,
                            )
                        }

                        val statusBadgeText = when {
                            wifiState.hasCaptivePortalCapability ->
                                stringResource(R.string.captive_portal_detected_badge)
                            wifiState.isValidated ->
                                stringResource(R.string.wifi_validated_badge)
                            else ->
                                stringResource(R.string.wifi_checking_badge)
                        }
                        val statusBadgeColor = when {
                            wifiState.hasCaptivePortalCapability -> StatusPortalAmber
                            wifiState.isValidated -> StatusConnectedGreen
                            else -> TechCyanSoft
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = statusBadgeColor,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = statusBadgeText,
                                style = MaterialTheme.typography.labelMedium,
                                color = statusBadgeColor,
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.wifi_disconnected_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralSlateLight,
                )
                TactileSurfaceButton(
                    onClick = onOpenWifiSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_wifi_settings_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Wifi,
                        contentDescription = null,
                        tint = SilverMetallicLight,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "فتح إعدادات الواي فاي",
                        color = SilverMetallicLight,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactSpeedCard(
    wifiState: WifiConnectionState,
    speedMeasurement: SpeedMeasurement,
) {
    val isConnected = wifiState is WifiConnectionState.Connected
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("speed_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, SilverMetallicBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = AppIcons.Speed,
                    contentDescription = null,
                    tint = TechCyanSoft,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.speed_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = SilverMetallicLight,
                )
            }

            when {
                !isConnected -> {
                    Text(
                        text = stringResource(R.string.speed_disconnected),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralSlateMuted,
                    )
                }
                speedMeasurement is SpeedMeasurement.Unavailable -> {
                    Text(
                        text = stringResource(R.string.speed_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralSlateMuted,
                    )
                }
                speedMeasurement is SpeedMeasurement.Active -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SpeedMetricTile(
                            label = stringResource(R.string.speed_download_label),
                            value = SpeedFormatter.formatBitsPerSecond(speedMeasurement.downloadBitsPerSec),
                            icon = AppIcons.ArrowDownward,
                            accent = StatusConnectedGreen,
                            modifier = Modifier.weight(1f),
                        )
                        SpeedMetricTile(
                            label = stringResource(R.string.speed_upload_label),
                            value = SpeedFormatter.formatBitsPerSecond(speedMeasurement.uploadBitsPerSec),
                            icon = AppIcons.ArrowUpward,
                            accent = TechCyanSoft,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = stringResource(R.string.speed_section_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralSlateMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeedMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceElevatedDark.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, NeutralBorderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeutralSlateMuted,
                )
                Text(
                    text = value,
                    style = MonoUrlTextStyle.copy(fontWeight = FontWeight.SemiBold),
                    color = SilverMetallicLight,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AvailableWifiNetworksCard(
    scanOutcome: WifiScanOutcome,
    onToggleVisibility: () -> Unit,
    onRequestPermission: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("available_networks_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark.copy(alpha = 0.94f)),
        border = BorderStroke(1.dp, SilverMetallicBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.available_networks_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = SilverMetallicLight,
                )
                TactileIconButton(onClick = onToggleVisibility) {
                    Icon(
                        imageVector = AppIcons.ExpandLess,
                        contentDescription = null,
                        tint = NeutralSlateLight,
                    )
                }
            }

            when (scanOutcome) {
                is WifiScanOutcome.Scanning -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = TechCyanAccent,
                        )
                        Text(
                            text = stringResource(R.string.refreshing_networks),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralSlateLight,
                        )
                    }
                }
                is WifiScanOutcome.PermissionRequired -> {
                    Text(
                        text = stringResource(R.string.scan_permission_denied_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusPortalAmber,
                    )
                    TactileSurfaceButton(
                        onClick = onRequestPermission,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(stringResource(R.string.btn_allow_permission))
                    }
                }
                is WifiScanOutcome.LocationServicesDisabled -> {
                    Text(
                        text = stringResource(R.string.scan_location_disabled_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusPortalAmber,
                    )
                }
                is WifiScanOutcome.WifiDisabled -> {
                    Text(
                        text = stringResource(R.string.scan_wifi_disabled_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusErrorRed,
                    )
                }
                is WifiScanOutcome.ScanFailed -> {
                    Text(
                        text = stringResource(R.string.error_restricted_network),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusErrorRed,
                    )
                }
                is WifiScanOutcome.Success -> {
                    if (scanOutcome.isThrottledOrCached) {
                        Text(
                            text = stringResource(R.string.scan_throttled_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusPortalAmber,
                        )
                    }
                    if (scanOutcome.networks.isEmpty()) {
                        Text(
                            text = stringResource(R.string.no_nearby_networks),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralSlateMuted,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            scanOutcome.networks.take(10).forEachIndexed { index, item ->
                                if (index > 0) {
                                    HorizontalDivider(color = NeutralBorderSubtle)
                                }
                                ScannedWifiRow(network = item)
                            }
                        }
                    }
                }
                WifiScanOutcome.Idle -> Unit
            }
        }
    }
}

@Composable
private fun ScannedWifiRow(network: ScannedWifiNetwork) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = AppIcons.SignalWifi4Bar,
            contentDescription = null,
            tint = if (network.isConnected) StatusConnectedGreen else TechCyanSoft,
            modifier = Modifier.size(18.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = network.ssid,
                style = MaterialTheme.typography.titleSmall,
                color = SilverMetallicLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${network.levelDbm} dBm",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralSlateMuted,
            )
        }
        if (network.isConnected) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = StatusConnectedContainer,
                border = BorderStroke(1.dp, StatusConnectedGreen.copy(alpha = 0.5f)),
            ) {
                Text(
                    text = stringResource(R.string.connected_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = StatusConnectedGreen,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        if (network.isSecured) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = NeutralSlateMuted,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
private fun DetectionFeedbackCard(
    detectionResult: PortalDetectionResult,
    activeError: AppError?,
    onOpenPortalWebView: (String) -> Unit,
    onOpenExternalBrowser: (String) -> Unit,
    onGoManualIp: () -> Unit,
    onGoSavedNetworks: () -> Unit,
) {
    when {
        detectionResult is PortalDetectionResult.PortalFound -> {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("portal_found_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StatusConnectedContainer),
                border = BorderStroke(1.dp, StatusConnectedGreen.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = StatusConnectedGreen,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.portal_detected_url),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Text(
                        text = detectionResult.url,
                        style = MonoUrlTextStyle,
                        color = TechCyanSoft,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TactilePrimaryButton(
                            onClick = { onOpenPortalWebView(detectionResult.url) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_detected_portal_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(text = stringResource(R.string.btn_open_portal))
                        }
                        TactileSurfaceButton(
                            onClick = { onOpenExternalBrowser(detectionResult.url) },
                            modifier = Modifier.testTag("open_detected_external_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                imageVector = AppIcons.OpenInBrowser,
                                contentDescription = stringResource(R.string.btn_open_external_browser),
                            )
                        }
                    }
                }
            }
        }

        detectionResult is PortalDetectionResult.AlreadyOnline -> {
            FeedbackGuidanceCard(
                title = stringResource(R.string.portal_already_online_title),
                message = stringResource(R.string.portal_already_online_hint),
                borderColor = TechCyanAccent,
                icon = Icons.Rounded.CheckCircle,
                iconColor = TechCyanAccent,
                onGoManualIp = onGoManualIp,
                onGoSavedNetworks = onGoSavedNetworks,
            )
        }

        detectionResult is PortalDetectionResult.NotDetected -> {
            FeedbackGuidanceCard(
                title = stringResource(R.string.portal_not_detected_title),
                message = stringResource(R.string.portal_not_detected_hint),
                borderColor = StatusPortalAmber,
                icon = AppIcons.WarningAmber,
                iconColor = StatusPortalAmber,
                onGoManualIp = onGoManualIp,
                onGoSavedNetworks = onGoSavedNetworks,
            )
        }

        activeError != null -> {
            val resolved = ErrorMessages.resolve(activeError)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StatusErrorContainer),
                border = BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = AppIcons.WarningAmber,
                        contentDescription = null,
                        tint = StatusErrorRed,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(resolved.messageRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedbackGuidanceCard(
    title: String,
    message: String,
    borderColor: Color,
    icon: ImageVector,
    iconColor: Color,
    onGoManualIp: () -> Unit,
    onGoSavedNetworks: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark.copy(alpha = 0.94f)),
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = NeutralSlateLight,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onGoManualIp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(text = stringResource(R.string.btn_manual_ip))
                }
                TextButton(
                    onClick = onGoSavedNetworks,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(text = stringResource(R.string.btn_saved_networks))
                }
            }
        }
    }
}

@Composable
private fun HomeActionButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true,
    visualState: TactileVisualState = TactileVisualState.NORMAL,
) {
    TactileSurfaceButton(
        onClick = onClick,
        enabled = enabled,
        visualState = visualState,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag(testTag),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = RoundedCornerShape(10.dp),
            color = TechCyanAccent.copy(alpha = 0.16f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TechCyanSoft,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = SilverMetallicLight,
            modifier = Modifier.weight(1f),
        )
    }
}
