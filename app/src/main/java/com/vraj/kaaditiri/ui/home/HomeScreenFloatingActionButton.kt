package com.vraj.kaaditiri.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
inline fun HomeScreenFloatingActionButton(
    isFloatingButtonExtended: Boolean,
    crossinline onClickExpandedFloatingButton: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = colorScheme.onPrimary),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .padding(bottom = 25.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onClickExpandedFloatingButton() }
            ),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 15.dp)
        ) {
            Text(
                text = stringResource(R.string.txt_plus),
                style = typography.titleLarge,
                color = colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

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