package com.ctis487.kampuskedileri.network

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CareGuideItem (
    val id:Int,
    val title:String,
    val category:String,
    val description:String


)