package com.example.dammap.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dammap.data.auth.AuthRepository

// Factory class used to create instances of LoginViewModel.
// This is necessary because LoginViewModel requires a parameter (AuthRepository)
// in its constructor, and the default ViewModelProvider cannot supply it.
class LoginViewModelFactory(
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {

    // This method is called when a ViewModel is requested.
    // It checks which ViewModel class is being asked for and creates it.
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // Ensure the requested ViewModel is LoginViewModel
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {

            // Create the LoginViewModel and pass the AuthRepository dependency
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(authRepository) as T
        }

        // If some other ViewModel is requested, throw an error
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}