package com.vraj.kaaditiri.ui.model

import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavigationItemData(
    val image: BottomNavImage,
    val text: String,
    val onClick: () -> Unit
) {

    sealed class BottomNavImage {
        data class BottomNavImageVector(val icon: ImageVector) : BottomNavImage()
    }
}
