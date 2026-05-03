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
import androidx.compose.ui.draw.rotate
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
 * In-game playing card. 90×130dp, white face, 8dp radius, top-left + bottom-right
 * (mirrored) rank/suit, large centered suit glyph.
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
            .width(90.dp)
            .height(130.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(KtCardFace)
            .border(1.dp, Color(0xFFE5E5E5), RoundedCornerShape(10.dp))
            .clickable { onClick(card) }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        // Top-left rank + suit
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Text(
                text = card.rank.shortName(),
                color = color,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 18.sp
            )
            Text(
                text = card.suit.symbol(),
                color = color,
                fontFamily = PoppinsFontFamily,
                fontSize = 14.sp,
                lineHeight = 14.sp
            )
        }

        // Center suit glyph
        Text(
            text = card.suit.symbol(),
            color = color,
            fontFamily = PoppinsFontFamily,
            fontSize = 48.sp,
            modifier = Modifier.align(Alignment.Center)
        )

        // Bottom-right mirror (rotated 180°)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .rotate(180f)
        ) {
            Text(
                text = card.rank.shortName(),
                color = color,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 18.sp
            )
            Text(
                text = card.suit.symbol(),
                color = color,
                fontFamily = PoppinsFontFamily,
                fontSize = 14.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun DummyCard(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(90.dp)
            .height(130.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "?",
                color = Color.White.copy(alpha = 0.45f),
                fontFamily = PoppinsFontFamily,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
