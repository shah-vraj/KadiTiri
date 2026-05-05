package com.vraj.kaaditiri.data.repository

import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.AuthStateListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.vraj.kaaditiri.data.models.User
import com.vraj.kaaditiri.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

    private val userValueEventListener: MutableList<ValueEventListener> = mutableListOf()

    override suspend fun login(email: String, password: String): Flow<Result<AuthResult>> = flow {
        val authResult = auth.signInWithEmailAndPassword(email, password).await()
        emit(Result.success(authResult))
    }.catch {
        emit(Result.failure(it))
    }

    override suspend fun signup(
        email: String,
        password: String,
        username: String
    ): Flow<Result<Unit>> = flow {
        val authResult = auth.createUserWithEmailAndPassword(email, password).await()
        val userId = authResult.user?.uid
            ?: throw IllegalStateException("User creation failed, UID is null.")
        val user = User(userId = userId, username = username)
        usersRef.child(userId).setValue(user).await()
        emit(Result.success(Unit))
    }.catch {
        emit(Result.failure(it))
    }

    override fun getUserData(): Flow<Result<User>> = callbackFlow {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            trySend(Result.failure(Exception("User not logged in")))
            close()
            return@callbackFlow
        }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.getValue(User::class.java)?.let { user ->
                    trySend(Result.success(user))
                } ?: trySend(Result.failure(Exception("User not found")))
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(Result.failure(error.toException()))
                close(error.toException())
            }
        }
        userValueEventListener.add(listener)
        usersRef.child(userId).addValueEventListener(listener)
        awaitClose { usersRef.child(userId).removeEventListener(listener) }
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

    override fun removeAllListeners(userId: String) {
        userValueEventListener.forEach { listener ->
            usersRef.child(userId).removeEventListener(listener)
        }
        userValueEventListener.clear()
    }

    override fun addAuthStateListener(listener: AuthStateListener) {
        auth.addAuthStateListener(listener)
    }

    override fun removeAuthStateListener(listener: AuthStateListener) {
        auth.removeAuthStateListener(listener)
    }

    override fun getCurrentUserEmail(): String? = auth.currentUser?.email

    override fun sendPasswordResetEmail(email: String): Flow<Result<Unit>> = flow {
        auth.sendPasswordResetEmail(email)
        emit(Result.success(Unit))
    }.catch {
        emit(Result.failure(it))
    }

    override fun deleteAccount(): Flow<Result<Unit>> = flow {
        val user = auth.currentUser
        if (user == null) {
            emit(Result.failure(Exception("User not logged in")))
            return@flow
        }
        removeAllListeners(user.uid)
        auth.signOut()
        usersRef.child(user.uid).removeValue()
        user.delete().await()
        emit(Result.success(Unit))
    }.catch {
        emit(Result.failure(it))
    }
}
