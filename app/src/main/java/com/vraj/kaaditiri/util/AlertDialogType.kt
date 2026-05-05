package com.vraj.kaaditiri.util

sealed class AlertDialogType {

    data class JoinRoom(
        val roomCode: String,
        val onJoin: () -> Unit
    ) : AlertDialogType()

    data class Logout(
        val onLogout: () -> Unit
    ) : AlertDialogType()

    data class ForgotPassword(
        val email: String,
        val onForgotPassword: () -> Unit
    ) : AlertDialogType()

    data class DeleteAccount(
        val email: String,
        val onDeleteAccount: () -> Unit
    ) : AlertDialogType()
}