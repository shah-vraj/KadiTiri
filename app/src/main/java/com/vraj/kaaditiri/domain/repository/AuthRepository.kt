package com.vraj.kaaditiri.domain.repository

import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.vraj.kaaditiri.data.models.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    suspend fun login(email: String, password: String): Flow<Result<AuthResult>>

    suspend fun signup(email: String, password: String, username: String): Flow<Result<Unit>>

    fun getUserData(): Flow<Result<User>>

    suspend fun updateUserData(userId: String, user: User): Flow<Result<Unit>>

    fun logout()

    fun removeAllListeners(userId: String)

    fun addAuthStateListener(listener: FirebaseAuth.AuthStateListener)

    fun removeAuthStateListener(listener: FirebaseAuth.AuthStateListener)

    fun getCurrentUserEmail(): String?

    fun sendPasswordResetEmail(email: String): Flow<Result<Unit>>

    fun deleteAccount(): Flow<Result<Unit>>
}