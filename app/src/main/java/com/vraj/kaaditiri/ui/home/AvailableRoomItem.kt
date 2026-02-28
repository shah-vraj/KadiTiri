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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.RoomDto

@Composable
fun AvailableRoomItem(roomCode: String, room: RoomDto, onJoin: @Composable () -> Unit) {
    val triggerClick = remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { triggerClick.value = true },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.onPrimary)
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
                    text = stringResource(R.string.txt_room_and_code, roomCode),
                    style = typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
                Text(
                    text = stringResource(
                        R.string.txt_host_and_name,
                        room.toUiState(roomCode).getHostname()
                    ),
                    style = typography.bodyMedium,
                    color = colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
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
                        tint = colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = "${room.participants.size}",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                }

                Text(
                    text = room.roomStateForJoinedRoom,
                    style = typography.bodyMedium,
                    color = when (room.state) {
                        RoomDto.State.WAITING.name,
                        RoomDto.State.BIDDING.name,
                        RoomDto.State.VOTING.name,
                        RoomDto.State.TRUMP_SELECTION.name -> colorScheme.primary

                        else -> colorScheme.secondary
                    },
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }

    if (triggerClick.value) {
        onJoin()
        triggerClick.value = false
    }
}