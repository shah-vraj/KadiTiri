package com.vraj.kaaditiri.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val hasCompletedOnboarding: Flow<Boolean>
    val hasVoiceCommsEnabled: Flow<Boolean>
    val voiceLanguage: Flow<String>
    val voiceName: Flow<String>

    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun setVoiceCommsEnabled(enabled: Boolean)

    suspend fun setVoiceLanguage(language: String)

    suspend fun setVoiceName(name: String)
}
