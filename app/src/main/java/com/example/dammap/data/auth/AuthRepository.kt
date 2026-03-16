package com.example.dammap.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    suspend fun login(email: String, password: String): Result<UserSession> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.failure(Exception("Login failed"))

            Result.success(
                UserSession(
                    uid = user.uid,
                    email = user.email ?: email,
                    isLoggedIn = true
                )
            )
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Invalid email or password"))
        } catch (e: FirebaseAuthException) {
            Result.failure(Exception(e.localizedMessage ?: "Login failed"))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Login failed"))
        }
    }

    suspend fun register(email: String, password: String): Result<UserSession> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.failure(Exception("Registration failed"))

            Result.success(
                UserSession(
                    uid = user.uid,
                    email = user.email ?: email,
                    isLoggedIn = true
                )
            )
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("An account with this email already exists"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Please enter a valid email address"))
        } catch (e: FirebaseAuthException) {
            Result.failure(
                Exception(
                    when (e.errorCode) {
                        "WEAK_PASSWORD" -> "Password must be at least 6 characters"
                        "OPERATION_NOT_ALLOWED" -> "Email/password sign-in is not enabled in Firebase"
                        else -> e.localizedMessage ?: "Registration failed"
                    }
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Registration failed"))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthException) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to send reset email"))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to send reset email"))
        }
    }

    fun logout() {
        auth.signOut()
    }

    fun getCurrentUser() = auth.currentUser
}