package com.example.projek_arkan

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projek_arkan.databinding.FragmentMapsBinding

class MapsFragment : Fragment() {
    private var _binding: FragmentMapsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: LokasiPekanbaruAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = LokasiPekanbaruAdapter(DaftarLokasiPekanbaru.semua.toMutableList()) { lokasi ->
            bukaGoogleMaps(lokasi.queryMaps)
        }

        binding.rvLokasiPekanbaru.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLokasiPekanbaru.adapter = adapter

        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val filtered = when (checkedIds.firstOrNull()) {
                R.id.chipPerpus -> DaftarLokasiPekanbaru.semua.filter { it.kategori == "Perpustakaan" }
                R.id.chipTokoBuku -> DaftarLokasiPekanbaru.semua.filter { it.kategori == "Toko Buku" }
                else -> DaftarLokasiPekanbaru.semua
            }
            adapter.updateData(filtered)
        }
    }

    private fun bukaGoogleMaps(query: String) {
        val encoded = Uri.encode(query)
        val appUri = Uri.parse("geo:0,0?q=$encoded")
        val appIntent = Intent(Intent.ACTION_VIEW, appUri).apply {
            setPackage("com.google.android.apps.maps")
        }
        try {
            startActivity(appIntent)
        } catch (_: ActivityNotFoundException) {
            try {
                val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "Tidak dapat membuka Google Maps", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}