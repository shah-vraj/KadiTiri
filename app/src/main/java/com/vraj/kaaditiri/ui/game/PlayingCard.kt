package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.domain.model.Card

@Composable
fun PlayingCard(
    card: Card,
    modifier: Modifier = Modifier,
    onClick: (Card) -> Unit = {}
) {
    Card(
        modifier = modifier
            .width(90.dp)
            .height(130.dp)
            .clickable(onClick = { onClick(card) })
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.rank.shortName(),
                    style = MaterialTheme.typography.titleMedium,
                    color = card.suit.color(),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = card.suit.symbol(),
                    style = MaterialTheme.typography.bodySmall,
                    color = card.suit.color()
                )
            }

            Text(
                text = card.suit.symbol(),
                style = MaterialTheme.typography.displayLarge,
                color = card.suit.color(),
                modifier = Modifier.align(Alignment.Center),
                fontSize = 48.sp
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .rotate(180f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.rank.shortName(),
                    style = MaterialTheme.typography.titleMedium,
                    color = card.suit.color(),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = card.suit.symbol(),
                    style = MaterialTheme.typography.bodySmall,
                    color = card.suit.color()
                )
            }
        }
    }
}

@Composable
fun DummyCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .width(90.dp)
            .height(130.dp)
            .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.txt_question_mark),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
