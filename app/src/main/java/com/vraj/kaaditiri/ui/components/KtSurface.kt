package com.vraj.kaaditiri.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtSurface

/**
 * The redesign's standard card: dark elevated surface, optional 1dp hairline border.
 * Defaults match the spec — 14dp padding, 14dp radius.
 */
@Composable
fun KtCard(
    modifier: Modifier = Modifier,
    padding: Dp = 14.dp,
    radius: Dp = 14.dp,
    background: Color = KtSurface,
    bordered: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(background)
            .then(
                if (bordered) Modifier.border(1.dp, KtBorder, RoundedCornerShape(radius))
                else Modifier
            )
            .padding(padding)
    ) {
        content()
    }
}
