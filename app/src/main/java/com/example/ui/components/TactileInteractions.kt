package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeutralSlateMuted
import com.example.ui.theme.SilverMetallicBorder
import com.example.ui.theme.StatusConnectedContainer
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceElevatedDark
import com.example.ui.theme.SurfacePressedDark
import com.example.ui.theme.TechBlueBright
import com.example.ui.theme.TechCyanAccent
import com.example.ui.theme.TechCyanSoft

/**
 * Represents the explicit interaction feedback state of a tactile control.
 */
enum class TactileVisualState {
    NORMAL,
    SELECTED,
    LOADING,
    SUCCESS,
    ERROR,
}

/**
 * Premium tactile button with immediate press compression, subtle elevation drop,
 * natural spring release, restrained ripple, and system-respecting haptic feedback.
 */
@Composable
fun TactilePrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    visualState: TactileVisualState = TactileVisualState.NORMAL,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current

    val isInteractive = enabled && visualState != TactileVisualState.LOADING

    val scale by animateFloatAsState(
        targetValue = if (isPressed && isInteractive) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tactilePrimaryScale",
    )

    val elevation by animateDpAsState(
        targetValue = when {
            !isInteractive -> 0.dp
            isPressed -> 1.dp
            else -> 6.dp
        },
        animationSpec = tween(durationMillis = 110),
        label = "tactilePrimaryElevation",
    )

    val targetContainer = when {
        !enabled -> SurfaceElevatedDark.copy(alpha = 0.55f)
        visualState == TactileVisualState.SUCCESS -> StatusConnectedGreen
        visualState == TactileVisualState.ERROR -> StatusErrorRed
        isPressed -> TechBlueBright
        else -> TechCyanAccent
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = tween(durationMillis = 120),
        label = "tactilePrimaryBg",
    )

    val contentColor = when {
        !enabled -> NeutralSlateMuted
        else -> Color.White
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.24f)),
                enabled = isInteractive,
                role = Role.Button,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onClick()
                },
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = elevation,
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (visualState) {
                TactileVisualState.LOADING -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.4.dp,
                        color = contentColor,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                TactileVisualState.SUCCESS -> {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                TactileVisualState.ERROR -> {
                    Icon(
                        imageVector = AppIcons.ErrorOutline,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                else -> Unit
            }
            content()
        }
    }
}

/**
 * Tactile secondary/outlined/surface button supporting normal, pressed, selected,
 * disabled, loading, success, and error states with smooth spring release.
 */
@Composable
fun TactileSurfaceButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    visualState: TactileVisualState = TactileVisualState.NORMAL,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current

    val isInteractive = enabled && visualState != TactileVisualState.LOADING

    val scale by animateFloatAsState(
        targetValue = if (isPressed && isInteractive) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tactileSurfaceScale",
    )

    val targetContainer = when {
        !enabled -> SurfaceCardDark.copy(alpha = 0.48f)
        visualState == TactileVisualState.SUCCESS -> StatusConnectedContainer
        visualState == TactileVisualState.ERROR -> StatusErrorContainer
        visualState == TactileVisualState.SELECTED -> SurfaceElevatedDark
        isPressed -> SurfacePressedDark
        else -> SurfaceCardDark.copy(alpha = 0.92f)
    }

    val targetBorder = when {
        !enabled -> SilverMetallicBorder.copy(alpha = 0.14f)
        visualState == TactileVisualState.SUCCESS -> StatusConnectedGreen.copy(alpha = 0.7f)
        visualState == TactileVisualState.ERROR -> StatusErrorRed.copy(alpha = 0.7f)
        visualState == TactileVisualState.SELECTED -> TechCyanAccent.copy(alpha = 0.75f)
        isPressed -> TechCyanSoft.copy(alpha = 0.65f)
        else -> SilverMetallicBorder
    }

    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = tween(durationMillis = 110),
        label = "tactileSurfaceBg",
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = tween(durationMillis = 110),
        label = "tactileSurfaceBorder",
    )

    val tonalElevation by animateDpAsState(
        targetValue = if (isPressed && isInteractive) 0.dp else 2.dp,
        animationSpec = tween(durationMillis = 100),
        label = "tactileSurfaceElevation",
    )

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = TechCyanSoft.copy(alpha = 0.22f)),
                enabled = isInteractive,
                role = Role.Button,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onClick()
                },
            ),
        shape = shape,
        color = containerColor,
        contentColor = if (enabled) MaterialTheme.colorScheme.onSurface else NeutralSlateMuted,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = tonalElevation,
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/**
 * Tactile 48.dp+ icon button with subtle compression and haptic tap feedback.
 */
@Composable
fun TactileIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = Color.Transparent,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = 0.74f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tactileIconScale",
    )

    val bg by animateColorAsState(
        targetValue = if (isPressed && enabled) {
            SurfaceElevatedDark.copy(alpha = 0.65f)
        } else {
            containerColor
        },
        animationSpec = tween(durationMillis = 100),
        label = "tactileIconBg",
    )

    Surface(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = TechCyanSoft.copy(alpha = 0.25f)),
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onClick()
                },
            ),
        shape = CircleShape,
        color = bg,
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

/**
 * Tactile clickable card for network items and list selections.
 */
@Composable
fun TactileClickableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    borderColor: Color = SilverMetallicBorder,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tactileCardScale",
    )

    val bg by animateColorAsState(
        targetValue = when {
            selected -> SurfaceElevatedDark
            isPressed && enabled -> SurfacePressedDark
            else -> SurfaceCardDark.copy(alpha = 0.92f)
        },
        animationSpec = tween(durationMillis = 110),
        label = "tactileCardBg",
    )

    val strokeColor by animateColorAsState(
        targetValue = when {
            selected -> TechCyanAccent
            isPressed && enabled -> TechCyanSoft.copy(alpha = 0.6f)
            else -> borderColor
        },
        animationSpec = tween(durationMillis = 110),
        label = "tactileCardBorder",
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = TechCyanSoft.copy(alpha = 0.2f)),
                enabled = enabled,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onClick()
                },
            ),
        shape = shape,
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, strokeColor),
        content = content,
    )
}
