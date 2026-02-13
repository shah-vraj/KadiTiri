package com.vraj.kaaditiri.di

import com.vraj.kaaditiri.data.repository.AuthRepositoryImpl
import com.vraj.kaaditiri.data.repository.GameRepositoryImpl
import com.vraj.kaaditiri.data.repository.SettingsRepositoryImpl
import com.vraj.kaaditiri.domain.repository.AuthRepository
import com.vraj.kaaditiri.domain.repository.GameRepository
import com.vraj.kaaditiri.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}