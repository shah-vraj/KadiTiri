package com.vraj.kaaditiri.viewmodel

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.domain.repository.AuthRepository
import com.vraj.kaaditiri.domain.repository.SettingsRepository
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.util.TextToSpeechHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    settingsRepository: SettingsRepository,
    textToSpeechHelper: TextToSpeechHelper
) : BaseViewModel(settingsRepository, textToSpeechHelper) {

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(@param:StringRes val message: Int) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    private val _isOnLoginScreen = MutableStateFlow(false)
    val isOnLoginScreen = _isOnLoginScreen.asStateFlow()

    private val _loginEmail = MutableStateFlow("")
    val loginEmail = _loginEmail.asStateFlow()

    private val _loginPassword = MutableStateFlow("")
    val loginPassword = _loginPassword.asStateFlow()

    private val _signUpUsername = MutableStateFlow("")
    val signUpUsername = _signUpUsername.asStateFlow()

    private val _signUpEmail = MutableStateFlow("")
    val signUpEmail = _signUpEmail.asStateFlow()

    private val _signUpPassword = MutableStateFlow("")
    val signUpPassword = _signUpPassword.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    fun setIsOnLoginScreen(isOnLoginScreen: Boolean) {
        _isOnLoginScreen.value = isOnLoginScreen
    }

    fun onLoginEmailChange(email: String) {
        _loginEmail.value = email
    }

    fun onLoginPasswordChange(password: String) {
        _loginPassword.value = password
    }

    fun onSignUpUsernameChange(username: String) {
        if (username.length <= 15)
            _signUpUsername.value = username
    }

    fun onSignUpEmailChange(email: String) {
        _signUpEmail.value = email
    }

    fun onSignUpPasswordChange(password: String) {
        _signUpPassword.value = password
    }

    fun onLoginClicked() {
        val email = loginEmail.value.trim()
        val password = loginPassword.value.trim()

        areEmailAndPasswordValid(email, password).let { (isValid, message) ->
            if (isValid.not()) {
                message?.let { showToast(AppToast.StringResource(it)) }
                return
            }
        }

        viewModelScope.launch {
            setAuthState(AuthState.Loading)
            authRepository.login(email, password)
                .collect { result ->
                    result
                        .onSuccess { onLoginSuccess() }
                        .onFailure { onAuthFailure(it) }
                }
        }
    }

    fun onSignupClicked() {
        val username = signUpUsername.value.trim()
        val email = signUpEmail.value.trim()
        val password = signUpPassword.value.trim()

        if (username.isEmpty()) {
            showToast(AppToast.StringResource(R.string.username_empty))
            return
        }

        areEmailAndPasswordValid(email, password).let { (isValid, message) ->
            if (isValid.not()) {
                message?.let { showToast(AppToast.StringResource(it)) }
                return
            }
        }

        viewModelScope.launch {
            setAuthState(AuthState.Loading)
            authRepository.signup(email, password, username)
                .collect { result ->
                    result
                        .onSuccess { onSignUpSuccess() }
                        .onFailure { onAuthFailure(it) }
                }
        }
    }

    fun validateEmail(email: String): Boolean {
        if (!isEmailValid(email)) {
            showToast(AppToast.StringResource(R.string.txt_please_enter_valid_email_to_continue))
            return false
        }
        return true
    }

    fun sendPasswordResetMail(email: String) {
        viewModelScope.launch {
            authRepository.sendPasswordResetEmail(email)
                .collect { result -> result.onFailure { onFailure(it) } }
            showToast(AppToast.StringResource(R.string.txt_password_reset_email_sent))
        }
    }

    fun setAuthState(state: AuthState) {
        _authState.value = state
    }

    private fun areEmailAndPasswordValid(email: String, password: String): Pair<Boolean, Int?> {
        if (!isEmailValid(email))
            return false to R.string.email_not_valid

        if (password.length < 6)
            return false to R.string.password_too_short

        return true to null
    }

    private fun onLoginSuccess() {
        setAuthState(AuthState.Success(R.string.txt_login_successful))
        _loginEmail.value = ""
        _loginPassword.value = ""
    }

    private fun onSignUpSuccess() {
        showToast(AppToast.StringResource(R.string.txt_signup_successful))
        setAuthState(AuthState.Idle)
        _signUpUsername.value = ""
        _signUpEmail.value = ""
        _signUpPassword.value = ""
    }

    private fun isEmailValid(email: String): Boolean =
        !(email.isBlank() || Patterns.EMAIL_ADDRESS.matcher(email).matches().not())

    private fun onAuthFailure(throwable: Throwable) {
        setAuthState(AuthState.Error(throwable.message ?: "An unknown error occurred"))
    }
}
