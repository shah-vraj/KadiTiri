package com.vraj.kaaditiri.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R

@Composable
fun HomeScreenFloatingActionButton(
    isFloatingButtonExtended: Boolean,
    isProcessing: Boolean = false,
    onClickExpandedFloatingButton: () -> Unit
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val extraPadding = if (bottomInset < 25.dp) bottomInset else 0.dp

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isProcessing)
                colorScheme.onPrimary.copy(alpha = 0.5f)
            else colorScheme.onPrimary
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(bottom = extraPadding)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !isProcessing,
                onClick = { onClickExpandedFloatingButton() }
            ),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 15.dp)
        ) {
            if (isProcessing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = colorScheme.primary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = stringResource(R.string.txt_plus),
                    style = typography.titleLarge,
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(visible = isFloatingButtonExtended) {
                Text(
                    text = stringResource(R.string.txt_new_room),
                    style = typography.labelMedium,
                    color = colorScheme.primary
                )
            }
        }
    }
}
