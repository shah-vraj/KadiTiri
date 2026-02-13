package com.vraj.kaaditiri.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val hasCompletedOnboarding: Flow<Boolean>

    suspend fun setOnboardingCompleted(completed: Boolean)
}
