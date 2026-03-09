package com.example.dammap.ui.login

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.dammap.R

class LoginFragment : Fragment(R.layout.login_fragment) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val onidInput = view.findViewById<EditText>(R.id.onidInput)
        val loginButton = view.findViewById<Button>(R.id.loginButton)
        val errorMessage = view.findViewById<TextView>(R.id.errorMessage)

        loginButton.setOnClickListener {
            val onid = onidInput.text.toString().trim()

            if (onid.isBlank()) {
                errorMessage.text = "Please enter your ONID"
            } else {
                errorMessage.text = ""
                // viewModel.login(onid)
            }
        }
    }
}