package com.vraj.kaaditiri.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.util.ProfileScreenRoute
import com.vraj.kaaditiri.viewmodel.MainViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun HomeScreen(viewModel: MainViewModel, navController: NavController) {
    val roomCode by viewModel.roomCode.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val buttonText by remember(selectedTabIndex) {
        derivedStateOf {
            if (selectedTabIndex == 0) R.string.txt_new_room else R.string.txt_join_room
        }
    }

    HandleToast(viewModel)

    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(MaterialTheme.colorScheme.onPrimary)
                .padding(16.dp)
                .padding(bottom = 16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { navController.navigate(ProfileScreenRoute) }
                    .padding(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = stringResource(R.string.txt_profile),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

        }

        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.txt_home_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                RoomJoinTypeTabRow(selectedTabIndex = selectedTabIndex) {
                    selectedTabIndex = it
                }
            }

            AnimatedVisibility(
                visible = selectedTabIndex == 1,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                BaseTextField(
                    text = roomCode,
                    onValueChanged = { viewModel.onRoomCodeChange(it) },
                    placeholder = stringResource(R.string.txt_enter_room_code)
                )
            }

            BaseButton(text = stringResource(buttonText)) {
                viewModel.apply {
                    if (selectedTabIndex == 0) createRoom() else joinRoom()
                }
            }
        }
    }
}

@Composable
fun RoomJoinTypeTabRow(
    modifier: Modifier = Modifier,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf(
        stringResource(R.string.txt_new_room),
        stringResource(R.string.txt_join_room)
    )
    val interactionSource = remember {
        object : MutableInteractionSource {
            override val interactions: Flow<Interaction> = emptyFlow()
            override suspend fun emit(interaction: Interaction) {}
            override fun tryEmit(interaction: Interaction): Boolean = true
        }
    }

    @Composable
    fun RoomJoinTypeTab(isSelected: Boolean, title: String) {
        val backgroundColor by animateColorAsState(
            targetValue = if (isSelected)
                MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.primary,
            label = ""
        )
        val contentColor by animateColorAsState(
            targetValue = if (isSelected)
                MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onPrimary,
            label = ""
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(backgroundColor)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.onPrimary,
                    RoundedCornerShape(8.dp)
                )
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = title,
                color = contentColor,
            )
        }
    }

    SecondaryTabRow(
        selectedTabIndex = selectedTabIndex,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
        divider = {},
        indicator = {},
        modifier = modifier
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTabIndex == index
            Tab(
                selected = isSelected,
                interactionSource = interactionSource,
                onClick = { onTabSelected(index) },
                text = { RoomJoinTypeTab(isSelected, title) }
            )
        }
    }
}
