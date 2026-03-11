package com.example.dammap.ui.login

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.dammap.R
import com.example.dammap.data.auth.AuthRepository

class LoginFragment : Fragment(R.layout.login_fragment) {

    private val viewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(AuthRepository())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val emailInput = view.findViewById<EditText>(R.id.emailInput)
        val passwordInput = view.findViewById<EditText>(R.id.passwordInput)
        val confirmPasswordLabel = view.findViewById<TextView>(R.id.confirmPasswordLabel)
        val confirmPasswordInput = view.findViewById<EditText>(R.id.confirmPasswordInput)
        val loginButton = view.findViewById<Button>(R.id.loginButton)
        val registerButton = view.findViewById<Button>(R.id.registerButton)
        val errorMessage = view.findViewById<TextView>(R.id.errorMessage)

        viewModel.loginSuccess.observe(viewLifecycleOwner) { session ->
            if (session != null && session.isLoggedIn) {
                errorMessage.setTextColor(
                    ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark)
                )
                errorMessage.text = "Welcome, ${session.email}"
            }
        }

        viewModel.loginError.observe(viewLifecycleOwner) { error ->
            errorMessage.setTextColor(
                ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark)
            )
            errorMessage.text = error ?: ""
        }

        loginButton.setOnClickListener {
            confirmPasswordLabel.visibility = View.GONE
            confirmPasswordInput.visibility = View.GONE

            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()

            if (email.isBlank() || password.isBlank()) {
                errorMessage.text = "Please enter email and password"
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }

        registerButton.setOnClickListener {
            confirmPasswordLabel.visibility = View.VISIBLE
            confirmPasswordInput.visibility = View.VISIBLE

            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()

            if (email.isBlank() || password.isBlank()) {
                errorMessage.text = "Please fill in email and password first"
                return@setOnClickListener
            }

            if (confirmPassword.isBlank()) {
                errorMessage.text = "Please confirm your password"
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                errorMessage.text = "Passwords do not match"
                return@setOnClickListener
            }

            viewModel.register(email, password)
        }
    }
}