package com.example.dammap.data.auth

data class UserSession(
    val uid: String,
    val email: String,
    val isLoggedIn: Boolean = true
)