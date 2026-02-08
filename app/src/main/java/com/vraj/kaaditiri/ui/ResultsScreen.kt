package com.vraj.kaaditiri.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.model.PlayerDetails
import com.vraj.kaaditiri.ui.model.TeamDetails
import com.vraj.kaaditiri.viewmodel.MainViewModel
import com.vraj.kaaditiri.domain.model.Card as GameCard

@Composable
fun ResultsScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    val (bidderTeam, nonBidderTeam) = remember(uiState.winningCards, uiState.friendCardOwners) {
        viewModel.buildTeams(uiState)
    }

    val bidderTeamWon = bidderTeam.score >= uiState.currentBid
    val winningTeamName = if (bidderTeamWon)
        stringResource(R.string.txt_team_bidder)
    else
        stringResource(R.string.txt_team_non_bidder)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.txt_game_over),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = stringResource(R.string.txt_team_won, winningTeamName),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = stringResource(R.string.txt_bid_target, uiState.currentBid),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TeamSection(
                    team = bidderTeam,
                    isWinningTeam = bidderTeamWon
                )
            }

            item {
                TeamSection(
                    team = nonBidderTeam,
                    isWinningTeam = !bidderTeamWon
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        BaseButton(text = stringResource(R.string.txt_leave_room)) {
            viewModel.exitGame()
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun TeamSection(
    team: TeamDetails,
    isWinningTeam: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isWinningTeam)
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = team.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = stringResource(R.string.txt_player_pts, team.score),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isWinningTeam)
                        MaterialTheme.colorScheme.secondary
                    else
                        MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            team.players.forEachIndexed { index, player ->
                PlayerRow(name = player.name, score = player.score)
                if (index < team.players.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerRow(name: String, score: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = stringResource(R.string.txt_player_pts, score),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
fun PlayingCard(
    modifier: Modifier = Modifier,
    card: GameCard,
    onClick: (() -> Unit)? = null
) {
    val cardModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Card(
        modifier = cardModifier
            .width(90.dp)
            .height(140.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = card.rank.shortName(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(start = 4.dp)
            )
            Text(
                text = card.suit.symbol(),
                fontSize = 32.sp,
                color = card.suit.color()
            )
            Text(
                text = card.rank.shortName(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = card.suit.color(),
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 4.dp)
                    .rotate(180f)
            )
        }
    }
}
