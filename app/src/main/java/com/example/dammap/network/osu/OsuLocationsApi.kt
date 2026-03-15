package com.example.dammap.network.osu

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface OsuLocationsApi {

    @GET("v1/locations")
    suspend fun getLocations(
        @Header("Authorization") token: String,
        @Query("campus") campus: String = "corvallis",
        @Query("type") type: String = "building",
        @Query("page[size]") pageSize: Int = 200
    ): Response<LocationsResponse>
}
