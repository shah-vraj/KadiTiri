package com.vraj.kaaditiri.viewmodel

import android.speech.tts.Voice
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vraj.kaaditiri.domain.repository.SettingsRepository
import com.vraj.kaaditiri.ui.model.AlertDialogData
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.util.TextToSpeechHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@Suppress("PropertyName")
abstract class BaseViewModel(
    private val settingsRepository: SettingsRepository,
    private val textToSpeechHelper: TextToSpeechHelper
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<AppToast>(AppToast.Nothing)
    val toastMessage: StateFlow<AppToast> = _toastMessage.asStateFlow()

    private val _showAlertDialog = MutableStateFlow<AlertDialogData?>(null)
    val showAlertDialog = _showAlertDialog.asStateFlow()

    protected val _hasVoiceCommsEnabled = MutableStateFlow(true)
    val hasVoiceCommsEnabled = _hasVoiceCommsEnabled.asStateFlow()

    protected val _voiceLanguage = MutableStateFlow("en")
    val voiceLanguage = _voiceLanguage.asStateFlow()

    protected val _voiceName = MutableStateFlow("")
    val voiceName = _voiceName.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<Voice>>(emptyList())
    val availableVoices = _availableVoices.asStateFlow()

    protected val languageCode: String
        get() = when (voiceLanguage.value) {
            "gu" -> "gu"
            "hi" -> "hi"
            "en-GB" -> "en"
            else -> "en"
        }
    protected val countryCode: String
        get() = when (voiceLanguage.value) {
            "gu" -> "IN"
            "hi" -> "IN"
            "en-GB" -> "GB"
            else -> "US"
        }

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.hasVoiceCommsEnabled,
                settingsRepository.voiceLanguage,
                settingsRepository.voiceName
            ) { enabled, language, name ->
                _hasVoiceCommsEnabled.value = enabled
                _voiceLanguage.value = language
                _voiceName.value = name
            }.collect()
        }
    }

    fun showToast(appToast: AppToast) {
        _toastMessage.value = appToast
    }

    fun onToastMessageShown() {
        _toastMessage.value = AppToast.Nothing
    }

    fun showAlertDialog(alertDialogData: AlertDialogData?) {
        _showAlertDialog.value = alertDialogData
    }

    fun loadAvailableVoices() {
        _availableVoices.value = textToSpeechHelper.getVoices(languageCode, countryCode)
    }

    fun setVoiceFromName(voiceName: String) {
        availableVoices.value.find { it.name == voiceName }?.let {
            textToSpeechHelper.setVoice(it)
        }
    }

    protected fun onFailure(throwable: Throwable) {
        showToast(AppToast.Message(throwable.message ?: "An unknown error occurred"))
    }
}