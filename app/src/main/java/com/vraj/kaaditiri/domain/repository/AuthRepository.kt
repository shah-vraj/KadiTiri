package com.vraj.kaaditiri.domain.repository

import com.google.firebase.auth.AuthResult
import com.vraj.kaaditiri.data.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    suspend fun login(email: String, password: String): Flow<Result<AuthResult>>

    suspend fun signup(email: String, password: String, username: String): Flow<Result<Unit>>

    fun getUserData(userId: String): Flow<Result<User>>

    suspend fun updateUserData(userId: String, user: User): Flow<Result<Unit>>

    fun logout()

    fun removeAllListeners(userId: String)
}