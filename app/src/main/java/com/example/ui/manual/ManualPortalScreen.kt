package com.example.ui.manual

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AppIcons
import com.example.ui.components.NetLoginTopBar
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceButton
import com.example.ui.components.TactileVisualState
import com.example.ui.components.TechnicalBlueBackground
import com.example.ui.theme.MonoUrlTextStyle
import com.example.ui.theme.NeutralSlateLight
import com.example.ui.theme.SilverMetallicLight
import com.example.ui.theme.StatusConnectedContainer
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.TechCyanAccent
import com.example.ui.theme.TechCyanSoft
import com.example.utils.ErrorMessages

@Composable
fun ManualPortalScreen(
    viewModel: ManualPortalViewModel,
    onOpenPortalUrl: (url: String, title: String) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ManualPortalEvent.OpenPortalUrl -> onOpenPortalUrl(event.url, event.title)
            }
        }
    }

    TechnicalBlueBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .testTag("manual_portal_screen"),
        ) {
            NetLoginTopBar(
                title = stringResource(R.string.manual_portal_title),
                onBackClick = onNavigateBack,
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
                    Text(
                        text = stringResource(R.string.manual_portal_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralSlateLight,
                    )

                    OutlinedTextField(
                        value = state.urlInput,
                        onValueChange = viewModel::onUrlChanged,
                        label = { Text(stringResource(R.string.manual_url_label)) },
                        placeholder = { Text(stringResource(R.string.manual_url_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = AppIcons.Link,
                                contentDescription = null,
                                tint = TechCyanAccent,
                            )
                        },
                        textStyle = MonoUrlTextStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { viewModel.onOpenPortalClicked() },
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TechCyanAccent,
                            unfocusedBorderColor = TechCyanAccent.copy(alpha = 0.4f),
                            focusedContainerColor = SurfaceCardDark.copy(alpha = 0.85f),
                            unfocusedContainerColor = SurfaceCardDark.copy(alpha = 0.7f),
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_url_input"),
                    )

                    // Optional explicit suggestion chip when user enters a bare IP/domain without scheme
                    val suggestedUrl = state.suggestedHttpUrl
                    AnimatedVisibility(visible = suggestedUrl != null) {
                        if (suggestedUrl != null) {
                            AssistChip(
                                onClick = { viewModel.onApplySuggestedHttpUrl() },
                                label = {
                                    Text(
                                        text = "استخدام $suggestedUrl",
                                        style = MonoUrlTextStyle,
                                    )
                                },
                                modifier = Modifier.testTag("apply_http_suggestion_chip"),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.networkNameInput,
                        onValueChange = viewModel::onNetworkNameChanged,
                        label = { Text(stringResource(R.string.manual_network_name_label)) },
                        placeholder = { Text(stringResource(R.string.manual_network_name_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = AppIcons.Router,
                                contentDescription = null,
                                tint = TechCyanAccent,
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TechCyanAccent,
                            unfocusedBorderColor = TechCyanAccent.copy(alpha = 0.4f),
                            focusedContainerColor = SurfaceCardDark.copy(alpha = 0.85f),
                            unfocusedContainerColor = SurfaceCardDark.copy(alpha = 0.7f),
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_name_input"),
                    )

                    if (state.error != null) {
                        val resolved = ErrorMessages.resolve(state.error!!)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("manual_error_card"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = StatusErrorContainer),
                            border = BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.6f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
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

                    if (state.savedSuccessfully) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("manual_saved_card"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = StatusConnectedContainer),
                            border = BorderStroke(1.dp, StatusConnectedGreen.copy(alpha = 0.6f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusConnectedGreen,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.manual_saved_success),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }

                    TactilePrimaryButton(
                        onClick = { viewModel.onOpenPortalClicked() },
                        visualState = if (state.error != null) {
                            TactileVisualState.ERROR
                        } else {
                            TactileVisualState.NORMAL
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("open_manual_portal_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_open_entered_address),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    TactileSurfaceButton(
                        onClick = { viewModel.onSaveNetworkClicked() },
                        visualState = when {
                            state.savedSuccessfully -> TactileVisualState.SUCCESS
                            state.error != null -> TactileVisualState.ERROR
                            else -> TactileVisualState.NORMAL
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_manual_portal_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.BookmarkAdd,
                            contentDescription = null,
                            tint = TechCyanSoft,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_save_address),
                            style = MaterialTheme.typography.titleSmall,
                            color = SilverMetallicLight,
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark.copy(alpha = 0.78f)),
                        border = BorderStroke(1.dp, TechCyanAccent.copy(alpha = 0.2f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.manual_examples_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = TechCyanSoft,
                            )
                            Text(
                                text = stringResource(R.string.manual_examples_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralSlateLight,
                            )
                        }
                    }
                }
            }
        }
    }
}
