package com.example.dammap.ui.login

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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

// Fragment responsible for handling user authentication UI (login, register, password reset)
class LoginFragment : Fragment(R.layout.login_fragment) {

    // Repository used to communicate with Firebase authentication
    private val authRepository = AuthRepository()

    // ViewModel that manages login/register logic and survives configuration changes
    private val viewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(authRepository)
    }

    // Keeps track of whether the screen is currently in "register mode"
    private var isRegisterMode = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // References to UI components from the layout
        val emailInput = view.findViewById<EditText>(R.id.emailInput)
        val passwordInput = view.findViewById<EditText>(R.id.passwordInput)
        val confirmPasswordLabel = view.findViewById<TextView>(R.id.confirmPasswordLabel)
        val confirmPasswordInput = view.findViewById<EditText>(R.id.confirmPasswordInput)
        val loginButton = view.findViewById<Button>(R.id.loginButton)
        val registerButton = view.findViewById<Button>(R.id.registerButton)
        val errorMessage = view.findViewById<TextView>(R.id.errorMessage)
        val forgotPasswordText = view.findViewById<TextView>(R.id.forgotPasswordText)
        val passwordRules = view.findViewById<TextView>(R.id.passwordRules)

        // Helper function to display error messages in red
        fun showError(message: String) {
            errorMessage.setTextColor(
                ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark)
            )
            errorMessage.text = message
        }

        // Clears the error message
        fun clearError() {
            errorMessage.text = ""
        }

        // Returns a user-friendly password validation message
        fun getPasswordValidationMessage(password: String): String? {
            val errors = mutableListOf<String>()

            if (password.length < 8) errors.add("at least 8 characters")
            if (password.contains(" ")) errors.add("no spaces")
            if (!password.any { it.isUpperCase() }) errors.add("one uppercase letter")
            if (!password.any { it.isLowerCase() }) errors.add("one lowercase letter")
            if (!password.any { it.isDigit() }) errors.add("one number")
            if (!password.any { !it.isLetterOrDigit() }) errors.add("one special character")

            return if (errors.isEmpty()) null else "Password must have: ${errors.joinToString(", ")}"
        }

        // Updates the password rules helper text shown to the user
        fun updatePasswordRules(password: String) {
            val hasLength = password.length >= 8
            val noSpaces = !password.contains(" ")
            val hasUpper = password.any { it.isUpperCase() }
            val hasLower = password.any { it.isLowerCase() }
            val hasDigit = password.any { it.isDigit() }
            val hasSpecial = password.any { !it.isLetterOrDigit() }

            passwordRules.text = buildString {
                append("Password must contain:\n")
                append(if (hasLength) "✓ " else "• ")
                append("8+ characters\n")
                append(if (noSpaces) "✓ " else "• ")
                append("No spaces\n")
                append(if (hasUpper) "✓ " else "• ")
                append("1 uppercase letter\n")
                append(if (hasLower) "✓ " else "• ")
                append("1 lowercase letter\n")
                append(if (hasDigit) "✓ " else "• ")
                append("1 number\n")
                append(if (hasSpecial) "✓ " else "• ")
                append("1 special character")
            }

            val isValid = hasLength && noSpaces && hasUpper && hasLower && hasDigit && hasSpecial

            passwordRules.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (isValid) android.R.color.holo_green_dark else android.R.color.darker_gray
                )
            )
        }

        // Updates register button state while the user types
        fun updateRegisterButtonState() {
            if (!isRegisterMode) {
                registerButton.isEnabled = true
                return
            }

            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()

            val passwordValid = getPasswordValidationMessage(password) == null
            val confirmMatches = confirmPassword.isNotBlank() && password == confirmPassword

            registerButton.isEnabled = passwordValid && confirmMatches
        }

        // Switches the screen between login mode and registration mode
        fun setRegisterMode(enabled: Boolean) {
            isRegisterMode = enabled

            // Show confirm password field only when registering
            confirmPasswordLabel.visibility = if (enabled) View.VISIBLE else View.GONE
            confirmPasswordInput.visibility = if (enabled) View.VISIBLE else View.GONE

            // Show password rules only when registering
            passwordRules.visibility = if (enabled) View.VISIBLE else View.GONE

            // Update button labels depending on mode
            registerButton.text = if (enabled) "Create Account" else "Register"
            loginButton.text = if (enabled) "Back to Login" else "Login"

            // Clear confirm password when exiting register mode
            if (!enabled) {
                confirmPasswordInput.text?.clear()
            }

            // Refresh helper text and button state when mode changes
            updatePasswordRules(passwordInput.text.toString())
            updateRegisterButtonState()
        }

        // Watches the password field and updates helper text live
        passwordInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updatePasswordRules(s?.toString().orEmpty())
                updateRegisterButtonState()

                if (isRegisterMode && confirmPasswordInput.text.isNotBlank()) {
                    if (confirmPasswordInput.text.toString() != s?.toString().orEmpty()) {
                        showError("Passwords do not match")
                    } else {
                        clearError()
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        // Watches the confirm password field and checks match live
        confirmPasswordInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateRegisterButtonState()

                if (isRegisterMode && s?.isNotBlank() == true) {
                    if (s.toString() != passwordInput.text.toString()) {
                        showError("Passwords do not match")
                    } else {
                        clearError()
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        // Start the screen in login mode
        setRegisterMode(false)

        // Observe successful login or registration
        viewModel.loginSuccess.observe(viewLifecycleOwner) { session ->
            if (session != null && session.isLoggedIn) {

                // Save the logged-in user locally
                saveLoggedInUser(session.uid, session.email)

                // Navigate to the welcome screen
                (requireActivity() as MainActivity).showWelcomeScreen()
            }
        }

        // Observe login/register errors and display them
        viewModel.loginError.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank()) {
                showError(error)
            } else {
                clearError()
            }
        }

        // Login button behavior
        loginButton.setOnClickListener {

            // If currently in register mode, switch back to login mode
            if (isRegisterMode) {
                setRegisterMode(false)
                clearError()
                return@setOnClickListener
            }

            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            // Basic input validation
            if (email.isBlank() || password.isBlank()) {
                showError("Please enter email and password")
                return@setOnClickListener
            }

            clearError()

            // Call ViewModel to perform login
            viewModel.login(email, password)
        }

        // Register button behavior
        registerButton.setOnClickListener {

            // First click switches to register mode
            if (!isRegisterMode) {
                setRegisterMode(true)
                clearError()
                return@setOnClickListener
            }

            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()

            // Validate input fields
            if (email.isBlank() || password.isBlank()) {
                showError("Please fill in email and password first")
                return@setOnClickListener
            }

            if (confirmPassword.isBlank()) {
                showError("Please confirm your password")
                return@setOnClickListener
            }

            val passwordValidationError = getPasswordValidationMessage(password)
            if (passwordValidationError != null) {
                showError(passwordValidationError)
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                showError("Passwords do not match")
                return@setOnClickListener
            }

            clearError()

            // Call ViewModel to create a new account
            viewModel.register(email, password)
        }

        // Forgot password functionality
        forgotPasswordText.setOnClickListener {

            val email = emailInput.text.toString().trim()

            if (email.isBlank()) {
                showError("Enter your email first to reset password")
                return@setOnClickListener
            }

            clearError()

            // Send password reset email using Firebase
            lifecycleScope.launch {

                val result = authRepository.sendPasswordReset(email)

                result.onSuccess {
                    Log.d("LOGIN_RESET", "Password reset email requested for: $email")

                    // Show confirmation snackbar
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

    // Saves the logged-in user's session locally using SharedPreferences
    private fun saveLoggedInUser(uid: String, email: String) {
        val prefs = requireContext().getSharedPreferences("dammap_auth", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("current_user_id", uid)
            .putString("current_user_email", email)
            .putBoolean("logged_in", true)
            .apply()
    }
}