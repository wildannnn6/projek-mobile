package com.example.wildanfahrezy_3tib.data.api

import com.example.wildanfahrezy_3tib.data.model.KontakDukungan
import com.example.wildanfahrezy_3tib.data.model.MoodHarian
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// Semua request REST API MindSheet ke Supabase (schema mobile).
// Setiap tabel punya 4 operasi: GET, POST, PATCH, DELETE.
interface MindSheetApiService {

    // ===================== TABEL 1: mood_harian =====================

    // READ -> GET mood_harian?username=eq.wildan&select=*&order=created_at.desc
    // hanya mengambil data milik akun yang sedang login
    @Headers("Accept-Profile: mobile")
    @GET("mood_harian")
    suspend fun getMood(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<MoodHarian>

    // CREATE -> POST mood_harian
    @Headers("Content-Profile: mobile")
    @POST("mood_harian")
    suspend fun addMood(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // UPDATE -> PATCH mood_harian?id=eq.N
    @Headers("Content-Profile: mobile")
    @PATCH("mood_harian")
    suspend fun editMood(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // DELETE -> DELETE mood_harian?id=eq.N
    @Headers("Content-Profile: mobile")
    @DELETE("mood_harian")
    suspend fun deleteMood(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    // ===================== TABEL 2: kontak_dukungan =====================

    // READ -> GET kontak_dukungan?username=eq.wildan&select=*&order=nama.asc
    @Headers("Accept-Profile: mobile")
    @GET("kontak_dukungan")
    suspend fun getKontak(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "nama.asc"
    ): List<KontakDukungan>

    // CREATE -> POST kontak_dukungan
    @Headers("Content-Profile: mobile")
    @POST("kontak_dukungan")
    suspend fun addKontak(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // UPDATE -> PATCH kontak_dukungan?id=eq.N
    @Headers("Content-Profile: mobile")
    @PATCH("kontak_dukungan")
    suspend fun editKontak(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // DELETE -> DELETE kontak_dukungan?id=eq.N
    @Headers("Content-Profile: mobile")
    @DELETE("kontak_dukungan")
    suspend fun deleteKontak(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}
