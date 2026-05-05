package com.vraj.kaaditiri.viewmodel

import android.speech.tts.Voice
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.domain.repository.AuthRepository
import com.vraj.kaaditiri.domain.repository.GameRepository
import com.vraj.kaaditiri.domain.repository.SettingsRepository
import com.vraj.kaaditiri.ui.model.ProfileUiState
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.util.TextToSpeechHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val authRepository: AuthRepository,
    private val gameRepository: GameRepository,
    private val settingsRepository: SettingsRepository,
    private val textToSpeechHelper: TextToSpeechHelper
) : BaseViewModel(settingsRepository, textToSpeechHelper) {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    private val _isImagePickerShown = MutableStateFlow(false)
    val isImagePickerShown = _isImagePickerShown.asStateFlow()

    private val _hasUserDataChanged = MutableStateFlow(false)
    val hasUserDataChanged = _hasUserDataChanged.asStateFlow()

    private var userData = User()
    private var voiceChangeJob: Job? = null

    fun loadCurrentUser() {
        viewModelScope.launch {
            startLoading()
            with(authRepository) {
                getCurrentUserEmail()?.let { email ->
                    _uiState.update { it.copy(email = email) }
                }
                getUserData().collect { result ->
                    result
                        .onSuccess { onLoadCurrentUserSuccess(it) }
                        .onFailure { onLoadCurrentUserFailure(it) }
                }
            }
        }
    }

    fun onUsernameChange(username: String) {
        if (username.length > 16)
            return
        _uiState.update { it.copy(username = username) }
        _hasUserDataChanged.value = userData.username != username
    }

    fun onUserImageChange(image: Int) {
        _uiState.update { it.copy(selectedImage = image) }
        _hasUserDataChanged.value =
            userData.profilePicture != ProfileUiState.availableImages.indexOf(image)
    }

    fun onImagePickerShown(show: Boolean) {
        _isImagePickerShown.value = show
    }

    fun sendPasswordReset() {
        viewModelScope.launch {
            startLoading()
            authRepository.getCurrentUserEmail()?.let { email ->
                authRepository.sendPasswordResetEmail(email)
                    .collect { result -> 
                        stopLoading()
                        result.onFailure { onFailure(it) } 
                    }
                showToast(AppToast.StringResource(R.string.txt_password_reset_email_sent))
            } ?: stopLoading()
        }
    }

    fun saveProfile() {
        _uiState.update { it.copy(username = it.username.trim()) }
        if (uiState.value.username.isBlank()) {
            showToast(AppToast.StringResource(R.string.error_create_room))
            return
        }

        viewModelScope.launch {
            startLoading()
            val userId = auth.currentUser?.uid ?: run {
                stopLoading()
                return@launch
            }
            val user = User(
                userId = userId,
                username = _uiState.value.username,
                profilePicture = ProfileUiState.availableImages.indexOf(_uiState.value.selectedImage)
            )
            authRepository.updateUserData(userId, user).collect { }
            stopLoading()
            _hasUserDataChanged.value = false
            userData = user
        }
    }

    fun setVoiceCommsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setVoiceCommsEnabled(enabled) }
    }

    fun setVoiceLanguage(languageCode: String) {
        viewModelScope.launch {
            settingsRepository.setVoiceLanguage(languageCode)
            textToSpeechHelper.setLanguage(languageCode)
            delay(250)
            loadAvailableVoices()
            availableVoices.value.firstOrNull()?.let {
                setVoice(it)
            }
        }
    }

    fun setVoice(voice: Voice) {
        voiceChangeJob?.cancel()
        voiceChangeJob = viewModelScope.launch {
            settingsRepository.setVoiceName(voice.name)
            textToSpeechHelper.setVoice(voice)
        }
    }

    fun setVoiceAndPlayTestMessage(voice: Voice, message: String) {
        voiceChangeJob?.cancel()
        voiceChangeJob = viewModelScope.launch {
            settingsRepository.setVoiceName(voice.name)
            textToSpeechHelper.setVoice(voice)
            delay(500)
            textToSpeechHelper.speak(message)
        }
    }

    fun logout() {
        authRepository.logout()
        authRepository.removeAllListeners(userData.userId)
        gameRepository.removeAllListeners()
    }

    fun deleteAccount() {
        viewModelScope.launch {
            startLoading()
            authRepository.deleteAccount().collect { result ->
                stopLoading()
                result.onFailure { onFailure(it) }
            }
        }
    }

    private fun onLoadCurrentUserSuccess(user: User) {
        userData = user
        _uiState.update {
            it.copy(
                username = user.username,
                selectedImage = ProfileUiState.getImageId(user.profilePicture),
                isLoading = false
            )
        }
    }

    private fun startLoading() {
        if (uiState.value.isLoading)
            return
        _uiState.update { it.copy(isLoading = true) }
    }

    private fun stopLoading() {
        if (!uiState.value.isLoading)
            return
        _uiState.update { it.copy(isLoading = false) }
    }

    private fun onLoadCurrentUserFailure(throwable: Throwable) {
        showToast(AppToast.Message(throwable.message ?: "An unknown error occurred"))
        _uiState.update { it.copy(isLoading = false) }
    }
}
