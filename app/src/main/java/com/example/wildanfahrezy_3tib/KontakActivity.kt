package com.example.wildanfahrezy_3tib

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wildanfahrezy_3tib.data.api.RetrofitClient
import com.example.wildanfahrezy_3tib.data.model.KontakDukungan
import com.example.wildanfahrezy_3tib.databinding.ActivityKontakBinding
import kotlinx.coroutines.launch

// Halaman "Teman Cerita" (dibuka dari menu Profil):
// daftar orang terdekat yang bisa dihubungi, disimpan online di Supabase.
class KontakActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKontakBinding
    private lateinit var adapter: KontakAdapter
    private var username = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKontakBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.title = "Teman Cerita"
        binding.toolbar.setNavigationIcon(R.drawable.ic_back)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val sharedPref = getSharedPreferences("Mindsheet", Context.MODE_PRIVATE)
        username = sharedPref.getString("username", "") ?: ""

        adapter = KontakAdapter(
            onCall = { kontak -> callKontak(kontak) },
            onEdit = { kontak -> openForm(kontak) },
            onDelete = { kontak -> confirmDelete(kontak) }
        )
        binding.rvKontak.layoutManager = LinearLayoutManager(this)
        binding.rvKontak.adapter = adapter
        binding.fabAddKontak.setOnClickListener { openForm() }
    }

    // Setiap kembali dari form, daftar dimuat ulang (GET lagi)
    override fun onResume() {
        super.onResume()
        loadKontak()
    }

    // Membuka aplikasi telepon dengan nomor terisi (sama seperti halaman Bantuan)
    private fun callKontak(kontak: KontakDukungan) {
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${kontak.nomorHp}")))
    }

    private fun openForm(kontak: KontakDukungan? = null) {
        val intent = Intent(this, KontakFormActivity::class.java)
        if (kontak != null) {
            intent.putExtra("id", kontak.id)
            intent.putExtra("nama", kontak.nama)
            intent.putExtra("hubungan", kontak.hubungan)
            intent.putExtra("nomor_hp", kontak.nomorHp)
            intent.putExtra("catatan", kontak.catatan)
        }
        startActivity(intent)
    }

    // READ: GET /rest/v1/kontak_dukungan?username=eq.<username>
    private fun loadKontak() {
        lifecycleScope.launch {
            try {
                val list = RetrofitClient.service.getKontak(
                    RetrofitClient.API_KEY, "eq.$username"
                )
                adapter.updateKontak(list)
                binding.tvEmpty.isVisible = list.isEmpty()
            } catch (e: Exception) {
                Toast.makeText(
                    this@KontakActivity,
                    "Gagal memuat kontak",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // DELETE: tanya dulu, lalu DELETE /rest/v1/kontak_dukungan?id=eq.N
    private fun confirmDelete(kontak: KontakDukungan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus kontak")
            .setMessage("Hapus ${kontak.nama} dari Teman Cerita?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteKontak(
                            RetrofitClient.API_KEY, "eq.${kontak.id}"
                        )
                        if (response.isSuccessful) loadKontak()
                        else Toast.makeText(
                            this@KontakActivity,
                            "Gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@KontakActivity,
                            "Koneksi gagal", Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }.show()
    }
}
