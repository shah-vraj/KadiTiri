package com.vraj.kaaditiri.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSuitRed
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtType

@Composable
fun SuitPickTile(
    suit: Suit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val border = if (selected) 2.dp else 1.dp
    val borderColor = if (selected) KtAccent else KtBorder
    val labelColor = if (selected) KtAccent else KtOnBgMuted
    // Suit glyphs sit on the dark surface here, so we use red for hearts/diamonds and
    // white for clubs/spades. The black-on-white treatment lives on the card face.
    val glyphColor = when (suit) {
        Suit.HEARTS, Suit.DIAMONDS -> KtSuitRed
        Suit.CLUBS, Suit.SPADES -> KtOnBg
    }

    Column(
        modifier = modifier
            .height(88.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(KtSurface)
            .border(border, borderColor, RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = suit.symbol(),
                fontSize = 42.sp,
                color = glyphColor
            )
            Text(
                text = suit.name.lowercase().replaceFirstChar { it.uppercase() },
                style = KtType.caption,
                color = labelColor
            )
        }
    }
}
