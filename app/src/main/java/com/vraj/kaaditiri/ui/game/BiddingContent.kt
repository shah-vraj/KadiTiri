package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_CARDS_IN_ONE_DECK
import com.vraj.kaaditiri.data.DeckGenerator.TOTAL_POINTS_IN_ONE_DECK
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.model.GameUiState

@Composable
fun BiddingContent(
    uiState: GameUiState,
    currentUser: String,
    onBid: (Int) -> Unit,
    onPass: () -> Unit
) {
    val currentBid = uiState.currentBid
    var customBid by remember { mutableStateOf("") }
    var bidError by remember { mutableStateOf<String?>(null) }
    val maxBid = (
        ((uiState.playingCards.values.flatten().size - 1) / TOTAL_CARDS_IN_ONE_DECK) + 1
    ) * TOTAL_POINTS_IN_ONE_DECK
    val isStillBidding = uiState.activeBidders.contains(currentUser)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.txt_bidding_phase),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.txt_current_bid, currentBid),
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = stringResource(R.string.txt_bidder, uiState.bidWinner ?: "None"),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (!isStillBidding) {
            Text(
                text = stringResource(R.string.txt_you_have_passed_for_this_round),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(vertical = 16.dp),
                textAlign = TextAlign.Center
            )
            return
        }

        BaseTextField(
            text = customBid,
            onValueChanged = {
                customBid = it
                bidError = null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            placeholder = stringResource(R.string.txt_your_bid_max, maxBid),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .border(
                    width = 1.dp,
                    color = if (bidError != null)
                        MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp)
                )
        )

        bidError?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
        ) {
            BaseButton(
                text = stringResource(R.string.txt_place_bid),
                backgroundColor = MaterialTheme.colorScheme.primary
            ) {
                customBid.toIntOrNull()?.let {
                    when {
                        it <= 0 ->
                            bidError = stringResource(R.string.txt_please_enter_a_valid_bid)
                        it <= currentBid ->
                            bidError = stringResource(R.string.txt_bid_must_be_higher_than, currentBid)
                        it % 5 != 0 ->
                            bidError = stringResource(R.string.txt_bid_must_be_a_multiple_of_5)
                        currentUser == uiState.bidWinner ->
                            bidError = stringResource(R.string.txt_you_cannot_bid_again)
                        it > maxBid ->
                            bidError = stringResource(R.string.txt_bid_cannot_exceed_max_bid, maxBid)
                        else -> {
                            onBid(it)
                            customBid = ""
                        }
                    }
                } ?: run {
                    bidError = stringResource(R.string.txt_please_enter_a_valid_bid)
                }
            }

            if (uiState.bidWinner != currentUser) {
                BaseButton(
                    text = stringResource(R.string.txt_pass),
                    backgroundColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(16.dp)
                    ),
                    onButtonClicked = { onPass() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = stringResource(R.string.txt_waiting_for_players_to_bid))
    }
}
