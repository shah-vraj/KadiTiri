package com.vraj.kaaditiri.ui.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.util.DeckGenerator.TOTAL_CARDS_IN_ONE_DECK
import com.vraj.kaaditiri.util.DeckGenerator.TOTAL_POINTS_IN_ONE_DECK

@Composable
fun BiddingContent(
    uiState: GameUiState,
    currentUser: User,
    onBid: (Int) -> Unit,
    onPass: () -> Unit
) {
    val currentBid = uiState.currentBid
    var customBid by remember { mutableStateOf("") }
    var bidError by remember { mutableStateOf<String?>(null) }
    val maxBid = (
        ((uiState.playingCards.values.flatten().size - 1) / TOTAL_CARDS_IN_ONE_DECK) + 1
    ) * TOTAL_POINTS_IN_ONE_DECK
    val isStillBidding = uiState.activeBidders.contains(currentUser.userId)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(colorScheme.background, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.txt_bidding_phase),
            style = typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        BiddingStatusHeader(
            participants = uiState.participants,
            activeBidders = uiState.activeBidders,
            modifier = Modifier.fillMaxWidth()
        )

        BidInfo(
            currentBid = currentBid,
            bidWinner = uiState.getBidWinnerName(),
            modifier = Modifier.fillMaxWidth()
        )

        BidInputBlock(
            isStillBidding = isStillBidding,
            customBid = customBid,
            onCustomBidChange = { customBid = it },
            maxBid = maxBid,
            bidError = bidError,
            onBidErrorChange = { bidError = it },
            isLoading = uiState.isProcessing,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        if (isStillBidding) {
            BidButtonsBlock(
                currentUserId = currentUser.userId,
                bidWinner = uiState.bidWinner.orEmpty(),
                currentBid = currentBid,
                customBid = customBid,
                maxBid = maxBid,
                isLoading = uiState.isProcessing,
                onCustomBidChange = { customBid = it },
                onBidErrorChange = { bidError = it },
                onBid = onBid,
                onPass = onPass,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp)
            )
        }

        Text(text = stringResource(R.string.txt_waiting_for_players_to_bid))

        if (isStillBidding) {
            FriendInfo(
                baseFriends = uiState.baseFriends,
                isBonusFriendThresholdVisible = !uiState.canHaveEvenTeamSize,
                bonusFriendThreshold = uiState.bonusFriendThreshold,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BidInfo(
    currentBid: Int,
    bidWinner: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.txt_current_bid, currentBid),
            style = typography.titleLarge
        )

        Text(
            text = stringResource(R.string.txt_bidder, bidWinner),
            style = typography.bodyMedium
        )
    }
}

@Composable
private fun BidInputBlock(
    isStillBidding: Boolean,
    customBid: String,
    onCustomBidChange: (String) -> Unit,
    maxBid: Int,
    bidError: String?,
    onBidErrorChange: (String?) -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        if (!isStillBidding) {
            Text(
                text = stringResource(R.string.txt_you_have_passed_for_this_round),
                style = typography.bodyLarge,
                modifier = Modifier.padding(vertical = 16.dp),
                textAlign = TextAlign.Center
            )
            return
        }

        BaseTextField(
            text = customBid,
            onValueChanged = {
                onCustomBidChange(it)
                onBidErrorChange(null)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            placeholder = stringResource(R.string.txt_your_bid_max, maxBid),
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .border(
                    width = 1.dp,
                    color = if (bidError != null)
                        colorScheme.error
                    else colorScheme.primary,
                    shape = RoundedCornerShape(8.dp)
                )
        )

        bidError?.let {
            Text(
                text = it,
                color = colorScheme.error,
                style = typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun BidButtonsBlock(
    currentUserId: String,
    bidWinner: String,
    currentBid: Int,
    customBid: String,
    maxBid: Int,
    isLoading: Boolean,
    onCustomBidChange: (String) -> Unit,
    onBidErrorChange: (String?) -> Unit,
    onBid: (Int) -> Unit,
    onPass: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(15.dp),
        modifier = modifier
    ) {
        if (bidWinner != currentUserId) {
            BaseButton(
                text = stringResource(R.string.txt_pass),
                textColor = colorScheme.primary,
                backgroundColor = Color.Transparent,
                isLoading = isLoading,
                modifier = Modifier.weight(0.5f)
                    .border(1.dp, colorScheme.primary, RoundedCornerShape(10.dp)),
                onButtonClicked = { onPass() }
            )
        }

        BaseButton(
            text = stringResource(R.string.txt_place_bid),
            backgroundColor = colorScheme.primary,
            isLoading = isLoading,
            modifier = Modifier.weight(0.5f)
        ) {
            customBid.toIntOrNull()?.let {
                val currentBidError = when {
                    it <= 0 ->
                        stringResource(R.string.txt_please_enter_a_valid_bid)

                    (bidWinner.isEmpty() && it < currentBid) || (bidWinner.isNotEmpty() && it <= currentBid) ->
                        stringResource(R.string.txt_bid_must_be_higher_than, currentBid)

                    it % 5 != 0 ->
                        stringResource(R.string.txt_bid_must_be_a_multiple_of_5)

                    currentUserId == bidWinner ->
                        stringResource(R.string.txt_you_cannot_bid_again)

                    it > maxBid ->
                        stringResource(R.string.txt_bid_cannot_exceed_max_bid, maxBid)

                    else -> null
                }

                if (currentBidError == null) {
                    onBid(it)
                    onCustomBidChange("")
                }

                onBidErrorChange(currentBidError)
            } ?: run {
                onBidErrorChange(stringResource(R.string.txt_please_enter_a_valid_bid))
            }
        }
    }
}

@Composable
private fun BiddingStatusHeader(
    participants: List<User>,
    activeBidders: List<String>,
    modifier: Modifier = Modifier
) {
    val totalPlayers = participants.size
    val remainingBidders = activeBidders.size
    val passed = totalPlayers - remainingBidders
    
    val progress by animateFloatAsState(
        targetValue = if (totalPlayers > 0) passed.toFloat() / totalPlayers else 0f,
        label = "bidding_progress"
    )

    val remainingNames = participants
        .filter { activeBidders.contains(it.userId) }
        .map { it.username }

    val statusText = when {
        remainingBidders == 0 -> "Bidding finished"
        remainingBidders <= 3 -> "Waiting for: ${remainingNames.joinToString(", ")}"
        else -> stringResource(R.string.txt_players_remaining, remainingBidders, totalPlayers)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .padding(horizontal = 5.dp)
                .background(colorScheme.primary, RoundedCornerShape(3.dp)),
            color = colorScheme.secondary,
            trackColor = Color.Transparent,
            drawStopIndicator = {}
        )

        Text(
            text = statusText,
            style = typography.labelSmall,
            color = colorScheme.primary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FriendInfo(
    baseFriends: Int,
    isBonusFriendThresholdVisible: Boolean,
    bonusFriendThreshold: Int,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.txt_friends_count, baseFriends),
            style = typography.labelMedium
        )

        if (isBonusFriendThresholdVisible) {
            Text(
                text = stringResource(
                    R.string.txt_bonus_friend_threshold,
                    bonusFriendThreshold
                ),
                style = typography.labelMedium
            )
        }
    }
}
