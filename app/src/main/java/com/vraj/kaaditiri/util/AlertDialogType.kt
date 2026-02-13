package com.vraj.kaaditiri.util

sealed class AlertDialogType {

    data class JoinRoom(
        val roomCode: String,
        val onJoin: () -> Unit
    ) : AlertDialogType()

    data class Logout(
        val onLogout: () -> Unit
    ) : AlertDialogType()
}