package com.example.wildanfahrezy_3tib

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.wildanfahrezy_3tib.data.model.MoodHarian
import com.example.wildanfahrezy_3tib.databinding.ItemMoodHarianBinding

// Menampilkan riwayat cek-in mood. Aksi edit/hapus diteruskan ke MoodFragment.
class MoodAdapter(
    private val onEdit: (MoodHarian) -> Unit,
    private val onDelete: (MoodHarian) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    private val items = mutableListOf<MoodHarian>()

    class MoodViewHolder(val binding: ItemMoodHarianBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): MoodViewHolder {
        val binding = ItemMoodHarianBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val item = items[position]

        // angka mood dari server diubah jadi nama + gambar wajah (MoodModel yang sudah ada)
        val mood = MoodModel.get(item.mood)
        holder.binding.ivMood.setImageResource(mood.iconRes)
        holder.binding.tvMood.text = mood.name

        // created_at dari Supabase, contoh "2026-12-06T07:30:00+00:00" -> ambil tanggalnya saja
        holder.binding.tvTanggal.text = item.createdAt?.take(10) ?: "-"
        holder.binding.tvDetail.text = "Stres ${item.tingkatStres}/10 · Tidur ${item.jamTidur} jam"
        holder.binding.tvCatatan.text =
            if (item.catatan.isNullOrBlank()) "Tanpa catatan" else item.catatan

        holder.binding.btnEdit.setOnClickListener { onEdit(item) }
        holder.binding.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size

    fun updateMood(newItems: List<MoodHarian>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
