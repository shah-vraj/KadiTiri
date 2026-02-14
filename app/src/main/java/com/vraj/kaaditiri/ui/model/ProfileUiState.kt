package com.vraj.kaaditiri.ui.model

import com.vraj.kaaditiri.R

data class ProfileUiState(
    val username: String = "",
    val email: String = "",
    val selectedImage: Int = R.drawable.ic_profile_0,
    val isLoading: Boolean = true
) {
    companion object {
        val availableImages = listOf(
            R.drawable.ic_profile_0,
            R.drawable.ic_profile_1,
            R.drawable.ic_profile_2,
            R.drawable.ic_profile_3,
            R.drawable.ic_profile_4,
            R.drawable.ic_profile_5,
            R.drawable.ic_profile_6,
            R.drawable.ic_profile_7,
            R.drawable.ic_profile_8,
            R.drawable.ic_profile_9,
            R.drawable.ic_profile_10,
            R.drawable.ic_profile_11,
            R.drawable.ic_profile_12,
            R.drawable.ic_profile_13,
            R.drawable.ic_profile_14,
            R.drawable.ic_profile_15,
            R.drawable.ic_profile_16,
            R.drawable.ic_profile_17
        )

        fun getImageId(profilePicture: Int): Int =
            availableImages.getOrElse(profilePicture) { availableImages.first() }
    }
}
