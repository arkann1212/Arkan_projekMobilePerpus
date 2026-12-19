package com.example.projek_arkan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_arkan.databinding.ItemLokasiPekanbaruBinding

class LokasiPekanbaruAdapter(
    private val items: MutableList<LokasiBukuModel>,
    private val onBukaMaps: (LokasiBukuModel) -> Unit
) : RecyclerView.Adapter<LokasiPekanbaruAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemLokasiPekanbaruBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LokasiBukuModel) {
            binding.tvKategori.text = item.kategori
            binding.tvNama.text = item.nama
            binding.tvAlamat.text = item.alamat
            binding.tvJamBuka.text = item.jamBuka
            binding.btnBukaMaps.setOnClickListener {
                onBukaMaps(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLokasiPekanbaruBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<LokasiBukuModel>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}