package com.ctis487.kampuskedileri.network

import retrofit2.http.GET



interface CareGuideApi {
    
//Kuryeye (Retrofit) Git şu adresten care_guide.json dosyasını getir dediğimiz istek
  @GET("care_guide.json")
    
    suspend fun getCareGuide(): List<CareGuideItem>
    //internetten veri çekmek zaman çok zaman almasın, suspend sayesinde bu işlem arka planda (asenkron) yapılıyor
    // böylece ana ekran (UI thread) kilitlenmiyor ve uygulama donmuyor
}
