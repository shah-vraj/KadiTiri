package com.vraj.kaaditiri.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.base.KtButton
import com.vraj.kaaditiri.ui.base.KtButtonVariant
import com.vraj.kaaditiri.ui.components.Avatar
import com.vraj.kaaditiri.ui.model.TeamDetails
import com.vraj.kaaditiri.ui.model.result.ConfettiParticle
import com.vraj.kaaditiri.ui.model.result.PoopParticle
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtDanger
import com.vraj.kaaditiri.ui.theme.KtDangerTint
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSuccess
import com.vraj.kaaditiri.ui.theme.KtSuccessTint
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtType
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

    val bidderTeamWon = remember { bidderTeam.score >= uiState.currentBid }
    val winningTeamName = if (bidderTeamWon)
        stringResource(R.string.txt_team_bidder)
    else
        stringResource(R.string.txt_team_non_bidder)

    val currentUserWon = remember {
        val isOnBidderTeam = bidderTeam.players.any { it.user.userId == currentUser.userId }
        isOnBidderTeam == bidderTeamWon
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(28.dp))

                TrophyCircle()

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.txt_game_over),
                    style = KtType.bodyBold,
                    color = KtAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.txt_team_won, winningTeamName),
                    style = KtType.h1,
                    color = KtOnBg,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.txt_bid_target, uiState.currentBid),
                    style = KtType.caption,
                    color = KtOnBgMuted
                )

                Spacer(modifier = Modifier.height(22.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        TeamCard(
                            team = bidderTeam,
                            isWinner = bidderTeamWon,
                            originalBid = if (bidderTeamWon) uiState.currentBid else null
                        )
                    }
                    item {
                        TeamCard(
                            team = nonBidderTeam,
                            isWinner = !bidderTeamWon,
                            originalBid = null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                KtButton(
                    text = stringResource(R.string.txt_leave_room),
                    onClick = {
                        viewModel.exitGame()
                        onPopBackStack()
                    },
                    variant = KtButtonVariant.Primary
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            if (currentUserWon) ConfettiOverlay() else PoopOverlay()
        }
    }
}

@Composable
private fun TrophyCircle() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(88.dp)
            .shadow(elevation = 24.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(KtAccent)
    ) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = KtOnBg,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
private fun TeamCard(
    team: TeamDetails,
    isWinner: Boolean,
    originalBid: Int?
) {
    val bg = if (isWinner) KtSuccessTint else KtDangerTint
    val accentBorder = if (isWinner) KtSuccess else KtDanger
    val scoreColor = if (isWinner) KtSuccess else KtDanger

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, KtBorder, RoundedCornerShape(14.dp))
            .padding(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 14.dp)
            .padding(start = 4.dp) // visual indent for the accent stripe
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = team.name, style = KtType.bodyBold, color = KtOnBg)
            Text(
                text = stringResource(R.string.txt_player_pts, team.score),
                style = KtType.tabularH3,
                color = scoreColor
            )
        }
        // Avatar + names row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            team.players.forEach { p ->
                Avatar(
                    profilePictureIndex = p.user.profilePicture,
                    size = 36.dp
                )
            }
            Spacer(modifier = Modifier.size(0.dp))
            Text(
                text = team.players.joinToString(" · ") { it.user.username },
                style = KtType.caption,
                color = KtOnBgMuted,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
        if (originalBid != null) {
            Text(
                text = stringResource(R.string.txt_original_bid, originalBid),
                style = KtType.caption,
                color = KtOnBgMuted
            )
        }
        // Accent stripe at the start (using a side border via separate Box would be cleaner;
        // here we settle for the tinted background for color cue)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(accentBorder.copy(alpha = 0.4f))
        )
    }
}

@Composable
private fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val particles = remember { List(24) { ConfettiParticle() } }
    val progress = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch { progress.animateTo(1f, tween(2000, easing = LinearEasing)) }
        launch {
            delay(1600)
            alpha.animateTo(0f, tween(400, easing = LinearEasing))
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
                    drawCircle(color = p.color, radius = p.size / 2f, center = Offset(xPos, yPos))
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
    val particles = remember { List(24) { PoopParticle() } }
    val progress = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch { progress.animateTo(1f, tween(2000, easing = LinearEasing)) }
        launch {
            delay(1600)
            alpha.animateTo(0f, tween(400, easing = LinearEasing))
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
            val yOffset = ((p.initialY + t * p.speed * 1.4f + t * t * 0.4f) * screenH.value).dp
            val xOffset = (p.x * screenW.value).dp
            if (yOffset > screenH || yOffset < (-40).dp) return@forEach
            Text(
                text = "💩",
                fontSize = p.size.sp,
                modifier = Modifier
                    .offset(x = xOffset, y = yOffset)
                    .rotate(p.rotationAngle)
            )
        }
    }
}
