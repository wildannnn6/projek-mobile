package com.example.wildanfahrezy_3tib.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Project URL dan publishable key Supabase.
    // Jangan gunakan secret key / service_role key pada aplikasi Android.
    const val BASE_URL = "https://urjhdsnxrbuvqifehmns.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_R561QuDmxXxklXAoEDlj_g_0NGMAQrT"

    val service: MindSheetApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MindSheetApiService::class.java)
    }
}
