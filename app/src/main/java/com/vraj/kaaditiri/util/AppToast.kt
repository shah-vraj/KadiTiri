package com.vraj.kaaditiri.util

import androidx.annotation.StringRes

sealed class AppToast {
    data class StringResource(@param:StringRes val id: Int) : AppToast()
    data class Message(val message: String) : AppToast()
    data object Nothing : AppToast()
}