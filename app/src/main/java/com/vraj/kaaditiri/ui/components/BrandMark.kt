package com.vraj.kaaditiri.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.PoppinsFontFamily

/**
 * Orange rounded-square brand mark with a centered spade glyph — the redesign's
 * in-app logo. Used on the auth screens and the onboarding welcome screen.
 *
 * Sized via [size]; radius and glyph scale proportionally so the mark looks right at
 * 76dp (auth) or 120dp (onboarding hero) without per-call tuning.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val radius = (size.value * 0.29f).dp
    val glyphSize = (size.value * 0.50f).sp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(elevation = 24.dp, shape = RoundedCornerShape(radius))
            .clip(RoundedCornerShape(radius))
            .background(KtAccent)
    ) {
        Text(
            text = "♠",
            color = KtOnBg,
            fontFamily = PoppinsFontFamily,
            fontSize = glyphSize
        )
    }
}
