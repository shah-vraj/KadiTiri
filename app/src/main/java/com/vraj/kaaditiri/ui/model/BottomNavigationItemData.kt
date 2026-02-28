package com.vraj.kaaditiri.ui.model

import androidx.compose.ui.graphics.vector.ImageVector
import com.vraj.kaaditiri.ui.home.HomeScreenType

data class BottomNavigationItemData(
    val type: HomeScreenType,
    val image: BottomNavImage,
    val text: String,
    val onClick: () -> Unit
) {

    sealed class BottomNavImage {
        data class BottomNavImageVector(val icon: ImageVector) : BottomNavImage()
    }
}
