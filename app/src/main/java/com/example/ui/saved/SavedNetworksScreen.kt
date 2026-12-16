package com.example.ui.saved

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppError
import com.example.data.SavedNetwork
import com.example.ui.components.AppIcons
import com.example.ui.components.NetLoginTopBar
import com.example.ui.components.TactileClickableCard
import com.example.ui.components.TactileIconButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceButton
import com.example.ui.components.TactileVisualState
import com.example.ui.components.TechnicalBlueBackground
import com.example.ui.theme.MonoUrlTextStyle
import com.example.ui.theme.NeutralSlateLight
import com.example.ui.theme.NeutralSlateMuted
import com.example.ui.theme.SilverMetallicBorder
import com.example.ui.theme.SilverMetallicLight
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusPortalAmber
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceElevatedDark
import com.example.ui.theme.TechBlueAbyss
import com.example.ui.theme.TechCyanAccent
import com.example.ui.theme.TechCyanSoft
import com.example.utils.ErrorMessages

@Composable
fun SavedNetworksScreen(
    viewModel: SavedNetworksViewModel,
    onOpenPortalUrl: (url: String, networkName: String) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SavedNetworksEvent.OpenPortal -> onOpenPortalUrl(event.url, event.networkName)
            }
        }
    }

    TechnicalBlueBackground {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.onOpenAddDialog() },
                    containerColor = TechCyanAccent,
                    contentColor = TechBlueAbyss,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("add_network_fab"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.btn_add_network),
                    )
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .testTag("saved_networks_screen"),
            ) {
                NetLoginTopBar(
                    title = stringResource(R.string.saved_networks_title),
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
                            .padding(horizontal = 20.dp),
                    ) {
                        // Search bar
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchQueryChanged,
                            placeholder = { Text(stringResource(R.string.search_networks_hint)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = TechCyanAccent,
                                )
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    TactileIconButton(
                                        onClick = { viewModel.onSearchQueryChanged("") },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "مسح البحث",
                                            tint = NeutralSlateLight,
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TechCyanAccent,
                                unfocusedBorderColor = TechCyanAccent.copy(alpha = 0.35f),
                                focusedContainerColor = SurfaceCardDark.copy(alpha = 0.85f),
                                unfocusedContainerColor = SurfaceCardDark.copy(alpha = 0.7f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_networks_input"),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Active error banner (e.g., missing portal URL or Wi-Fi disconnected)
                        if (state.activeError != null) {
                            val resolved = ErrorMessages.resolve(state.activeError!!)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("saved_networks_error_banner"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = StatusErrorContainer),
                                border = BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.6f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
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
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TactileIconButton(
                                        onClick = { viewModel.clearActiveError() },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.btn_cancel),
                                            tint = NeutralSlateLight,
                                        )
                                    }
                                }
                            }
                        }

                        if (state.networks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Bookmark,
                                        contentDescription = null,
                                        tint = TechCyanAccent.copy(alpha = 0.6f),
                                        modifier = Modifier.size(52.dp),
                                    )
                                    Text(
                                        text = stringResource(
                                            if (state.searchQuery.isNotBlank()) {
                                                R.string.no_search_results
                                            } else {
                                                R.string.no_saved_networks
                                            },
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NeutralSlateLight,
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(
                                    items = state.networks,
                                    key = { it.id },
                                ) { network ->
                                    SavedNetworkCard(
                                        network = network,
                                        onOpenClick = { viewModel.onSelectNetworkToOpen(network) },
                                        onEditClick = { viewModel.onOpenEditDialog(network) },
                                        onDeleteClick = { viewModel.onRequestDelete(network) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isAddDialogOpen) {
        AddEditNetworkDialog(
            editingNetwork = state.editingNetwork,
            error = state.dialogError,
            onDismiss = viewModel::onDismissAddEditDialog,
            onSave = viewModel::onSaveNetwork,
        )
    }

    val pendingDelete = state.networkPendingDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDelete,
            containerColor = SurfaceCardDark,
            title = { Text(stringResource(R.string.dialog_delete_title)) },
            text = {
                Text(
                    text = stringResource(R.string.dialog_delete_message, pendingDelete.name),
                    color = NeutralSlateLight,
                )
            },
            confirmButton = {
                TactilePrimaryButton(
                    onClick = viewModel::onConfirmDelete,
                    visualState = TactileVisualState.ERROR,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("confirm_delete_button"),
                ) {
                    Text(stringResource(R.string.btn_confirm_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::onDismissDelete,
                    modifier = Modifier.testTag("cancel_delete_button"),
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@Composable
private fun SavedNetworkCard(
    network: SavedNetwork,
    onOpenClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val hasPortalUrl = network.portalUrl.isNotBlank()

    TactileClickableCard(
        onClick = onOpenClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_network_card_${network.id}"),
        shape = RoundedCornerShape(18.dp),
        borderColor = if (hasPortalUrl) SilverMetallicBorder else StatusPortalAmber.copy(alpha = 0.45f),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevatedDark,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = AppIcons.Router,
                            contentDescription = null,
                            tint = if (hasPortalUrl) TechCyanSoft else StatusPortalAmber,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = network.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = SilverMetallicLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (hasPortalUrl) {
                        Text(
                            text = network.portalUrl,
                            style = MonoUrlTextStyle,
                            color = TechCyanSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.portal_address_missing),
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusPortalAmber,
                        )
                    }
                }
            }

            if (!hasPortalUrl) {
                Text(
                    text = stringResource(R.string.portal_address_missing_action),
                    style = MaterialTheme.typography.bodySmall,
                    color = NeutralSlateMuted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hasPortalUrl) {
                    TactilePrimaryButton(
                        onClick = onOpenClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_saved_network_${network.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_open_portal),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    TactileSurfaceButton(
                        onClick = onOpenClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_saved_network_${network.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_open_portal),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                TactileSurfaceButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("edit_saved_network_${network.id}"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.btn_edit),
                        tint = TechCyanSoft,
                        modifier = Modifier.size(18.dp),
                    )
                }

                TactileIconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_saved_network_${network.id}"),
                ) {
                    Icon(
                        imageVector = AppIcons.DeleteOutline,
                        contentDescription = stringResource(R.string.btn_delete),
                        tint = StatusErrorRed,
                    )
                }
            }
        }
    }
}

@Composable
private fun AddEditNetworkDialog(
    editingNetwork: SavedNetwork?,
    error: AppError?,
    onDismiss: () -> Unit,
    onSave: (name: String, portalUrl: String) -> Unit,
) {
    var name by remember(editingNetwork) { mutableStateOf(editingNetwork?.name.orEmpty()) }
    var portalUrl by remember(editingNetwork) { mutableStateOf(editingNetwork?.portalUrl.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCardDark,
        title = {
            Text(
                text = stringResource(
                    if (editingNetwork == null) R.string.dialog_add_network_title else R.string.dialog_edit_network_title,
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_network_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_network_name_input"),
                )
                OutlinedTextField(
                    value = portalUrl,
                    onValueChange = { portalUrl = it },
                    label = { Text(stringResource(R.string.field_portal_url)) },
                    placeholder = { Text("http://192.168.1.1") },
                    textStyle = MonoUrlTextStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_portal_url_input"),
                )
                if (error != null) {
                    val resolved = ErrorMessages.resolve(error)
                    Text(
                        text = stringResource(resolved.messageRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusErrorRed,
                    )
                }
            }
        },
        confirmButton = {
            TactilePrimaryButton(
                onClick = { onSave(name, portalUrl) },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier.testTag("dialog_save_network_button"),
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}
