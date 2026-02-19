package com.vraj.kaaditiri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.ui.HandleAlertDialog
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.getAlertDialogDataFor
import com.vraj.kaaditiri.util.AlertDialogType
import com.vraj.kaaditiri.viewmodel.MainViewModel

@Composable
fun HomeScreen(viewModel: MainViewModel, onProfileClicked: () -> Unit) {
    val availableRooms by viewModel.filteredAvailableRooms.collectAsState()
    val joinedRooms by viewModel.joinedRooms.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.removeCurrentRoomListener()
    }

    HandleToast(viewModel)

    HandleAlertDialog(viewModel)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 25.dp)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(15.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 25.dp)
                ) {
                    item {
                        BaseButton(text = stringResource(R.string.txt_new_room)) {
                            viewModel.createRoom()
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item {
                        Text(
                            text = stringResource(R.string.txt_all_available_rooms_to_join),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BaseTextField(
                                text = searchQuery,
                                onValueChanged = viewModel::onSearchQueryChange,
                                placeholder = stringResource(R.string.txt_search_by_room_or_host)
                            )

                            if (availableRooms.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.txt_no_rooms_available),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 16.dp)
                                )
                            }
                        }
                    }

                    item {
                        Box(modifier = Modifier.heightIn(max = 300.dp)) {
                            LazyColumn(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(15.dp),
                            ) {
                                items(
                                    availableRooms.entries.toList(),
                                    key = { "available_${it.key}" }
                                ) { (roomCode, room) ->
                                    AvailableRoomItem(roomCode = roomCode, room = room) {
                                        getAlertDialogDataFor(
                                            AlertDialogType.JoinRoom(roomCode) {
                                                viewModel.showAlertDialog(null)
                                                viewModel.onRoomCodeChange(roomCode)
                                                viewModel.joinRoom()
                                            }
                                        ).apply { viewModel.showAlertDialog(this) }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.txt_all_joined_rooms),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (joinedRooms.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.txt_no_rooms_joined),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                            )
                        }
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .heightIn(max = 300.dp)
                                    .padding(bottom = 40.dp)
                            ) {
                                LazyColumn(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(15.dp),
                                ) {
                                    items(
                                        joinedRooms.entries.toList(),
                                        key = { "joined_${it.key}" }
                                    ) { (roomCode, room) ->
                                        AvailableRoomItem(roomCode = roomCode, room = room) {
                                            getAlertDialogDataFor(
                                                AlertDialogType.JoinRoom(roomCode) {
                                                    viewModel.showAlertDialog(null)
                                                    viewModel.onRoomCodeChange(roomCode)
                                                    viewModel.joinRoom()
                                                }
                                            ).apply { viewModel.showAlertDialog(this) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                        .background(MaterialTheme.colorScheme.onPrimary)
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onProfileClicked() }
                            .padding(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = stringResource(R.string.txt_profile),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AvailableRoomItem(roomCode: String, room: RoomDto, onJoin: @Composable () -> Unit) {
    val triggerClick = remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { triggerClick.value = true },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.txt_room_and_code, roomCode),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(
                        R.string.txt_host_and_name,
                        room.toUiState(roomCode).getHostname()
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .basicMarquee(3)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.txt_no_of_players, room.participants.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = room.getRoomStateForJoinedRoom(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (triggerClick.value) {
        onJoin()
        triggerClick.value = false
    }
}
