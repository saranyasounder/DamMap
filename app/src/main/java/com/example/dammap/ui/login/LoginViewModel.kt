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

            if (password.length < 6) {
                _loginError.value = "Password must be at least 6 characters"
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
}