package com.example.dammap.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dammap.data.auth.AuthRepository
import com.example.dammap.data.auth.UserSession
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginSuccess = MutableLiveData<UserSession?>()
    val loginSuccess: LiveData<UserSession?> = _loginSuccess

    private val _loginError = MutableLiveData<String?>()
    val loginError: LiveData<String?> = _loginError

    fun login(onid: String) {
        viewModelScope.launch {
            try {
                val session = authRepository.loginWithOnid(onid)
                if (session != null) {
                    _loginSuccess.postValue(session)
                } else {
                    _loginError.postValue("ONID not found")
                }
            } catch (e: Exception) {
                _loginError.postValue("Login failed")
            }
        }
    }
}