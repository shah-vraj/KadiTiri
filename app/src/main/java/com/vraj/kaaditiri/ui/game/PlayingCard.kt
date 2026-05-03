package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.theme.KtCardFace
import com.vraj.kaaditiri.ui.theme.KtSuitBlack
import com.vraj.kaaditiri.ui.theme.KtSuitRed
import com.vraj.kaaditiri.ui.theme.PoppinsFontFamily

/**
 * Existing in-game playing card. Restyled per the redesign tokens (60×84dp white face,
 * 8dp radius, 6dp shadow, top-left rank/suit + centered suit glyph).
 */
@Composable
fun PlayingCard(
    card: Card,
    modifier: Modifier = Modifier,
    onClick: (Card) -> Unit = {}
) {
    val color = when (card.suit) {
        Suit.HEARTS, Suit.DIAMONDS -> KtSuitRed
        Suit.CLUBS, Suit.SPADES -> KtSuitBlack
    }

    Box(
        modifier = modifier
            .width(60.dp)
            .height(84.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(KtCardFace)
            .clickable { onClick(card) }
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
fun DummyCard(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(60.dp)
            .height(84.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "?",
                color = Color.White.copy(alpha = 0.45f),
                fontFamily = PoppinsFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
