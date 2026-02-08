package com.vraj.kaaditiri.ui.waiting

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.User
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.viewmodel.MainViewModel

@Composable
fun WaitingScreen(viewModel: MainViewModel, onPopBackStack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val user by viewModel.user.collectAsState()

    val isUserHost by remember(uiState.host, user.userId) {
        derivedStateOf { uiState.host == user.userId }
    }

    HandleToast(viewModel)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RoomCodeBlock(
                    roomCode = uiState.roomCode,
                    modifier = Modifier.padding(top = 32.dp)
                )

                ParticipantsListBlock(
                    participants = uiState.participants,
                    hostId = uiState.host,
                    host = uiState.getHostname(),
                    currentUserId = user.userId,
                    modifier = Modifier
                        .padding(top = 32.dp)
                        .weight(1f)
                )

                StartLeaveRoomBlock(
                    isUserHost = isUserHost,
                    canStartGame = uiState.participants.size >= 4,
                    onStartGame = viewModel::startGame,
                    onLeaveRoom = {
                        viewModel.leaveRoom()
                        onPopBackStack()
                    },
                )
            }
        }
    }
}

@Composable
private fun RoomCodeBlock(
    roomCode: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.txt_room_code),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = roomCode,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ParticipantsListBlock(
    participants: List<User>,
    hostId: String,
    host: String,
    currentUserId: String,
    modifier: Modifier = Modifier
) {
    val otherParticipants = participants.filter { it.userId != hostId }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.txt_participants_count, participants.size),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ParticipantItem(
                    name = host,
                    isHost = true,
                    isMe = hostId == currentUserId
                )
            }

            items(otherParticipants) { participant ->
                ParticipantItem(
                    name = participant.username,
                    isHost = false,
                    isMe = participant.userId == currentUserId
                )
            }
        }
    }
}

@Composable
fun StartLeaveRoomBlock(
    isUserHost: Boolean,
    canStartGame: Boolean,
    onStartGame: () -> Unit,
    onLeaveRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        if (isUserHost) {
            if (canStartGame) {
                BaseButton(text = stringResource(R.string.txt_start_game)) { onStartGame() }
            } else {
                Text(
                    text = stringResource(R.string.txt_need_at_least_4_players_to_start),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        } else {
            Text(
                text = stringResource(R.string.txt_waiting_for_host_to_start),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        BaseButton(
            text = stringResource(R.string.txt_leave_room),
            backgroundColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .border(1.dp, MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(10.dp))
        ) { onLeaveRoom() }
    }
}

@Composable
private fun ParticipantItem(
    name: String,
    isHost: Boolean,
    isMe: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isMe)
                MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isHost)
                    MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isHost) Icons.Default.Star else Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (isHost || isMe) {
                    Text(
                        text = when {
                            isHost && isMe -> stringResource(R.string.txt_host_you)
                            isHost -> stringResource(R.string.txt_host)
                            else -> stringResource(R.string.txt_you)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
