package com.vraj.kaaditiri.ui.game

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val isDoubleDeck = uiState.participants.size >= 5
    val maxBid = if (isDoubleDeck) 500 else 250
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
            text = "Bidding Phase",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Current Bid: $currentBid",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Bidder: ${uiState.bidWinner ?: "None"}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (!isStillBidding) {
            Text(
                text = "You have passed for this round.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(vertical = 16.dp),
                textAlign = TextAlign.Center
            )
            return
        }

        val borderColor = if (bidError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        BasicTextField(
            value = customBid,
            onValueChange = {
                customBid = it
                bidError = null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 16.sp
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(0.8f),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    if (customBid.isEmpty()) {
                        Text(
                            text = "Your Bid (Max: $maxBid)",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                    innerTextField()
                }
            }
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

        Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = {
                val bid = customBid.toIntOrNull()
                if (bid == null || bid <= 0) {
                    bidError = "Please enter a valid bid"
                } else if (bid <= currentBid) {
                    bidError = "Bid must be higher than $currentBid"
                } else if (bid % 5 != 0) {
                    bidError = "Bid must be a multiple of 5"
                } else if (currentUser == uiState.bidWinner) {
                    bidError = "You cannot bid again"
                } else if (bid > maxBid) {
                    bidError = "Bid cannot exceed $maxBid"
                } else {
                    onBid(bid)
                    customBid = "" // Clear after successful bid
                }
            }) {
                Text("Place Bid")
            }
            if (uiState.bidWinner != currentUser) {
                OutlinedButton(onClick = onPass) {
                    Text("Pass")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Waiting for players to bid...")
    }
}