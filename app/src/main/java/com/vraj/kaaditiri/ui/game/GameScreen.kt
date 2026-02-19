package com.vraj.kaaditiri.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.User
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.viewmodel.MainViewModel
import com.vraj.kaaditiri.domain.model.Card as GameCard

@Composable
fun GameScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val user by viewModel.user.collectAsState()

    val myHand = uiState.playingCards[user.userId] ?: emptyList()
    val isMyTurn = uiState.turn == user.userId

    val sortedHand = remember(myHand) {
        myHand.sortedWith(compareBy({ it.suit }, { it.rank.value }))
    }
    val myScore = remember(uiState.winningCards) {
        viewModel.calculateScores(uiState.winningCards)[user.userId] ?: 0
    }

    HandleToast(viewModel)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameScreenTopBar(
                uiState = uiState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            DeclaredFriendsContent(
                friends = uiState.friendCards
            )

            CenterContent(
                uiState = uiState,
                currentUser = user,
                viewModel = viewModel,
                isMyTurn = isMyTurn,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            if (uiState.state != RoomDto.State.WAITING.name && uiState.state != RoomDto.State.NOT_READY.name) {
                GameScreenBottomBar(
                    cards = sortedHand,
                    score = myScore,
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        WinnerOverlay(
            isVisible = uiState.roundWinner != null,
            username = uiState.getRoundWinnerName(),
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun GameScreenTopBar(uiState: GameUiState, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            if (uiState.state != RoomDto.State.BIDDING.name) {
                Text(
                    text = stringResource(R.string.txt_current_bid, uiState.currentBid),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Text(
                text = stringResource(R.string.txt_room_and_code, uiState.roomCode),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        uiState.trumpSuit?.let {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.txt_trump_and_suit, it),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = stringResource(R.string.txt_highest_bidder, uiState.getBidWinnerName()),
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .widthIn(max = 200.dp)
                        .basicMarquee(repeatDelayMillis = 10000, initialDelayMillis = 2000)
                )
            }
        }
    }
}

@Composable
private fun DeclaredFriendsContent(friends: List<String>) {
    AnimatedVisibility(
        visible = friends.isNotEmpty(),
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        if (friends.isEmpty())
            return@AnimatedVisibility

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.txt_friends),
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = friends.joinToString(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun CenterContent(
    uiState: GameUiState,
    currentUser: User,
    viewModel: MainViewModel,
    isMyTurn: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when (uiState.state) {
            RoomDto.State.BIDDING.name -> {
                BiddingContent(
                    uiState = uiState,
                    currentUser = currentUser,
                    onBid = viewModel::placeBid,
                    onPass = viewModel::passBid
                )
            }

            RoomDto.State.VOTING.name -> {
                VotingContent(
                    uiState = uiState,
                    currentUser = currentUser,
                    onVote = viewModel::castVote
                )
            }

            RoomDto.State.TRUMP_SELECTION.name -> {
                TrumpSelectionContent(
                    uiState = uiState,
                    currentUser = currentUser,
                    onConfirm = viewModel::setTrumpSuitAndPlayer,
                    onError = { viewModel.showToast(AppToast.StringResource(it)) }
                )
            }

            else -> {
                TableContent(
                    uiState = uiState,
                    isMyTurn = isMyTurn
                )
            }
        }
    }
}

@Composable
private fun GameScreenBottomBar(
    cards: List<GameCard>,
    score: Int,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val selectedCard by viewModel.selectedCard.collectAsState()

    Column(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.txt_your_hand),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.txt_my_score, score),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .height(160.dp),
            horizontalArrangement = Arrangement.spacedBy((-45).dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(cards) { card ->
                val yOffset by animateDpAsState(
                    if (selectedCard == card) (-30).dp else 0.dp,
                    label = stringResource(R.string.lbl_card_lift)
                )

                PlayingCard(
                    card = card,
                    modifier = Modifier.offset(y = yOffset),
                    onClick = viewModel::onCardClicked
                )
            }
        }
    }
}

@Composable
private fun WinnerOverlay(
    isVisible: Boolean,
    username: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.padding(32.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.txt_winner),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = stringResource(R.string.txt_player_won_this_round, username),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
