package com.vraj.kaaditiri.data.models

data class User(
    val userId: String = "",
    val username: String = "",
    val profilePicture: Int = if (username.isEmpty()) 0 else (username[0].uppercaseChar().code % 18)
)