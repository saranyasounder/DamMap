package com.example.dammap.data.auth

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    suspend fun login(email: String, password: String): Result<UserSession> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user

            if (user != null) {
                Result.success(
                    UserSession(
                        uid = user.uid,
                        email = user.email ?: "",
                        isLoggedIn = true
                    )
                )
            } else {
                Result.failure(Exception("Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, password: String): Result<UserSession> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user

            if (user != null) {
                Result.success(
                    UserSession(
                        uid = user.uid,
                        email = user.email ?: "",
                        isLoggedIn = true
                    )
                )
            } else {
                Result.failure(Exception("Account creation failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }

    fun getCurrentUser(): UserSession? {
        val user = auth.currentUser
        return if (user != null) {
            UserSession(
                uid = user.uid,
                email = user.email ?: "",
                isLoggedIn = true
            )
        } else {
            null
        }
    }
}