package com.example.dammap.data.auth

data class UserSession(
    val onid: String,
    val fullName: String,
    val osuId: String?,
    val isLoggedIn: Boolean = true
)