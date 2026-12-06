package com.example.wildanfahrezy_3tib

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.wildanfahrezy_3tib.data.model.KontakDukungan
import com.example.wildanfahrezy_3tib.databinding.ItemKontakBinding

// Menampilkan daftar Teman Cerita. Aksi telepon/edit/hapus diteruskan ke KontakActivity.
class KontakAdapter(
    private val onCall: (KontakDukungan) -> Unit,
    private val onEdit: (KontakDukungan) -> Unit,
    private val onDelete: (KontakDukungan) -> Unit
) : RecyclerView.Adapter<KontakAdapter.KontakViewHolder>() {

    private val items = mutableListOf<KontakDukungan>()

    class KontakViewHolder(val binding: ItemKontakBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): KontakViewHolder {
        val binding = ItemKontakBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KontakViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KontakViewHolder, position: Int) {
        val kontak = items[position]
        holder.binding.tvNama.text = kontak.nama
        holder.binding.tvHubungan.text = "${kontak.hubungan} · ${kontak.nomorHp}"
        holder.binding.tvCatatan.text =
            if (kontak.catatan.isNullOrBlank()) "Tanpa catatan" else kontak.catatan

        holder.binding.btnCall.setOnClickListener { onCall(kontak) }
        holder.binding.btnEdit.setOnClickListener { onEdit(kontak) }
        holder.binding.btnDelete.setOnClickListener { onDelete(kontak) }
    }

    override fun getItemCount(): Int = items.size

    fun updateKontak(newItems: List<KontakDukungan>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
