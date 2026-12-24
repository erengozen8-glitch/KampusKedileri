package com.ctis487.kampuskedileri.network

import com.squareup.moshi.Moshi
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

// ÖZET: Retrofit = Kurye (veriyi internetten getirir), Moshi = Çevirmen (gelen JSON metnini CareGuideItem objesine çevirir).
// Bu ikisi birlikte olunca Nehir'in ekranı (CareGuideFragment / CareGuideAdapter) veriyi direkt kartlarda gösterebiliyor.


//object (Singleton):
// Her istekte yeni bir Retrofit nesnesi oluşturmak bellek
// ve performans israfı olacağı için
// uygulama boyunca tek bir merkez (instance) üzerinden
// tüm istekler atılıyor.


object RetrofitClient {

    //Şifre/token yok: GitHub reposu herkese açık (public)
// olduğu için BASE_URL doğrudan o raw JSON bağlantısına gidiyor
// ve ekstra bir kimlik doğrulama gerekmiyor.
    private const val BASE_URL = "https://raw.githubusercontent.com/erengozen8-glitch/KampusKedileri/main/"

    // Çevirmen (Moshi) nesnesi
    private val moshi = Moshi.Builder()
        .build()

    // by lazy: İlk kez çağrıldığında (i GUIDE'a basılınca) oluşturulur, öncesinde yer kaplamaz.
    val api: CareGuideApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Kurye (Retrofit) ile çevirmeni (Moshi) birbirine bağlıyor
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CareGuideApi::class.java)
    }
}
