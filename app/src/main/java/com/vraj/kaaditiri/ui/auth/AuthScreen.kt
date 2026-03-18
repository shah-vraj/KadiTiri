package com.vraj.kaaditiri.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    val isOnLoginScreen by authViewModel.isOnLoginScreen.collectAsState()
    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthViewModel.AuthState.Success -> {
                authViewModel.showToast(AppToast.StringResource(state.message))
                onLoginSuccess()
            }

            is AuthViewModel.AuthState.Error ->
                authViewModel.showToast(AppToast.Message(state.message))

            else -> { }
        }.also { authViewModel.setAuthState(AuthViewModel.AuthState.Idle) }
    }

    HandleToast(authViewModel)

    AnimatedContent(
        targetState = isOnLoginScreen,
        transitionSpec = {
            fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
        },
        label = "AuthScreenAnimation"
    ) {
        if (it)
            LoginScreen(authViewModel)
        else
            SignupScreen(authViewModel)
    }
}
