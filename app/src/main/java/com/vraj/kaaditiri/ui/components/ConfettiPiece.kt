package com.vraj.kaaditiri.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtDanger
import com.vraj.kaaditiri.ui.theme.KtHighlight
import com.vraj.kaaditiri.ui.theme.KtSuccess

/**
 * Single confetti piece — an 8×12 rounded rect at a given rotation/colour.
 * The Results overlay composes 24 of these per spec.
 */
@Composable
fun ConfettiPiece(
    color: Color,
    rotationDegrees: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(rotationDegrees)
            .width(8.dp)
            .height(12.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(color)
    )
}

val ConfettiPalette = listOf(
    KtAccent,
    KtHighlight,
    KtSuccess,
    KtDanger,
    Color.White
)
