package com.example.projek_arkan.RecyclerView

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_arkan.data.entity.RiwayatBacaEntity
import com.example.projek_arkan.databinding.ItemRiwayatBacaBinding

class RiwayatBacaAdapter(
    private val items: MutableList<RiwayatBacaEntity>,
    private val onItemClick: (RiwayatBacaEntity) -> Unit
) : RecyclerView.Adapter<RiwayatBacaAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemRiwayatBacaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRiwayatBacaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvJudulRiwayat.text = item.judul
        holder.binding.tvPenulisRiwayat.text = item.penulis
        holder.binding.imgCoverRiwayat.setImageResource(item.cover)
        val halSekarang = (item.halamanTerakhir + 1).coerceAtLeast(1)
        holder.binding.tvProgresRiwayat.text =
            "Hal. $halSekarang / ${item.totalHalaman} (${item.progresPersen}%)"

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newList: List<RiwayatBacaEntity>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}