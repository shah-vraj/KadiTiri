package com.vraj.kaaditiri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.ui.components.Avatar
import com.vraj.kaaditiri.ui.model.GameUiState
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtDangerTint
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSuccessTint
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtType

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

    val cardBg: Color = when (didWon) {
        true -> KtSuccessTint
        false -> KtDangerTint
        null -> KtSurface
    }

    val hostUser = room.participants.firstOrNull { it.userId == room.host }
    val avatarIndex = hostUser?.profilePicture ?: 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(1.dp, KtBorder, RoundedCornerShape(14.dp))
            .clickable { triggerClick.value = true }
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(profilePictureIndex = avatarIndex, size = 44.dp)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.txt_room_and_code, room.roomCode),
                style = KtType.bodyBold,
                color = KtOnBg
            )
            Text(
                text = stringResource(R.string.txt_host_and_name, room.getHostname()),
                style = KtType.caption,
                color = KtOnBgMuted,
                modifier = Modifier.basicMarquee(3)
            )
        }

        Text(
            text = "${room.participants.size}/4",
            style = KtType.tabularBodyBold,
            color = KtOnBg
        )
    }

    if (triggerClick.value) {
        onJoin()
        triggerClick.value = false
    }
}
