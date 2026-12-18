package com.ctis487.kampuskedileri.network

import com.squareup.moshi.Moshi
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://raw.githubusercontent.com/erengozen8-glitch/KampusKedileri/main/"

    private val moshi = Moshi.Builder()
        .build()

    val api: CareGuideApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CareGuideApi::class.java)
    }
}