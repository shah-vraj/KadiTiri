package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.base.KtButton
import com.vraj.kaaditiri.ui.base.KtButtonVariant
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtType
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
            .clip(RoundedCornerShape(20.dp))
            .background(KtSurface)
            .border(1.dp, KtBorder, RoundedCornerShape(20.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.txt_voting_phase),
            style = KtType.h3,
            color = KtOnBg
        )
        Text(
            text = stringResource(R.string.txt_all_players_passed),
            style = KtType.body,
            color = KtOnBgMuted,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.txt_votes_cast, totalVotes, totalParticipants),
            style = KtType.bodyBold,
            color = KtOnBg
        )

        val bidVoterNames = uiState.participants
            .filter { uiState.reshuffleVotes[it.userId] == MainViewModel.VOTE_BID }
            .map { it.username }

        if (bidVoterNames.isNotEmpty()) {
            Text(
                text = stringResource(R.string.txt_voted_to_bid, bidVoterNames.joinToString(", ")),
                style = KtType.bodyBold,
                color = KtAccent,
                textAlign = TextAlign.Center
            )
        }

        if (!hasVoted) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                KtButton(
                    text = stringResource(R.string.txt_reshuffle),
                    onClick = { onVote(MainViewModel.VOTE_RESHUFFLE) },
                    isLoading = uiState.isProcessing,
                    variant = KtButtonVariant.Secondary,
                    modifier = Modifier.weight(1f)
                )
                KtButton(
                    text = stringResource(R.string.txt_bid_with_current_cards),
                    onClick = { onVote(MainViewModel.VOTE_BID) },
                    isLoading = uiState.isProcessing,
                    variant = KtButtonVariant.Primary,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Text(
                text = stringResource(R.string.txt_waiting_for_other_votes),
                style = KtType.body,
                color = KtOnBgMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}
