package com.example.dammap.network

import com.example.dammap.network.osu.OsuLocationsApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://api.oregonstate.edu/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(OkHttpClient.Builder().build())
            .build()
    }

    val oauthApi: OAuthApi by lazy {
        retrofit.create(OAuthApi::class.java)
    }

    val osuApi: OsuLocationsApi by lazy {
        retrofit.create(OsuLocationsApi::class.java)
    }
}

