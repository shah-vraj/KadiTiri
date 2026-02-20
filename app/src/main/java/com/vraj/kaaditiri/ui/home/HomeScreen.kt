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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.vraj.kaaditiri.ui.getAlertDialogDataFor
import com.vraj.kaaditiri.ui.model.BottomNavigationItemData
import com.vraj.kaaditiri.ui.model.BottomNavigationItemData.BottomNavImage.BottomNavImageVector
import com.vraj.kaaditiri.util.AlertDialogType
import com.vraj.kaaditiri.viewmodel.MainViewModel

@Composable
fun HomeScreen(viewModel: MainViewModel, onProfileClicked: () -> Unit) {
    val availableRooms by viewModel.filteredAvailableRooms.collectAsState()
    val joinedRooms by viewModel.joinedRooms.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val bottomNavigationItems = listOf(
        BottomNavigationItemData(
            image = BottomNavImageVector(Icons.Default.AddCircle),
            text = stringResource(R.string.txt_new_room),
            onClick = viewModel::createRoom
        ),
        BottomNavigationItemData(
            image = BottomNavImageVector(Icons.Default.Person),
            text = stringResource(R.string.txt_profile),
            onClick = onProfileClicked
        )
    )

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
                        Text(
                            text = stringResource(R.string.txt_all_available_rooms_to_join),
                            style = typography.titleLarge,
                            color = colorScheme.onPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.txt_search_by_room_or_host),
                                    color = colorScheme.primary.copy(alpha = 0.6f)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Search,
                                    contentDescription = "Search",
                                    tint = colorScheme.primary.copy(alpha = 0.6f)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors().copy(
                                focusedContainerColor = colorScheme.onPrimary,
                                unfocusedContainerColor = colorScheme.onPrimary,
                                focusedTextColor = colorScheme.primary,
                                unfocusedTextColor = colorScheme.primary
                            )
                        )
                    }

                    if (availableRooms.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.txt_no_rooms_available),
                                style = typography.labelMedium,
                                color = colorScheme.onPrimary.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                            )
                        }
                    } else {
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
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.txt_all_joined_rooms),
                            style = typography.titleLarge,
                            color = colorScheme.onPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (joinedRooms.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.txt_no_rooms_joined),
                                style = typography.labelMedium,
                                color = colorScheme.onPrimary.copy(alpha = 0.7f),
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
                        .background(colorScheme.onPrimary)
                        .padding(16.dp)
                ) {
                    bottomNavigationItems.forEach { BottomNavigationItem(it) }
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
                    text = room.getRoomStateForJoinedRoom(),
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

@Composable
private fun BottomNavigationItem(data: BottomNavigationItemData) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = data.onClick
            )
            .padding(5.dp)
    ) {
        when (val image = data.image) {
            is BottomNavImageVector -> {
                Icon(
                    imageVector = image.icon,
                    contentDescription = "",
                    tint = colorScheme.primary
                )
            }
        }


        Text(
            text = data.text,
            style = typography.titleSmall,
            color = colorScheme.primary
        )
    }
}
