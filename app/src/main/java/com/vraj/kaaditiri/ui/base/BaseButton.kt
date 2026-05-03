package com.vraj.kaaditiri.ui.base

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtAccentPressed
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtType

/**
 * Primary call site used across the app. The signature is kept stable for migration
 * purposes — defaults now match the redesign spec (56dp tall, 14dp radius, accent bg,
 * body-bold text, 120ms press-scale animation, 50% opacity when disabled/loading).
 *
 * For new code, prefer [KtButton] which exposes Primary/Secondary variants explicitly.
 */
@Composable
fun BaseButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = KtAccent,
    cornerRadius: Dp = 14.dp,
    textColor: Color = KtOnBg,
    textStyle: TextStyle = KtType.bodyBold,
    text: String,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onButtonClicked: @Composable () -> Unit
) {
    val triggerButtonClick = remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "button_press"
    )

    val resolvedBackground = when {
        !enabled || isLoading -> backgroundColor.copy(alpha = 0.5f)
        isPressed && backgroundColor == KtAccent -> KtAccentPressed
        else -> backgroundColor
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(56.dp)
            .fillMaxWidth()
            .scale(pressScale)
            .clip(RoundedCornerShape(cornerRadius))
            .background(resolvedBackground)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !isLoading
            ) { triggerButtonClick.value = true }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = textColor,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = textStyle,
                color = textColor
            )
        }
    }

    if (triggerButtonClick.value) {
        onButtonClicked()
        triggerButtonClick.value = false
    }
}

enum class KtButtonVariant { Primary, Secondary }

/**
 * New design-system button. Use this for screens being restyled — clearer than threading
 * background/border modifiers through [BaseButton]. Primary = accent fill, Secondary =
 * transparent with 1dp border.
 */
/**
 * Note: [onClick] is `@Composable` (not `() -> Unit`) so callers can invoke
 * `@Composable` helpers like `getAlertDialogDataFor(...)` directly, matching the
 * existing pattern used by [BaseButton]. The body uses a deferred trigger to bridge
 * the click event into a composition.
 */
@Composable
fun KtButton(
    text: String,
    onClick: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    variant: KtButtonVariant = KtButtonVariant.Primary,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val triggerClick = remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "kt_button_press"
    )

    val baseBg = when (variant) {
        KtButtonVariant.Primary -> if (isPressed) KtAccentPressed else KtAccent
        KtButtonVariant.Secondary -> if (isPressed) Color.White.copy(alpha = 0.04f) else Color.Transparent
    }
    val resolvedBg = if (!enabled || isLoading) baseBg.copy(alpha = 0.5f) else baseBg

    val borderModifier = if (variant == KtButtonVariant.Secondary) {
        Modifier.border(1.dp, KtOnBg.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
    } else Modifier

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(56.dp)
            .fillMaxWidth()
            .scale(pressScale)
            .clip(RoundedCornerShape(14.dp))
            .background(resolvedBg)
            .then(borderModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !isLoading
            ) { triggerClick.value = true }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = KtOnBg,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = KtType.bodyBold,
                color = KtOnBg
            )
        }
    }

    if (triggerClick.value) {
        onClick()
        triggerClick.value = false
    }
}
