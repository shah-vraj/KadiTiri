package com.vraj.kaaditiri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.RoomDto
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    joinedRooms: Map<String, RoomDto>,
    onJoinRoom: @Composable (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(15.dp),
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = stringResource(R.string.txt_history),
            style = typography.titleLarge,
            color = colorScheme.onPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (joinedRooms.isEmpty()) {
            Text(
                text = stringResource(R.string.txt_no_rooms_joined),
                style = typography.labelMedium,
                color = colorScheme.onPrimary.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        } else {
            val groupedRooms = joinedRooms.entries
                .groupBy { Instant.parse(it.value.createdAt).atZone(ZoneOffset.UTC).toLocalDate() }
                .toSortedMap(compareByDescending { it })

            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(15.dp),
            ) {
                groupedRooms.forEach { (date, rooms) ->
                    stickyHeader {
                        Text(
                            text = date.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")),
                            style = typography.titleMedium,
                            color = colorScheme.onPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colorScheme.primary)
                                .padding(vertical = 8.dp)
                        )
                    }
                    items(rooms, key = { "joined_${it.key}" }) {
                        AvailableRoomItem(roomCode = it.key, room = it.value) {
                            onJoinRoom(it.key)
                        }
                    }
                }
            }
        }
    }
}
