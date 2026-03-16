package com.example.dammap.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.tasks.await

// Repository responsible for handling all authentication-related operations.
// It communicates directly with Firebase Authentication and returns results
// that the rest of the app (ViewModel / UI) can use.
class AuthRepository {

    // FirebaseAuth instance used to interact with Firebase Authentication services
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Logs an existing user into the app using their email and password.
    // If the login is successful, a UserSession object is returned.
    suspend fun login(email: String, password: String): Result<UserSession> {
        return try {
            // Ask Firebase to sign in with the provided credentials
            val result = auth.signInWithEmailAndPassword(email, password).await()

            // Get the authenticated user from the result
            val user = result.user ?: return Result.failure(Exception("Login failed"))

            // If login succeeds, return a UserSession containing user information
            Result.success(
                UserSession(
                    uid = user.uid,
                    email = user.email ?: email,
                    isLoggedIn = true
                )
            )

            // Thrown when the email or password is incorrect
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Invalid email or password"))

            // Handles general Firebase authentication errors
        } catch (e: FirebaseAuthException) {
            Result.failure(Exception(e.localizedMessage ?: "Login failed"))

            // Catches any unexpected errors
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Login failed"))
        }
    }

    // Registers a new user account using email and password.
    // If registration succeeds, Firebase automatically signs the user in.
    suspend fun register(email: String, password: String): Result<UserSession> {
        return try {
            // Create a new Firebase user account
            val result = auth.createUserWithEmailAndPassword(email, password).await()

            // Retrieve the created user
            val user = result.user ?: return Result.failure(Exception("Registration failed"))

            // Return a new UserSession representing the logged-in user
            Result.success(
                UserSession(
                    uid = user.uid,
                    email = user.email ?: email,
                    isLoggedIn = true
                )
            )

            // Happens if someone tries to register an email that already exists
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("An account with this email already exists"))

            // Happens if the email format is invalid
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Please enter a valid email address"))

            // Handles other Firebase-specific errors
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

            // Catch-all for unexpected issues
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Registration failed"))
        }
    }

    // Sends a password reset email to the user.
    // Firebase will send a reset link if the email exists in the system.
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

    // Logs the user out by clearing the Firebase authentication session
    fun logout() {
        auth.signOut()
    }

    // Returns the currently authenticated Firebase user (if one exists)
    fun getCurrentUser() = auth.currentUser
}