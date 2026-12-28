package com.ctis487.kampuskedileri.network

import com.squareup.moshi.JsonClass

//Moshi'ye çeviri rehberini
// uygulama derlenirken önceden hazırlatıyoruz ki (code generation)
// uygulama telefonda çalışırken daha hızlı ve hatasız çeviri yapsın
@JsonClass(generateAdapter = true)

//GUIDE ICIN gelen verinin kalıbı 
data class CareGuideItem (
    val id:Int,
    val title:String,
    val category:String,
    val description:String


)
