package com.example.dammap.ui.login

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.dammap.MainActivity
import com.example.dammap.R
import com.example.dammap.data.auth.AuthRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class LoginFragment : Fragment(R.layout.login_fragment) {

    private val authRepository = AuthRepository()

    private val viewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(authRepository)
    }

    private var isRegisterMode = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val emailInput = view.findViewById<EditText>(R.id.emailInput)
        val passwordInput = view.findViewById<EditText>(R.id.passwordInput)
        val confirmPasswordLabel = view.findViewById<TextView>(R.id.confirmPasswordLabel)
        val confirmPasswordInput = view.findViewById<EditText>(R.id.confirmPasswordInput)
        val loginButton = view.findViewById<Button>(R.id.loginButton)
        val registerButton = view.findViewById<Button>(R.id.registerButton)
        val errorMessage = view.findViewById<TextView>(R.id.errorMessage)
        val forgotPasswordText = view.findViewById<TextView>(R.id.forgotPasswordText)

        fun showError(message: String) {
            errorMessage.setTextColor(
                ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark)
            )
            errorMessage.text = message
        }

        fun clearError() {
            errorMessage.text = ""
        }

        fun setRegisterMode(enabled: Boolean) {
            isRegisterMode = enabled
            confirmPasswordLabel.visibility = if (enabled) View.VISIBLE else View.GONE
            confirmPasswordInput.visibility = if (enabled) View.VISIBLE else View.GONE
            registerButton.text = if (enabled) "Create Account" else "Register"
            loginButton.text = if (enabled) "Back to Login" else "Login"
            if (!enabled) {
                confirmPasswordInput.text?.clear()
            }
        }

        setRegisterMode(false)

        viewModel.loginSuccess.observe(viewLifecycleOwner) { session ->
            if (session != null && session.isLoggedIn) {
                saveLoggedInUser(session.uid, session.email)
                (requireActivity() as MainActivity).showWelcomeScreen()
            }
        }

        viewModel.loginError.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank()) {
                showError(error)
            }
        }

        loginButton.setOnClickListener {
            if (isRegisterMode) {
                setRegisterMode(false)
                clearError()
                return@setOnClickListener
            }

            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isBlank() || password.isBlank()) {
                showError("Please enter email and password")
                return@setOnClickListener
            }

            clearError()
            viewModel.login(email, password)
        }

        registerButton.setOnClickListener {
            if (!isRegisterMode) {
                setRegisterMode(true)
                clearError()
                return@setOnClickListener
            }

            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()

            if (email.isBlank() || password.isBlank()) {
                showError("Please fill in email and password first")
                return@setOnClickListener
            }

            if (confirmPassword.isBlank()) {
                showError("Please confirm your password")
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                showError("Passwords do not match")
                return@setOnClickListener
            }

            clearError()
            viewModel.register(email, password)
        }

        forgotPasswordText.setOnClickListener {
            val email = emailInput.text.toString().trim()

            if (email.isBlank()) {
                showError("Enter your email first to reset password")
                return@setOnClickListener
            }

            clearError()

            lifecycleScope.launch {
                val result = authRepository.sendPasswordReset(email)

                result.onSuccess {
                    Log.d("LOGIN_RESET", "Password reset email requested for: $email")
                    Snackbar.make(
                        view,
                        "If that email is registered, a password reset link has been sent.",
                        Snackbar.LENGTH_LONG
                    ).show()
                }

                result.onFailure { e ->
                    Log.e("LOGIN_RESET", "Reset email failed", e)
                    showError(e.message ?: "Failed to send reset email")
                }
            }
        }
    }

    private fun saveLoggedInUser(uid: String, email: String) {
        val prefs = requireContext().getSharedPreferences("dammap_auth", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("current_user_id", uid)
            .putString("current_user_email", email)
            .putBoolean("logged_in", true)
            .apply()
    }
}