package com.vraj.kaaditiri.ui.game

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.components.Avatar
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.theme.KtFelt
import com.vraj.kaaditiri.ui.theme.KtHighlight
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtSurface2
import com.vraj.kaaditiri.ui.theme.KtType

@Composable
fun TableContent(
    uiState: GameUiState,
    isMyTurn: Boolean,
    currentUsername: String
) {
    val playedCardsMap = uiState.currentGameWithPlayer.toMap()
    val lazyListState = rememberLazyListState()

    val roundPlayerOrder = remember(
        uiState.participants,
        uiState.turn,
        uiState.currentGameWithPlayer
    ) {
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

    val currentGamePoints = remember(uiState.currentGameWithPlayer) {
        uiState.currentGameWithPlayer.sumOf { it.second.points() }
    }

    LaunchedEffect(uiState.currentGameWithPlayer.size) {
        if (uiState.currentGameWithPlayer.isNotEmpty()) {
            lazyListState.animateScrollToItem(uiState.currentGameWithPlayer.size - 1)
        } else {
            lazyListState.scrollToItem(0)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (isMyTurn)
                stringResource(R.string.txt_your_turn)
            else stringResource(R.string.txt_players_turn, uiState.getPlayerTurnName()),
            style = KtType.h3,
            color = if (isMyTurn) KtHighlight else KtOnBg,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 6.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(KtFelt)
                .border(2.dp, KtSurface2, RoundedCornerShape(20.dp))
        ) {
            // Inner padded content — felt outer keeps no padding so the score chip can
            // sit flush against the top-end corner.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                if (roundPlayerOrder.isEmpty()) {
                    Text(
                        text = stringResource(R.string.txt_table_empty),
                        style = KtType.h3,
                        color = KtOnBg.copy(alpha = 0.5f)
                    )
                } else {
                    LazyRow(
                        state = lazyListState,
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(roundPlayerOrder) { player ->
                            val card = playedCardsMap[player.userId]
                            val isActive = uiState.turn == player.userId
                            val isYou = player.username == currentUsername
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Avatar(
                                    profilePictureIndex = player.profilePicture,
                                    size = 42.dp,
                                    ringColor = if (isActive) KtHighlight else null,
                                    modifier = if (isActive) Modifier.pulse() else Modifier
                                )
                                card?.let {
                                    PlayingCard(card = it, onClick = { })
                                } ?: DummyCard()
                                Text(
                                    text = player.username,
                                    color = KtOnBg,
                                    style = if (isActive) KtType.bodyBold else KtType.caption,
                                    modifier = Modifier.alpha(if (isYou || isActive) 1f else 0.6f)
                                )
                            }
                        }
                    }
                }
            }

            if (currentGamePoints > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(topEnd = 20.dp, bottomStart = 16.dp))
                        .background(KtHighlight)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = currentGamePoints.toString(),
                        style = KtType.tabularBodyBold,
                        color = KtFelt
                    )
                }
            }
        }
    }
}

/**
 * 1.6s pulse on the highlighted player avatar — scale 1.0 → 1.06 → 1.0.
 */
@Composable
private fun Modifier.pulse(): Modifier {
    val transition = rememberInfiniteTransition(label = "your_turn_pulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    return this.scale(scale)
}
