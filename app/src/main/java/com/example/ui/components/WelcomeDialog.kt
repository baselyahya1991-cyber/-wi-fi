package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.NeutralSlateLight
import com.example.ui.theme.SilverMetallicBorder
import com.example.ui.theme.SilverMetallicLight
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.TechCyanAccent
import com.example.ui.theme.TechCyanSoft

@Composable
fun WelcomeGuideDialog(
    initialDontShowAgain: Boolean = false,
    onConfirm: (dontShowAgain: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var dontShowAgain by remember(initialDontShowAgain) {
        mutableStateOf(initialDontShowAgain)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("welcome_guide_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCardDark,
            border = BorderStroke(1.dp, SilverMetallicBorder),
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.splash_brand_logo),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(52.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.welcome_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = SilverMetallicLight,
                        )
                        Text(
                            text = stringResource(R.string.splash_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TechCyanSoft,
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.welcome_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.welcome_point_portal),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralSlateLight,
                    )
                    Text(
                        text = stringResource(R.string.welcome_point_speed),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralSlateLight,
                    )
                    Text(
                        text = stringResource(R.string.welcome_point_refresh),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralSlateLight,
                    )
                    Text(
                        text = stringResource(R.string.welcome_point_saved),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralSlateLight,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = TechCyanSoft.copy(alpha = 0.2f)),
                            onClick = { dontShowAgain = !dontShowAgain },
                        )
                        .padding(vertical = 4.dp)
                        .testTag("welcome_dont_show_checkbox_row"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = TechCyanAccent,
                            uncheckedColor = NeutralSlateLight,
                        ),
                        modifier = Modifier.testTag("welcome_dont_show_checkbox"),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.welcome_dont_show_again),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralSlateLight,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                TactilePrimaryButton(
                    onClick = { onConfirm(dontShowAgain) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welcome_confirm_button"),
                ) {
                    Text(
                        text = stringResource(R.string.welcome_confirm_button),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
