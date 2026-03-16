package com.example.dammap.ui.welcome

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.dammap.MainActivity
import com.example.dammap.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class WelcomeFragment : Fragment(R.layout.fragment_welcome) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val welcomeTitle = view.findViewById<TextView>(R.id.welcomeTitle)
        val welcomeSubtitle = view.findViewById<TextView>(R.id.welcomeSubtitle)
        val welcomeDescription = view.findViewById<TextView>(R.id.welcomeDescription)
        val nameInputLayout = view.findViewById<TextInputLayout>(R.id.nameInputLayout)
        val nameInputEditText = view.findViewById<TextInputEditText>(R.id.nameInputEditText)
        val continueButton = view.findViewById<MaterialButton>(R.id.continueButton)

        val authPrefs = requireContext().getSharedPreferences("dammap_auth", Context.MODE_PRIVATE)
        val profilePrefs = requireContext().getSharedPreferences("dammap_profile", Context.MODE_PRIVATE)

        val userId = authPrefs.getString("current_user_id", null)
        val savedName = if (userId != null) {
            profilePrefs.getString("name_$userId", null)
        } else {
            null
        }

        if (savedName.isNullOrBlank()) {
            welcomeTitle.text = "Welcome to DamMap"
            welcomeSubtitle.text = "Complete your profile"
            welcomeDescription.text =
                "Add your name to personalize your DamMap experience for future logins."

            nameInputLayout.visibility = View.VISIBLE
            continueButton.text = "Save and Continue"
        } else {
            welcomeTitle.text = "Welcome to DamMap"
            welcomeSubtitle.text = "Welcome back, $savedName"
            welcomeDescription.text =
                "Explore campus locations, access your saved favorites, and continue with ease."

            nameInputLayout.visibility = View.GONE
            continueButton.text = "Continue"
        }

        continueButton.setOnClickListener {
            if (savedName.isNullOrBlank()) {
                val enteredName = nameInputEditText.text?.toString()?.trim().orEmpty()

                if (enteredName.isBlank()) {
                    nameInputLayout.error = "Please enter your name"
                    return@setOnClickListener
                }

                if (userId != null) {
                    profilePrefs.edit().putString("name_$userId", enteredName).apply()
                }

                nameInputLayout.error = null
            }

            (activity as? MainActivity)?.showMapScreen()
        }
    }
}