package com.vraj.kaaditiri.ui.waiting

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.ui.TopBannerAd
import com.vraj.kaaditiri.ui.base.KtButton
import com.vraj.kaaditiri.ui.base.KtButtonVariant
import com.vraj.kaaditiri.ui.components.Avatar
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtType
import com.vraj.kaaditiri.viewmodel.MainViewModel

@Composable
fun WaitingScreen(viewModel: MainViewModel, onPopBackStack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val user by viewModel.user.collectAsState()

    val isUserHost by remember(uiState.host, user.userId) {
        derivedStateOf { uiState.host == user.userId }
    }

    HandleToast(viewModel)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { TopBannerAd(modifier = Modifier.statusBarsPadding()) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 24.dp)
        ) {
            RoomCodeBlock(roomCode = uiState.roomCode)

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.txt_participants_count, uiState.participants.size),
                style = KtType.h3,
                color = KtOnBg,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            ParticipantsList(
                participants = uiState.participants,
                hostId = uiState.host,
                currentUserId = user.userId,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            StartLeaveBlock(
                isUserHost = isUserHost,
                canStartGame = uiState.participants.size >= 4,
                isLoading = uiState.isProcessing,
                onStartGame = viewModel::startGame,
                onLeaveRoom = {
                    viewModel.leaveRoom(uiState.roomCode)
                    onPopBackStack()
                }
            )
        }
    }
}

@Composable
private fun RoomCodeBlock(roomCode: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.txt_room_code),
            style = KtType.caption,
            color = KtOnBgMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = roomCode,
            style = KtType.tabularH1.copy(
                fontSize = 36.sp,
                lineHeight = 44.sp,
                letterSpacing = 0.08.sp
            ),
            color = KtOnBg,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ParticipantsList(
    participants: List<User>,
    hostId: String,
    currentUserId: String,
    modifier: Modifier = Modifier
) {
    val ordered = remember(participants, hostId) {
        val host = participants.firstOrNull { it.userId == hostId }
        val rest = participants.filter { it.userId != hostId }
        if (host != null) listOf(host) + rest else rest
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        items(ordered, key = { it.userId.ifEmpty { it.username } }) { p ->
            ParticipantItem(
                user = p,
                isHost = p.userId == hostId,
                isMe = p.userId == currentUserId
            )
        }
    }
}

@Composable
private fun ParticipantItem(user: User, isHost: Boolean, isMe: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(KtSurface)
            .border(1.dp, KtBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Avatar(
            profilePictureIndex = user.profilePicture,
            size = 40.dp,
            ringColor = if (isHost) KtAccent else null
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.username,
                    style = KtType.bodyBold,
                    color = KtOnBg
                )
                if (isMe) {
                    Spacer(modifier = Modifier.padding(start = 4.dp))
                    Text(
                        text = "(${stringResource(R.string.txt_you)})",
                        style = KtType.body,
                        color = KtOnBgMuted
                    )
                }
            }
            if (isHost) {
                Text(
                    text = stringResource(R.string.txt_host),
                    style = KtType.caption,
                    color = KtAccent
                )
            }
        }
    }
}

@Composable
private fun StartLeaveBlock(
    isUserHost: Boolean,
    canStartGame: Boolean,
    isLoading: Boolean,
    onStartGame: () -> Unit,
    onLeaveRoom: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (isUserHost) {
            if (canStartGame) {
                KtButton(
                    text = stringResource(R.string.txt_start_game),
                    onClick = { onStartGame() },
                    isLoading = isLoading,
                    variant = KtButtonVariant.Primary
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                ) {
                    Text(
                        text = stringResource(R.string.txt_need_at_least_4_players_to_start),
                        style = KtType.body,
                        color = KtOnBgMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Text(
                    text = stringResource(R.string.txt_waiting_for_host_to_start),
                    style = KtType.body,
                    color = KtOnBgMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        KtButton(
            text = stringResource(R.string.txt_leave_room),
            onClick = { onLeaveRoom() },
            isLoading = isLoading,
            variant = KtButtonVariant.Secondary
        )
    }
}

