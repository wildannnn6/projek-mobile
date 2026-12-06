package com.example.wildanfahrezy_3tib

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.wildanfahrezy_3tib.data.api.RetrofitClient
import com.example.wildanfahrezy_3tib.databinding.ActivityKontakFormBinding
import kotlinx.coroutines.launch

// Satu form untuk DUA mode:
//  - tambah : tidak ada "id" di Intent -> POST
//  - edit   : ada "id" di Intent       -> PATCH
class KontakFormActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityKontakFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val sharedPref = getSharedPreferences("Mindsheet", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "") ?: ""

        val isEdit = intent.hasExtra("id")
        val kontakId = intent.getLongExtra("id", 0)

        binding.toolbar.title = if (isEdit) "Edit Teman Cerita" else "Tambah Teman Cerita"
        binding.toolbar.setNavigationIcon(R.drawable.ic_back)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSaveKontak.text = if (isEdit) "Update" else "Simpan"

        // Mode edit: isi form dengan data lama
        if (isEdit) {
            binding.etNama.setText(intent.getStringExtra("nama"))
            binding.etHubungan.setText(intent.getStringExtra("hubungan"))
            binding.etNomorHp.setText(intent.getStringExtra("nomor_hp"))
            binding.etCatatan.setText(intent.getStringExtra("catatan"))
        }

        binding.btnSaveKontak.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val hubungan = binding.etHubungan.text.toString().trim()
            val nomorHp = binding.etNomorHp.text.toString().trim()
            val catatan = binding.etCatatan.text.toString().trim()

            if (nama.isBlank() || hubungan.isBlank() || nomorHp.isBlank()) {
                Toast.makeText(
                    this, "Isi nama, hubungan, dan nomor HP", Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Data dikirim sebagai Map -> diubah Gson menjadi JSON
            val data = mapOf(
                "username" to username,
                "nama" to nama,
                "hubungan" to hubungan,
                "nomor_hp" to nomorHp,
                "catatan" to catatan
            )
            binding.btnSaveKontak.isEnabled = false

            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val response = if (isEdit) {
                        api.editKontak(RetrofitClient.API_KEY, "eq.$kontakId", data)
                    } else {
                        api.addKontak(RetrofitClient.API_KEY, data)
                    }
                    if (response.isSuccessful) {
                        finish()
                    } else {
                        Toast.makeText(
                            this@KontakFormActivity,
                            "Gagal: ${response.code()}", Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@KontakFormActivity,
                        "Koneksi gagal", Toast.LENGTH_SHORT
                    ).show()
                }
                binding.btnSaveKontak.isEnabled = true
            }
        }
    }
}
