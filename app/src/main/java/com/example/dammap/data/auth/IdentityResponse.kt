package com.example.dammap.data.auth

data class IdentityResponse(
    val data: List<IdentityData>
)

data class IdentityData(
    val id: String,
    val type: String,
    val attributes: IdentityAttributes
)

data class IdentityAttributes(
    val firstName: String?,
    val middleName: String?,
    val lastName: String?,
    val displayFirstName: String?,
    val displayMiddleName: String?,
    val displayLastName: String?,
    val osuId: String?,
    val onid: String?,
    val osuUid: String?,
    val proxId: String?
)