package com.vraj.kaaditiri.ui.game

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.viewmodel.MainViewModel
import com.vraj.kaaditiri.domain.model.Card as GameCard

@Composable
fun GameScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val currentUser by viewModel.username.collectAsState()

    val myHand = uiState.playingCards[currentUser] ?: emptyList()
    val isMyTurn = uiState.turn == currentUser

    val sortedHand = remember(myHand) {
        myHand.sortedWith(compareBy({ it.suit }, { it.rank.value }))
    }

    var selectedCard by remember { mutableStateOf<GameCard?>(null) }

    val nextPlayer = remember(uiState.turn, uiState.participants) {
        val currentIndex = uiState.participants.indexOf(uiState.turn)
        if (currentIndex != -1) {
            uiState.participants[(currentIndex + 1) % uiState.participants.size]
        } else {
            ""
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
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

            DeclaredFriendsContent(friends = uiState.friendCards)

            CenterContent(
                uiState = uiState,
                currentUser = currentUser,
                viewModel = viewModel,
                isMyTurn = isMyTurn,
                nextPlayer = nextPlayer,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            // Bottom Bar: My Hand (Visible if game started)
            if (uiState.state != RoomDto.State.WAITING.name && uiState.state != RoomDto.State.NOT_READY.name) {
                GameScreenBottomBar(
                    sortedHand = sortedHand,
                    currentUser = currentUser,
                    selectedCard = selectedCard,
                    onSelectCard = { selectedCard = it },
                    uiState = uiState,
                    isMyTurn = isMyTurn,
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Winner Overlay
        AnimatedVisibility(
            visible = uiState.roundWinner != null,
            modifier = Modifier.align(Alignment.Center),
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
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.txt_winner),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(
                                R.string.txt_player_won_this_round,
                                uiState.roundWinner ?: ""
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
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
            Text(
                text = stringResource(R.string.txt_room_and_code, uiState.roomCode),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium
            )
            if (uiState.state != RoomDto.State.BIDDING.name) {
                Text(
                    text = "Current Bid: ${uiState.currentBid}",
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (uiState.trumpSuit != null) {
            Text(
                text = stringResource(
                    R.string.txt_trump_and_suit,
                    uiState.trumpSuit
                ),
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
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
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
            )
            Text(
                text = friends.joinToString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun CenterContent(
    uiState: GameUiState,
    currentUser: String,
    viewModel: MainViewModel,
    isMyTurn: Boolean,
    nextPlayer: String,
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
                    onBid = { viewModel.placeBid(it) },
                    onPass = { viewModel.passBid() }
                )
            }

            RoomDto.State.TRUMP_SELECTION.name -> {
                TrumpSelectionContent(
                    uiState = uiState,
                    currentUser = currentUser,
                    onConfirm = { suit, friends ->
                        viewModel.setTrumpSuitAndPlayer(uiState.roomCode, suit, friends)
                    }
                )
            }

            else -> { // PLAYING, RESULT
                TableContent(
                    uiState = uiState,
                    isMyTurn = isMyTurn,
                    nextPlayer = nextPlayer
                )
            }
        }
    }
}

@Composable
private fun GameScreenBottomBar(
    sortedHand: List<GameCard>,
    currentUser: String,
    selectedCard: GameCard?,
    onSelectCard: (GameCard?) -> Unit,
    uiState: GameUiState,
    isMyTurn: Boolean,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val myScore = remember(uiState.winningCards) {
        viewModel.calculateScores(uiState.winningCards)[currentUser] ?: 0
    }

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
                text = "My Score: $myScore",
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
            items(sortedHand) { card ->
                val isSelected = selectedCard == card
                val yOffset by animateDpAsState(
                    if (isSelected) (-30).dp else 0.dp,
                    label = stringResource(R.string.lbl_card_lift)
                )

                PlayingCard(
                    card = card,
                    modifier = Modifier.offset(y = yOffset),
                    onClick = {
                        if (uiState.state != RoomDto.State.PLAYING.name) {
                            // Allow selecting cards strictly for visual or maybe future interaction
                            // But playing is only allowed in PLAYING state
                            onSelectCard(if (isSelected) null else card)
                            return@PlayingCard
                        }

                        if (!isMyTurn) {
                            Toast.makeText(
                                context,
                                "Not your turn!",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@PlayingCard
                        }

                        if (selectedCard == card) {
                            val isValid = viewModel.isValidMove(card, uiState)
                            if (isValid) {
                                viewModel.playCard(card)
                                onSelectCard(null)
                            } else {
                                Toast.makeText(
                                    context,
                                    "You must follow suit!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            onSelectCard(card)
                        }
                    }
                )
            }
        }
    }
}
