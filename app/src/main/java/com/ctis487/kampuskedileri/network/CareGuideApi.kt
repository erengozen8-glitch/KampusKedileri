package com.ctis487.kampuskedileri.network

import retrofit2.http.GET

interface CareGuideApi {
//Kuryeye (Retrofit) Git şu adresten care_guide.json dosyasını getir dediğimiz istek listesi.
    @GET("care_guide.json")
    suspend fun getCareGuide(): List<CareGuideItem>
    //"İnternetten veri çekmek zaman alan bir işlem. suspend sayesinde bu işlem arka planda (asenkron) yapılıyor
// böylece ana ekran (UI thread) kilitlenmiyor ve uygulama donmuyor."
}
