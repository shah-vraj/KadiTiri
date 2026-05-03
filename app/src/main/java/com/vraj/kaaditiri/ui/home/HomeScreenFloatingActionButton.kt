package com.vraj.kaaditiri.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtType
import com.vraj.kaaditiri.ui.theme.PoppinsFontFamily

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
            .padding(end = 8.dp, bottom = extraPadding + 8.dp)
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = if (isFloatingButtonExtended) 18.dp else 0.dp)
                .padding(vertical = 0.dp)
                .then(if (isFloatingButtonExtended) Modifier else Modifier.size(56.dp))
        ) {
            if (isProcessing) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(56.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = KtOnBg,
                        strokeWidth = 2.dp
                    )
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(if (isFloatingButtonExtended) 24.dp else 56.dp)
                ) {
                    Text(
                        text = stringResource(R.string.txt_plus),
                        color = KtOnBg,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 28.sp
                    )
                }
            }

            AnimatedVisibility(visible = isFloatingButtonExtended && !isProcessing) {
                Text(
                    text = stringResource(R.string.txt_new_room),
                    style = KtType.bodyBold,
                    color = KtOnBg
                )
            }
        }
    }
}
