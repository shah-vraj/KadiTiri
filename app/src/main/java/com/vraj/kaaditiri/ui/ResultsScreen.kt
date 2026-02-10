package com.vraj.kaaditiri.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.model.TeamDetails
import com.vraj.kaaditiri.ui.model.result.ConfettiParticle
import com.vraj.kaaditiri.ui.model.result.PoopParticle
import com.vraj.kaaditiri.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun ResultsScreen(viewModel: MainViewModel, onPopBackStack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val currentUser by viewModel.user.collectAsState()

    val (bidderTeam, nonBidderTeam) = remember(uiState.winningCards, uiState.friendCardOwners) {
        viewModel.buildTeams(uiState)
    }

    // Capture once so exitGame() resetting state doesn't trigger a new overlay
    val bidderTeamWon = remember { bidderTeam.score >= uiState.currentBid }
    val winningTeamName = if (bidderTeamWon)
        stringResource(R.string.txt_team_bidder)
    else
        stringResource(R.string.txt_team_non_bidder)

    // Determine if current user won based on their team membership
    val currentUserWon = remember {
        val isOnBidderTeam = bidderTeam.players.any { it.name == currentUser.username }
        isOnBidderTeam == bidderTeamWon
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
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
                        onPopBackStack()
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (currentUserWon) {
                    ConfettiOverlay()
                } else {
                    PoopOverlay()
                }
            }
        }
    }
}

@Composable
private fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val particles = remember { List(80) { ConfettiParticle() } }
    val progress = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            progress.animateTo(1f, tween(5000, easing = LinearEasing))
        }
        launch {
            delay(4300)
            alpha.animateTo(0f, tween(700, easing = LinearEasing))
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
    ) {
        val w = size.width
        val h = size.height
        val t = progress.value

        particles.forEach { p ->
            val yPos = (p.initialY + t * p.speed * 1.5f + t * t * 0.5f) * h
            val xPos = p.x * w + sin(t * p.wobbleFrequency * 100f) * p.wobbleAmplitude
            val rotation = t * p.rotationSpeed * 360f

            if (yPos > h || yPos < -50f) return@forEach

            rotate(degrees = rotation, pivot = Offset(xPos, yPos)) {
                if (p.isCircle) {
                    drawCircle(
                        color = p.color,
                        radius = p.size / 2f,
                        center = Offset(xPos, yPos)
                    )
                } else {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(xPos - p.size / 2f, yPos - p.size / 4f),
                        size = Size(p.size, p.size / 2f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PoopOverlay(modifier: Modifier = Modifier) {
    val particles = remember { List(40) { PoopParticle() } }
    val progress = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            progress.animateTo(1f, tween(5000, easing = LinearEasing))
        }
        launch {
            delay(4300)
            alpha.animateTo(0f, tween(700, easing = LinearEasing))
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
    ) {
        val screenW = maxWidth
        val screenH = maxHeight
        val t = progress.value

        particles.forEach { p ->
            val yOffset = ((p.initialY + t * p.speed * 1.4f + t * t * 0.4f)
                * screenH.value).dp
            val xOffset = (p.x * screenW.value).dp

            if (yOffset > screenH || yOffset < (-40).dp) return@forEach

            Text(
                text = "\uD83D\uDCA9",
                fontSize = p.size.sp,
                modifier = Modifier
                    .offset(x = xOffset, y = yOffset)
                    .rotate(p.rotationAngle)
            )
        }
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

            team.players
                .sortedByDescending { it.score }
                .forEachIndexed { index, player ->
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
