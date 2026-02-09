package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.model.ProfileUiState.Companion.getImageId
import com.vraj.kaaditiri.ui.theme.TableBackgroundColor
import com.vraj.kaaditiri.ui.theme.TableBorderColor
import com.vraj.kaaditiri.domain.model.Card as GameCard

@Composable
fun TableContent(
    uiState: GameUiState,
    isMyTurn: Boolean
) {
    val playedCardsMap = uiState.currentGameWithPlayer.toMap()
    val lazyListState = rememberLazyListState()

    val roundPlayerOrder = remember(uiState.participants, uiState.turn, uiState.currentGameWithPlayer) {
        val participants = uiState.participants
        if (participants.isEmpty()) return@remember emptyList()

        val roundStarterId = if (uiState.currentGameWithPlayer.isNotEmpty()) {
            uiState.currentGameWithPlayer.first().first
        } else {
            uiState.turn
        }

        roundStarterId?.let { starterId ->
            val startIndex = participants.indexOfFirst { it.userId == starterId }
            if (startIndex != -1) {
                participants.slice(startIndex until participants.size) +
                        participants.slice(0 until startIndex)
            } else {
                participants
            }
        } ?: participants
    }

    LaunchedEffect(uiState.currentGameWithPlayer.size) {
        if (uiState.currentGameWithPlayer.isNotEmpty()) {
            lazyListState.animateScrollToItem(uiState.currentGameWithPlayer.size - 1)
        } else {
            lazyListState.scrollToItem(0)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isMyTurn)
                stringResource(R.string.txt_your_turn)
            else stringResource(R.string.txt_players_turn, uiState.getPlayerTurnName()),
            style = MaterialTheme.typography.headlineMedium,
            color = if (isMyTurn) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .background(TableBackgroundColor, RoundedCornerShape(16.dp))
                .border(2.dp, TableBorderColor, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (roundPlayerOrder.isEmpty()) {
                Text(
                    stringResource(R.string.txt_table_empty),
                    color = Color.White.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                LazyRow(
                    state = lazyListState,
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    items(roundPlayerOrder) { player ->
                        val card = playedCardsMap[player.userId]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = getImageId(player.profilePicture)),
                                contentDescription = "User Avatar",
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape)
                                    .padding(5.dp)
                            )

                            card?.let {
                                PlayingCard(card = it, onClick = { })
                            } ?: DummyCard()

                            Text(
                                text = player.username,
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayingCard(
    card: GameCard,
    modifier: Modifier = Modifier,
    onClick: (GameCard) -> Unit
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
private fun DummyCard(modifier: Modifier = Modifier) {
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
