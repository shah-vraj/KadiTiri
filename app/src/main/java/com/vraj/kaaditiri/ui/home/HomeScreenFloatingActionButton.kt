package com.vraj.kaaditiri.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtType

@Composable
fun HomeScreenFloatingActionButton(
    isFloatingButtonExtended: Boolean,
    isProcessing: Boolean = false,
    onClickExpandedFloatingButton: () -> Unit
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val extraPadding = if (bottomInset < 25.dp) bottomInset else 0.dp

    val shape = if (isFloatingButtonExtended) RoundedCornerShape(28.dp) else CircleShape
    val bg = if (isProcessing) KtAccent.copy(alpha = 0.5f) else KtAccent

    Box(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(end = 12.dp, bottom = extraPadding + 8.dp)
            .height(56.dp)
            .shadow(elevation = 24.dp, shape = shape)
            .clip(shape)
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !isProcessing,
                onClick = { onClickExpandedFloatingButton() }
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxHeight()
                .then(
                    if (isFloatingButtonExtended) Modifier.padding(horizontal = 20.dp)
                    else Modifier.width(56.dp)
                )
        ) {
            if (isProcessing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = KtOnBg,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.txt_new_room),
                    tint = KtOnBg,
                    modifier = Modifier.size(28.dp)
                )
            }
            AnimatedVisibility(visible = isFloatingButtonExtended && !isProcessing) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.txt_new_room),
                        style = KtType.bodyBold,
                        color = KtOnBg
                    )
                }
            }
        }
    }
}
