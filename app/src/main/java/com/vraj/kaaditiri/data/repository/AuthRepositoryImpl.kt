package com.vraj.kaaditiri.data.repository

import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.vraj.kaaditiri.data.User
import com.vraj.kaaditiri.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    db: DatabaseReference,
) : AuthRepository {

    private val usersRef = db.child("users")

    override suspend fun login(email: String, password: String): Flow<Result<AuthResult>> = flow {
        val authResult = auth.signInWithEmailAndPassword(email, password).await()
        emit(Result.success(authResult))
    }.catch {
        emit(Result.failure(it))
    }

    override suspend fun signup(email: String, password: String, username: String): Flow<Result<Unit>> = flow {
        val authResult = auth.createUserWithEmailAndPassword(email, password).await()
        val userId = authResult.user?.uid
            ?: throw IllegalStateException("User creation failed, UID is null.")
        val user = User(username = username)
        usersRef.child(userId).setValue(user).await()
        emit(Result.success(Unit))
    }.catch {
        emit(Result.failure(it))
    }

    override suspend fun getUserData(userId: String): Flow<Result<User>> = flow {
        val snapshot = usersRef.child(userId).get().await()
        val user = snapshot.getValue(User::class.java)
            ?: throw IllegalStateException("User not found")
        emit(Result.success(user))
    }.catch {
        emit(Result.failure(it))
    }

    override suspend fun updateUserData(userId: String, user: User): Flow<Result<Unit>> = flow {
        usersRef.child(userId).setValue(user).await()
        emit(Result.success(Unit))
    }.catch {
        emit(Result.failure(it))
    }

    override fun logout() {
        auth.signOut()
    }
}