package com.vraj.kaaditiri.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtCardFace
import com.vraj.kaaditiri.ui.theme.KtSuitBlack
import com.vraj.kaaditiri.ui.theme.KtSuitRed
import com.vraj.kaaditiri.ui.theme.PoppinsFontFamily

private val DEFAULT_W = 60.dp
private val DEFAULT_H = 84.dp

@Composable
fun KtPlayingCard(
    card: Card,
    modifier: Modifier = Modifier,
    width: Dp = DEFAULT_W,
    height: Dp = DEFAULT_H,
    onClick: ((Card) -> Unit)? = null
) {
    val color = when (card.suit) {
        Suit.HEARTS, Suit.DIAMONDS -> KtSuitRed
        Suit.CLUBS, Suit.SPADES -> KtSuitBlack
    }

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(6.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(KtCardFace)
            .then(if (onClick != null) Modifier.clickable { onClick(card) } else Modifier)
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Text(
                text = card.rank.shortName(),
                color = color,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 14.sp
            )
            Text(
                text = card.suit.symbol(),
                color = color,
                fontFamily = PoppinsFontFamily,
                fontSize = 12.sp,
                lineHeight = 12.sp
            )
        }
        Text(
            text = card.suit.symbol(),
            color = color,
            fontFamily = PoppinsFontFamily,
            fontSize = 26.sp,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun FaceDownCard(
    modifier: Modifier = Modifier,
    width: Dp = DEFAULT_W,
    height: Dp = DEFAULT_H
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(6.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.linearGradient(listOf(KtAccent, Color(0xFFB5430F)))
            )
    ) {
        Text(
            text = "♠",
            color = Color.White.copy(alpha = 0.3f),
            fontFamily = PoppinsFontFamily,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
