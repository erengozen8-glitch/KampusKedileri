package com.ctis487.kampuskedileri.network

import retrofit2.http.GET

interface CareGuideApi {

    @GET("care_guide.json")
    suspend fun getCareGuide(): List<CareGuideItem>
}