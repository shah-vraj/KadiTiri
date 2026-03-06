package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.viewmodel.MainViewModel

@Composable
fun VotingContent(
    uiState: GameUiState,
    currentUser: User,
    onVote: (String) -> Unit
) {
    val hasVoted = uiState.reshuffleVotes.containsKey(currentUser.userId)
    val totalParticipants = uiState.participants.size
    val totalVotes = uiState.reshuffleVotes.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.txt_voting_phase),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = stringResource(R.string.txt_all_players_passed),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(R.string.txt_votes_cast, totalVotes, totalParticipants),
            style = MaterialTheme.typography.bodyMedium
        )

        // Show who voted to bid with current cards (joined in one line)
        val bidVoterNames = uiState.participants
            .filter { uiState.reshuffleVotes[it.userId] == MainViewModel.VOTE_BID }
            .map { it.username }

        if (bidVoterNames.isNotEmpty()) {
            Text(
                text = stringResource(R.string.txt_voted_to_bid, bidVoterNames.joinToString(", ")),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }

        if (!hasVoted) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp)
            ) {
                BaseButton(
                    text = stringResource(R.string.txt_reshuffle),
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    isLoading = uiState.isProcessing,
                    modifier = Modifier.weight(0.5f)
                ) { onVote(MainViewModel.VOTE_RESHUFFLE) }

                BaseButton(
                    text = stringResource(R.string.txt_bid_with_current_cards),
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    isLoading = uiState.isProcessing,
                    modifier = Modifier.weight(0.5f)
                ) { onVote(MainViewModel.VOTE_BID) }
            }
        } else {
            Text(
                text = stringResource(R.string.txt_waiting_for_other_votes),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}
