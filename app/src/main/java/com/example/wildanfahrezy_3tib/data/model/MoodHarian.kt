package com.example.wildanfahrezy_3tib.data.model

import com.google.gson.annotations.SerializedName

// Satu objek = satu baris di tabel mobile.mood_harian (Supabase).
// mood = angka urutan di MoodModel.all (0 = Senang ... 4 = Sedih), sama seperti jurnal.
data class MoodHarian(
    val id: Long,
    val username: String,
    val mood: Int,
    @SerializedName("tingkat_stres")
    val tingkatStres: Int,
    @SerializedName("jam_tidur")
    val jamTidur: Int,
    val catatan: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)
