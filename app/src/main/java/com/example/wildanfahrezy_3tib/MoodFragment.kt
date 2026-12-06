package com.example.wildanfahrezy_3tib

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wildanfahrezy_3tib.data.api.RetrofitClient
import com.example.wildanfahrezy_3tib.data.model.MoodHarian
import com.example.wildanfahrezy_3tib.databinding.FragmentMoodBinding
import kotlinx.coroutines.launch

// Tab "Mood": riwayat cek-in mood harian yang disimpan online di Supabase.
class MoodFragment : Fragment() {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MoodAdapter

    // username akun yang login, dipakai untuk filter data milik sendiri
    private var username = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.title = "Riwayat Mood"

        val sharedPref = requireContext().getSharedPreferences("Mindsheet", Context.MODE_PRIVATE)
        username = sharedPref.getString("username", "") ?: ""

        adapter = MoodAdapter(
            onEdit = { item -> openForm(item) },
            onDelete = { item -> confirmDelete(item) }
        )
        binding.rvMood.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMood.adapter = adapter
        binding.fabAddMood.setOnClickListener { openForm() }
    }

    // Setiap kembali dari form, riwayat dimuat ulang (GET lagi)
    override fun onResume() {
        super.onResume()
        if (_binding != null) loadMood()
    }

    // Tanpa parameter = cek-in baru, dengan parameter = edit
    private fun openForm(item: MoodHarian? = null) {
        val intent = Intent(requireContext(), MoodFormActivity::class.java)
        if (item != null) {
            intent.putExtra("id", item.id)
            intent.putExtra("mood", item.mood)
            intent.putExtra("stres", item.tingkatStres)
            intent.putExtra("tidur", item.jamTidur)
            intent.putExtra("catatan", item.catatan)
        }
        startActivity(intent)
    }

    // READ: GET /rest/v1/mood_harian?username=eq.<username>
    private fun loadMood() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val list = RetrofitClient.service.getMood(
                    RetrofitClient.API_KEY, "eq.$username"
                )
                if (_binding == null) return@launch
                adapter.updateMood(list)
                binding.tvEmpty.isVisible = list.isEmpty()
                binding.tvCount.text = "${list.size} cek-in tersimpan"
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat riwayat mood",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // DELETE: tanya dulu, lalu DELETE /rest/v1/mood_harian?id=eq.N
    private fun confirmDelete(item: MoodHarian) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus cek-in")
            .setMessage("Hapus cek-in mood tanggal ${item.createdAt?.take(10)}?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteMood(
                            RetrofitClient.API_KEY, "eq.${item.id}"
                        )
                        if (response.isSuccessful) loadMood()
                        else Toast.makeText(
                            requireContext(),
                            "Gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        Toast.makeText(
                            requireContext(),
                            "Koneksi gagal", Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }.show()
    }

    override fun onDestroyView() {
        binding.rvMood.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
