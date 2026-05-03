package com.vraj.kaaditiri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.theme.KtBg
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtType
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    currentUser: User,
    joinedRooms: List<GameUiState>,
    onJoinRoom: @Composable (String) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.txt_history),
            style = KtType.h2,
            color = KtOnBg,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.txt_all_joined_rooms),
            style = KtType.caption,
            color = KtOnBgMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (joinedRooms.isEmpty()) {
            Text(
                text = stringResource(R.string.txt_no_rooms_joined),
                style = KtType.body,
                color = KtOnBgMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
            return@Column
        }

        val groupedRooms = joinedRooms
            .groupBy { Instant.parse(it.createdAt).atZone(ZoneOffset.UTC).toLocalDate() }
            .toSortedMap(compareByDescending { it })

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 100.dp)
        ) {
            groupedRooms.forEach { (date, rooms) ->
                stickyHeader {
                    Text(
                        text = date.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")),
                        style = KtType.bodyBold,
                        color = KtOnBgMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(KtBg)
                            .padding(vertical = 8.dp)
                    )
                }
                items(rooms, key = { "joined_${it.roomCode}" }) { room ->
                    AvailableRoomItem(currentUser = currentUser, room = room) {
                        onJoinRoom(room.roomCode)
                    }
                }
            }
        }
    }
}
