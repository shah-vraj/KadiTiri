package com.vraj.kaaditiri.ui.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.base.KtButton
import com.vraj.kaaditiri.ui.base.KtButtonVariant
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtSurface2
import com.vraj.kaaditiri.ui.theme.KtType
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
            .padding(horizontal = 4.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.txt_room_and_code, uiState.roomCode),
            style = KtType.bodyBold,
            color = KtOnBg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(KtSurface)
                .border(1.dp, KtBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.txt_bidding_phase),
                style = KtType.h3,
                color = KtOnBg
            )

            BiddingProgress(
                participants = uiState.participants,
                activeBidders = uiState.activeBidders
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.txt_current_bid, currentBid),
                style = KtType.tabularH2,
                color = KtAccent
            )
            Text(
                text = stringResource(R.string.txt_bidder, uiState.getBidWinnerName().ifEmpty { "None" }),
                style = KtType.caption,
                color = KtOnBgMuted
            )

            if (isStillBidding) {
                BaseTextField(
                    text = customBid,
                    onValueChanged = {
                        customBid = it
                        bidError = null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = stringResource(R.string.txt_your_bid_max, maxBid),
                    enabled = !uiState.isProcessing,
                    errorMessage = bidError,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .padding(top = 6.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.txt_you_have_passed_for_this_round),
                    style = KtType.body,
                    color = KtOnBgMuted,
                    textAlign = TextAlign.Center
                )
            }

            if (isStillBidding) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    if (uiState.bidWinner != currentUser.userId) {
                        KtButton(
                            text = stringResource(R.string.txt_pass),
                            onClick = { onPass() },
                            variant = KtButtonVariant.Secondary,
                            isLoading = uiState.isProcessing,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    KtButton(
                        text = stringResource(R.string.txt_place_bid),
                        onClick = {
                            val current = customBid.toIntOrNull()
                            val err = validateBid(
                                value = current,
                                currentBid = currentBid,
                                maxBid = maxBid,
                                isCurrentUserBidWinner = currentUser.userId == uiState.bidWinner,
                                hasBidWinner = uiState.bidWinner.isNullOrEmpty().not()
                            )
                            if (err != null) {
                                bidError = err
                                return@KtButton
                            }
                            current?.let {
                                onBid(it)
                                customBid = ""
                                bidError = null
                            }
                        },
                        variant = KtButtonVariant.Primary,
                        isLoading = uiState.isProcessing,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Text(
                text = stringResource(R.string.txt_waiting_for_players_to_bid),
                style = KtType.bodyBold,
                color = KtOnBgMuted,
                textAlign = TextAlign.Center
            )

            if (isStillBidding) {
                FriendInfo(
                    baseFriends = uiState.baseFriends,
                    isBonusFriendThresholdVisible = !uiState.canHaveEvenTeamSize,
                    bonusFriendThreshold = uiState.bonusFriendThreshold
                )
            }
        }
    }
}

private fun validateBid(
    value: Int?,
    currentBid: Int,
    maxBid: Int,
    isCurrentUserBidWinner: Boolean,
    hasBidWinner: Boolean
): String? {
    if (value == null || value <= 0) return "Please enter a valid bid"
    if ((!hasBidWinner && value < currentBid) || (hasBidWinner && value <= currentBid))
        return "Bid must be higher than $currentBid"
    if (value % 5 != 0) return "Bid must be a multiple of 5"
    if (isCurrentUserBidWinner) return "You cannot bid again"
    if (value > maxBid) return "Bid cannot exceed $maxBid"
    return null
}

@Composable
private fun BiddingProgress(
    participants: List<User>,
    activeBidders: List<String>
) {
    val totalPlayers = participants.size
    val remaining = activeBidders.size
    val passed = totalPlayers - remaining

    val progress by animateFloatAsState(
        targetValue = if (totalPlayers > 0) passed.toFloat() / totalPlayers else 0f,
        label = "bidding_progress"
    )

    val remainingNames = participants
        .filter { activeBidders.contains(it.userId) }
        .map { it.username }

    val statusText = when {
        remaining == 0 -> "Bidding finished"
        remaining <= 3 -> "Waiting for: ${remainingNames.joinToString(", ")}"
        else -> stringResource(R.string.txt_players_remaining, remaining, totalPlayers)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(KtSurface2),
            color = KtAccent,
            trackColor = Color.Transparent,
            drawStopIndicator = {}
        )
        Text(
            text = statusText,
            style = KtType.caption,
            color = KtOnBgMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FriendInfo(
    baseFriends: Int,
    isBonusFriendThresholdVisible: Boolean,
    bonusFriendThreshold: Int
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.txt_friends_count, baseFriends),
            style = KtType.bodyBold,
            color = KtOnBg
        )
        if (isBonusFriendThresholdVisible) {
            Text(
                text = stringResource(R.string.txt_bonus_friend_threshold, bonusFriendThreshold),
                style = KtType.caption,
                color = KtOnBgMuted
            )
        }
    }
}
