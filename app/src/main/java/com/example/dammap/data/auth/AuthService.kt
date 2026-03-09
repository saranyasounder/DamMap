package com.example.dammap.data.auth

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AuthService {
    @GET("identities")
    suspend fun getIdentityByOnid(
        @Query("filter[onid]") onid: String
    ): Response<IdentityResponse>
}