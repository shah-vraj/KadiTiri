package com.vraj.kaaditiri.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.ui.model.ProfileUiState
import com.vraj.kaaditiri.ui.theme.KtSurface2

/**
 * Renders an avatar from the bundled `ic_profile_*` drawable set. An optional [ringColor]
 * draws a 2dp ring around the avatar — accent for hosts, highlight for the active player.
 */
@Composable
fun Avatar(
    profilePictureIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    ringColor: Color? = null
) {
    val ringWidth = if (ringColor != null) 2.dp else 0.dp
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(KtSurface2)
            .then(
                if (ringColor != null) Modifier.border(ringWidth, ringColor, CircleShape)
                else Modifier
            )
    ) {
        Image(
            painter = painterResource(id = ProfileUiState.getImageId(profilePictureIndex)),
            contentDescription = "User Avatar",
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .padding(4.dp)
        )
    }
}
