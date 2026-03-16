package com.example.dammap.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dammap.data.auth.AuthRepository
import com.example.dammap.data.auth.UserSession
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginSuccess = MutableLiveData<UserSession?>()
    val loginSuccess: LiveData<UserSession?> = _loginSuccess

    private val _loginError = MutableLiveData<String?>()
    val loginError: LiveData<String?> = _loginError

    fun login(email: String, password: String) {
        _loginError.value = null
        _loginSuccess.value = null

        viewModelScope.launch {
            val cleanEmail = email.trim().lowercase()

            if (!cleanEmail.endsWith("@oregonstate.edu")) {
                _loginError.value = "Please use your OSU email address"
                return@launch
            }

            val result = authRepository.login(cleanEmail, password)

            result.onSuccess { session ->
                _loginSuccess.value = session
            }.onFailure { e ->
                _loginError.value = e.localizedMessage ?: "Invalid email or password"
            }
        }
    }

    fun register(email: String, password: String) {
        _loginError.value = null
        _loginSuccess.value = null

        viewModelScope.launch {
            val cleanEmail = email.trim().lowercase()

            if (!cleanEmail.endsWith("@oregonstate.edu")) {
                _loginError.value = "Please use your OSU email address"
                return@launch
            }

            val passwordError = validatePassword(password)
            if (passwordError != null) {
                _loginError.value = passwordError
                return@launch
            }

            val result = authRepository.register(cleanEmail, password)

            result.onSuccess { session ->
                _loginSuccess.value = session
            }.onFailure { e ->
                _loginError.value = e.localizedMessage ?: "Could not create account"
            }
        }
    }

    private fun validatePassword(password: String): String? {
        if (password.length < 8) {
            return "Password must be at least 8 characters long"
        }

        if (password.contains(" ")) {
            return "Password cannot contain spaces"
        }

        if (!password.any { it.isUpperCase() }) {
            return "Password must contain at least one uppercase letter"
        }

        if (!password.any { it.isLowerCase() }) {
            return "Password must contain at least one lowercase letter"
        }

        if (!password.any { it.isDigit() }) {
            return "Password must contain at least one number"
        }

        if (!password.any { !it.isLetterOrDigit() }) {
            return "Password must contain at least one special character"
        }

        return null
    }
}