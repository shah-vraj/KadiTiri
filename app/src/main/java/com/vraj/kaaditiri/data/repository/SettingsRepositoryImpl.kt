package com.vraj.kaaditiri.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vraj.kaaditiri.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private object PreferencesKeys {
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val HAS_VOICE_COMMS_ENABLED = booleanPreferencesKey("has_voice_comms_enabled")
        val VOICE_LANGUAGE = stringPreferencesKey("voice_language")
        val VOICE_NAME = stringPreferencesKey("voice_name")
    }

    override val hasCompletedOnboarding: Flow<Boolean> = dataStore.data.map {
        it[PreferencesKeys.HAS_COMPLETED_ONBOARDING] ?: false
    }
    override val hasVoiceCommsEnabled: Flow<Boolean> = dataStore.data.map {
        it[PreferencesKeys.HAS_VOICE_COMMS_ENABLED] ?: true
    }
    override val voiceLanguage: Flow<String> = dataStore.data.map {
        it[PreferencesKeys.VOICE_LANGUAGE] ?: "en"
    }
    override val voiceName: Flow<String> = dataStore.data.map {
        it[PreferencesKeys.VOICE_NAME] ?: ""
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit {
            it[PreferencesKeys.HAS_COMPLETED_ONBOARDING] = completed
        }
    }

    override suspend fun setVoiceCommsEnabled(enabled: Boolean) {
        dataStore.edit {
            it[PreferencesKeys.HAS_VOICE_COMMS_ENABLED] = enabled
        }
    }

    override suspend fun setVoiceLanguage(language: String) {
        dataStore.edit {
            it[PreferencesKeys.VOICE_LANGUAGE] = language
        }
    }

    override suspend fun setVoiceName(name: String) {
        dataStore.edit {
            it[PreferencesKeys.VOICE_NAME] = name
        }
    }
}
