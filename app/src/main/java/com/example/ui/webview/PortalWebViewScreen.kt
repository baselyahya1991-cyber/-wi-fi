package com.example.ui.webview

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.http.SslError
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.network.NetworkMonitor
import com.example.portal.PortalLauncher
import com.example.portal.PortalUrlValidator
import com.example.portal.PortalValidationResult
import com.example.ui.components.AppIcons
import com.example.ui.components.NetLoginTopBar
import com.example.ui.components.TactileIconButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceButton
import com.example.ui.components.TechnicalBlueBackground
import com.example.ui.theme.MonoUrlTextStyle
import com.example.ui.theme.NeutralSlateLight
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.TechCyanAccent
import com.example.ui.theme.TechCyanSoft

/**
 * Displays the authentic MikroTik / hotspot login page inside a privacy-hardened WebView.
 * - Binds process traffic to the Wi-Fi network while visible so local hotspot URLs load
 *   even when mobile data is enabled, and unbinds cleanly on exit.
 * - Never injects JavaScript or reads/stores credentials, vouchers, or payment data.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PortalWebViewScreen(
    portalUrl: String,
    networkTitle: String,
    networkMonitor: NetworkMonitor,
    onNavigateHome: () -> Unit,
) {
    val context = LocalContext.current
    val isValidUrl = remember(portalUrl) {
        PortalUrlValidator.validate(portalUrl) is PortalValidationResult.Valid
    }

    var isLoading by remember { mutableStateOf(isValidUrl) }
    var currentDisplayUrl by remember { mutableStateOf(portalUrl) }
    var loadErrorDescription by remember {
        mutableStateOf<String?>(
            if (!isValidUrl) context.getString(R.string.error_invalid_portal_url) else null,
        )
    }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Bind app network traffic to Wi-Fi while this login screen is active
    DisposableEffect(networkMonitor) {
        networkMonitor.bindProcessToWifi(true)
        onDispose {
            networkMonitor.bindProcessToWifi(false)
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onNavigateHome()
        }
    }

    TechnicalBlueBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .testTag("portal_webview_screen"),
        ) {
            NetLoginTopBar(
                title = networkTitle.ifBlank { stringResource(R.string.webview_title) },
                onBackClick = onNavigateHome,
                trailingAction = {
                    Row {
                        TactileIconButton(
                            onClick = {
                                loadErrorDescription = null
                                webViewRef?.reload()
                            },
                            modifier = Modifier.testTag("webview_reload_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.btn_reload),
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        TactileIconButton(
                            onClick = { PortalLauncher.openInExternalBrowser(context, currentDisplayUrl) },
                            modifier = Modifier.testTag("webview_external_browser_button"),
                        ) {
                            Icon(
                                imageVector = AppIcons.OpenInBrowser,
                                contentDescription = stringResource(R.string.btn_open_external_browser),
                                tint = TechCyanSoft,
                            )
                        }
                    }
                },
            )

            // Current URL + privacy assurance strip
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCardDark.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, TechCyanAccent.copy(alpha = 0.25f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = currentDisplayUrl,
                        style = MonoUrlTextStyle,
                        color = TechCyanSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = StatusConnectedGreen,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.webview_privacy_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralSlateLight,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = TechCyanAccent,
                    trackColor = SurfaceCardDark,
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (isValidUrl && loadErrorDescription == null) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.apply {
                                    // Required by MikroTik login pages (e.g., md5.js CHAP challenge)
                                    javaScriptEnabled = true
                                    domStorageEnabled = false
                                    @Suppress("DEPRECATION")
                                    saveFormData = false
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    loadsImagesAutomatically = true
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                    builtInZoomControls = true
                                    displayZoomControls = false
                                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                }
                                CookieManager.getInstance().setAcceptCookie(true)
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean {
                                        val nextUrl = request?.url?.toString().orEmpty()
                                        val scheme = request?.url?.scheme?.lowercase()
                                        return if (scheme == "http" || scheme == "https") {
                                            currentDisplayUrl = nextUrl
                                            false
                                        } else {
                                            // Do not allow arbitrary custom/intent schemes inside WebView
                                            true
                                        }
                                    }

                                    override fun onPageStarted(
                                        view: WebView?,
                                        url: String?,
                                        favicon: Bitmap?,
                                    ) {
                                        isLoading = true
                                        loadErrorDescription = null
                                        if (!url.isNullOrBlank()) {
                                            currentDisplayUrl = url
                                        }
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?,
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            isLoading = false
                                            loadErrorDescription =
                                                error?.description?.toString()?.takeIf { it.isNotBlank() }
                                                    ?: context.getString(R.string.webview_error_title)
                                        }
                                    }

                                    override fun onReceivedSslError(
                                        view: WebView?,
                                        handler: SslErrorHandler?,
                                        error: SslError?,
                                    ) {
                                        // Never silently bypass SSL errors; cancel and let user open external browser
                                        handler?.cancel()
                                        isLoading = false
                                        loadErrorDescription =
                                            "شهادة الأمان (HTTPS) غير موثوقة لهذه الصفحة المحلية. يمكنك فتحها في المتصفح الخارجي إذا كانت من شبكتك الموثوقة."
                                    }
                                }
                                webViewRef = this
                                loadUrl(portalUrl)
                            }
                        },
                    )
                }

                if (loadErrorDescription != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("webview_error_card"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
                            border = BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.5f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = AppIcons.WarningAmber,
                                    contentDescription = null,
                                    tint = StatusErrorRed,
                                    modifier = Modifier.size(44.dp),
                                )
                                Text(
                                    text = stringResource(R.string.webview_error_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = loadErrorDescription.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TechCyanSoft,
                                )
                                Text(
                                    text = stringResource(R.string.webview_error_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralSlateLight,
                                )
                                if (isValidUrl) {
                                    TactilePrimaryButton(
                                        onClick = {
                                            loadErrorDescription = null
                                            isLoading = true
                                            webViewRef?.loadUrl(portalUrl)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("webview_retry_button"),
                                    ) {
                                        Text(stringResource(R.string.btn_reload))
                                    }
                                    TactileSurfaceButton(
                                        onClick = {
                                            PortalLauncher.openInExternalBrowser(context, portalUrl)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(stringResource(R.string.btn_open_external_browser))
                                    }
                                }
                                TactileSurfaceButton(
                                    onClick = onNavigateHome,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(stringResource(R.string.btn_back_home))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
