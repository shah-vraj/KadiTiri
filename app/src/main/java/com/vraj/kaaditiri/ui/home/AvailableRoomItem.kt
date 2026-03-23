package com.vraj.kaaditiri.ui.home

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.theme.LostRoomBackground
import com.vraj.kaaditiri.ui.theme.WonRoomBackground

@Composable
fun AvailableRoomItem(
    currentUser: User? = null,
    room: GameUiState,
    onJoin: @Composable () -> Unit
) {
    val triggerClick = remember { mutableStateOf(false) }
    val didWon by remember {
        mutableStateOf(
            when (room.state) {
                RoomDto.State.RESULT.name -> {
                    val biddingPlayers = room.getBiddingTeamPlayers()
                    val didBidderTeamWin = biddingPlayers.sumOf { it.score } >= room.currentBid
                    currentUser?.let { user ->
                        biddingPlayers.any { it.user.userId == user.userId } == didBidderTeamWin
                    }
                }

                else -> null
            }
        )
    }
    val textColor = didWon?.let { colorScheme.onPrimary } ?: colorScheme.primary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { triggerClick.value = true },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = (didWon?.let { if (it) WonRoomBackground else LostRoomBackground }
                ?: colorScheme.onPrimary).copy(alpha = 0.75f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.txt_room_and_code, room.roomCode),
                    style = typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = stringResource(
                        R.string.txt_host_and_name,
                        room.getHostname()
                    ),
                    style = typography.bodyMedium,
                    color = textColor,
                    modifier = Modifier
                        .basicMarquee(3)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = "Players",
                        tint = didWon?.let { colorScheme.onPrimary } ?: colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = "${room.participants.size}",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }

                Text(
                    text = didWon?.let {
                        stringResource(
                            R.string.txt_score,
                            room.scores.getOrDefault(currentUser?.userId.orEmpty(), 0)
                        )
                    } ?: room.roomStateForJoinedRoom,
                    style = typography.bodyMedium,
                    color = textColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (triggerClick.value) {
        onJoin()
        triggerClick.value = false
    }
}