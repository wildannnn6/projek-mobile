package com.example.wildanfahrezy_3tib

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.wildanfahrezy_3tib.data.api.RetrofitClient
import com.example.wildanfahrezy_3tib.databinding.ActivityMoodFormBinding
import com.example.wildanfahrezy_3tib.databinding.ItemMoodChoiceBinding
import kotlinx.coroutines.launch

// Satu form untuk DUA mode:
//  - cek-in baru : tidak ada "id" di Intent -> POST
//  - edit        : ada "id" di Intent       -> PATCH
class MoodFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMoodFormBinding

    // pilihan mood (sama seperti halaman tulis jurnal)
    private var selectedMood = MoodModel.DEFAULT_INDEX
    private val moodItems = mutableListOf<ItemMoodChoiceBinding>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMoodFormBinding.inflate(layoutInflater)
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
        val moodId = intent.getLongExtra("id", 0)

        binding.toolbar.title = if (isEdit) "Edit Cek-in Mood" else "Cek-in Mood"
        binding.toolbar.setNavigationIcon(R.drawable.ic_back)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSaveMood.text = if (isEdit) "Update" else "Simpan"

        // Mode edit: isi form dengan data lama
        if (isEdit) {
            selectedMood = intent.getIntExtra("mood", MoodModel.DEFAULT_INDEX)
            binding.etStres.setText(intent.getIntExtra("stres", 0).toString())
            binding.etTidur.setText(intent.getIntExtra("tidur", 0).toString())
            binding.etCatatan.setText(intent.getStringExtra("catatan"))
        }

        buildMoodPicker()

        binding.btnSaveMood.setOnClickListener {
            val stres = binding.etStres.text.toString().trim()
            val tidur = binding.etTidur.text.toString().trim()
            val catatan = binding.etCatatan.text.toString().trim()

            if (stres.isBlank() || tidur.isBlank()) {
                Toast.makeText(
                    this, "Isi tingkat stres dan jam tidur", Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            if (stres.toInt() < 1 || stres.toInt() > 10) {
                Toast.makeText(
                    this, "Tingkat stres harus 1 sampai 10", Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Data dikirim sebagai Map -> diubah Gson menjadi JSON
            val data = mapOf(
                "username" to username,
                "mood" to selectedMood.toString(),
                "tingkat_stres" to stres,
                "jam_tidur" to tidur,
                "catatan" to catatan
            )
            binding.btnSaveMood.isEnabled = false

            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val response = if (isEdit) {
                        api.editMood(RetrofitClient.API_KEY, "eq.$moodId", data)
                    } else {
                        api.addMood(RetrofitClient.API_KEY, data)
                    }
                    if (response.isSuccessful) {
                        // stres tinggi (8-10): arahkan ke Panduan Self-Care yang sudah ada
                        if (stres.toInt() >= 8) {
                            Toast.makeText(
                                this@MoodFormActivity,
                                "Stresmu sedang tinggi, coba latihan Self-Care ya",
                                Toast.LENGTH_LONG
                            ).show()
                            startActivity(Intent(this@MoodFormActivity, SelfCareGuideActivity::class.java))
                        }
                        finish()
                    } else {
                        Toast.makeText(
                            this@MoodFormActivity,
                            "Gagal: ${response.code()}", Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@MoodFormActivity,
                        "Koneksi gagal", Toast.LENGTH_SHORT
                    ).show()
                }
                binding.btnSaveMood.isEnabled = true
            }
        }
    }

    // Lima pilihan mood dari MoodModel.all (cara yang sama dengan WriteJournalActivity)
    private fun buildMoodPicker() {
        for (index in MoodModel.all.indices) {
            val mood = MoodModel.all[index]
            val item = ItemMoodChoiceBinding.inflate(layoutInflater, binding.llMoodPicker, false)
            item.ivMood.setImageResource(mood.iconRes)
            item.tvMood.text = mood.name
            item.root.setOnClickListener { selectMood(index) }
            binding.llMoodPicker.addView(item.root)
            moodItems.add(item)
        }
        selectMood(selectedMood)
    }

    // Mood terpilih diberi bingkai, yang lain dibuat agak pudar
    private fun selectMood(index: Int) {
        selectedMood = index
        for (i in moodItems.indices) {
            if (i == index) {
                moodItems[i].root.setBackgroundResource(R.drawable.bg_mood_selected)
                moodItems[i].root.alpha = 1f
            } else {
                moodItems[i].root.setBackgroundResource(0)
                moodItems[i].root.alpha = 0.55f
            }
        }
    }
}
