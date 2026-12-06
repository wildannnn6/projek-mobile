package com.example.wildanfahrezy_3tib.data.model

import com.google.gson.annotations.SerializedName

// Satu objek = satu baris di tabel mobile.kontak_dukungan (Supabase).
// Berisi orang terdekat yang bisa dihubungi saat pengguna butuh teman cerita.
data class KontakDukungan(
    val id: Long,
    val username: String,
    val nama: String,
    val hubungan: String,
    @SerializedName("nomor_hp")
    val nomorHp: String,
    val catatan: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)
