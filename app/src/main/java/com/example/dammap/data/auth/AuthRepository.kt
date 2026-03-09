package com.example.dammap.data.auth

class AuthRepository(private val authService: AuthService) {

    suspend fun loginWithOnid(onid: String): UserSession? {
        val response = authService.getIdentityByOnid(onid)

        if (response.isSuccessful) {
            val identity = response.body()?.data?.firstOrNull()
            if (identity != null) {
                val attr = identity.attributes
                val fullName = listOfNotNull(
                    attr.displayFirstName ?: attr.firstName,
                    attr.displayLastName ?: attr.lastName
                ).joinToString(" ")

                return UserSession(
                    onid = attr.onid ?: onid,
                    fullName = fullName,
                    osuId = attr.osuId,
                    isLoggedIn = true
                )
            }
        }
        return null
    }
}