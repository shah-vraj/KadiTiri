package com.vraj.kaaditiri.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.House
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.HandleAlertDialog
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.ui.getAlertDialogDataFor
import com.vraj.kaaditiri.ui.home.HomeScreenType.AvailableRooms
import com.vraj.kaaditiri.ui.home.HomeScreenType.History
import com.vraj.kaaditiri.ui.home.HomeScreenType.Profile
import com.vraj.kaaditiri.ui.model.BottomNavigationItemData
import com.vraj.kaaditiri.ui.model.BottomNavigationItemData.BottomNavImage.BottomNavImageVector
import com.vraj.kaaditiri.ui.profile.ProfileScreen
import com.vraj.kaaditiri.util.AlertDialogType
import com.vraj.kaaditiri.viewmodel.MainViewModel
import com.vraj.kaaditiri.viewmodel.ProfileViewModel

sealed interface HomeScreenType {
    object AvailableRooms : HomeScreenType
    object History : HomeScreenType
    object Profile : HomeScreenType
}

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    profileViewModel: ProfileViewModel,
    onHowToPlayClick: () -> Unit,
    onLogout: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()
    val availableRooms by viewModel.filteredAvailableRooms.collectAsState()
    val joinedRooms by viewModel.joinedRooms.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isFloatingButtonExtended by viewModel.isFloatingButtonExtended.collectAsState()
    val currentHomeScreenType by viewModel.currentHomeScreenType.collectAsState()
    val voiceName by viewModel.voiceName.collectAsState()
    val user by viewModel.user.collectAsState()
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()

    val bottomNavigationItems = listOf(
        BottomNavigationItemData(
            type = AvailableRooms,
            image = BottomNavImageVector(Icons.Default.House),
            text = stringResource(R.string.txt_rooms),
            onClick = { viewModel.setCurrentHomeScreenType(AvailableRooms) }
        ),
        BottomNavigationItemData(
            type = History,
            image = BottomNavImageVector(Icons.Default.History),
            text = stringResource(R.string.txt_history),
            onClick = { viewModel.setCurrentHomeScreenType(History) }
        ),
        BottomNavigationItemData(
            type = Profile,
            image = BottomNavImageVector(Icons.Default.Person),
            text = stringResource(R.string.txt_profile),
            onClick = { viewModel.setCurrentHomeScreenType(Profile) }
        )
    )

    LaunchedEffect(lifecycleState) {
        if (lifecycleState == Lifecycle.State.RESUMED)
            viewModel.removeCurrentRoomListener()
    }

    LaunchedEffect(voiceName) {
        with(viewModel) {
            addTextToSpeechInitListener {
                loadAvailableVoices()
                setVoiceFromName(voiceName)
            }
        }
    }

    HandleToast(viewModel)

    HandleAlertDialog(viewModel)

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = { HomeScreenBottomNavigation(bottomNavigationItems, currentHomeScreenType) },
        floatingActionButtonPosition = FabPosition.EndOverlay,
        floatingActionButton = {
            HomeScreenFloatingActionButton(
                isFloatingButtonExtended = isFloatingButtonExtended,
                isProcessing = uiState.isProcessing
            ) {
                if (isFloatingButtonExtended) {
                    viewModel.createRoom()
                    return@HomeScreenFloatingActionButton
                }
                viewModel.startFloatingButtonExpandJob()
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp)
        ) {
            when (currentHomeScreenType) {
                AvailableRooms -> OpenRoomsScreen(
                    searchQuery = searchQuery,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    availableRooms = availableRooms,
                    onJoinRoom = { roomCode ->
                        getAlertDialogDataFor(
                            AlertDialogType.JoinRoom(roomCode) {
                                viewModel.showAlertDialog(null)
                                viewModel.joinRoom(roomCode)
                            }
                        ).apply { viewModel.showAlertDialog(this) }
                    }
                )

                History -> HistoryScreen(
                    currentUser = user,
                    joinedRooms = joinedRooms,
                    onJoinRoom = { roomCode ->
                        getAlertDialogDataFor(
                            AlertDialogType.JoinRoom(roomCode) {
                                viewModel.showAlertDialog(null)
                                viewModel.joinRoom(roomCode)
                            }
                        ).apply { viewModel.showAlertDialog(this) }
                    }
                )

                Profile -> ProfileScreen(
                    profileViewModel = profileViewModel,
                    onLogout = onLogout,
                    onHowToPlayClick = {
                        viewModel.setIsShowingOnboardingFromProfile(true)
                        onHowToPlayClick()
                    }
                )
            }
        }
    }
}
