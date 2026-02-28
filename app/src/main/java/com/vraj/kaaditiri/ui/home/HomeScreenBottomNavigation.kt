package com.vraj.kaaditiri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.ui.model.BottomNavigationItemData
import com.vraj.kaaditiri.ui.model.BottomNavigationItemData.BottomNavImage.BottomNavImageVector

@Composable
fun HomeScreenBottomNavigation(
    bottomNavigationItems: List<BottomNavigationItemData>,
    selectedScreenType: HomeScreenType
) {
    Row(
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .background(colorScheme.onPrimary)
            .padding(16.dp)
    ) {
        bottomNavigationItems.forEach {
            BottomNavigationItem(it, it.type == selectedScreenType)
        }
    }
}

@Composable
private fun BottomNavigationItem(data: BottomNavigationItemData, isSelected: Boolean) {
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
                    tint = if (isSelected)
                        colorScheme.primary
                    else colorScheme.primary.copy(alpha = 0.5f)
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