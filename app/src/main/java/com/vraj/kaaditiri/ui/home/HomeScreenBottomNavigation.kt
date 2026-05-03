package com.vraj.kaaditiri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.ui.model.BottomNavigationItemData
import com.vraj.kaaditiri.ui.model.BottomNavigationItemData.BottomNavImage.BottomNavImageVector
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtType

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
            .background(KtSurface)
            .border(1.dp, KtBorder)
            .navigationBarsPadding()
            .height(64.dp)
            .padding(horizontal = 8.dp)
    ) {
        bottomNavigationItems.forEach {
            BottomNavigationItem(it, it.type == selectedScreenType)
        }
    }
}

@Composable
private fun BottomNavigationItem(data: BottomNavigationItemData, isSelected: Boolean) {
    val tint = if (isSelected) KtAccent else KtOnBgMuted

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = data.onClick
            )
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) {
        when (val image = data.image) {
            is BottomNavImageVector -> {
                Icon(
                    imageVector = image.icon,
                    contentDescription = data.text,
                    tint = tint
                )
            }
        }

        Text(
            text = data.text,
            style = KtType.caption,
            color = tint
        )
    }
}
