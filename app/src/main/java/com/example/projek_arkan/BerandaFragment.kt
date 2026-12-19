package com.example.projek_arkan

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projek_arkan.RecyclerView.BukuHorizontalAdapter
import com.example.projek_arkan.RecyclerView.BukuVertikalAdapter
import com.example.projek_arkan.databinding.FragmentBerandaBinding
import com.example.projek_arkan.model.Buku
import com.example.projek_arkan.network.RetrofitClient
import kotlinx.coroutines.launch

class BerandaFragment : Fragment() {
    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapterHorizontal: BukuHorizontalAdapter
    private lateinit var adapterVertikal: BukuVertikalAdapter

    private val daftarAwal = listOf(
        BukuModel(R.drawable.book_of_proof_cover, "Geografi Indonesia", "Budi Susilo"),
        BukuModel(R.drawable.the_maths_magic_cover, "The Maths Book", "Clifford A. Pickover"),
        BukuModel(R.drawable.coversherlock, "Sherlock Holmes", "Sir Arthur Conan Doyle"),
        BukuModel(R.drawable.coverstatistika, "Statistika Dasar", "Padriani")
    )

    private val daftarRekomendasiAwal = listOf(
        BukuModel(R.drawable.coversherlock, "Sherlock Holmes", "Sir Arthur Conan Doyle"),
        BukuModel(R.drawable.coverstatistika, "Statistika Dasar", "Padriani"),
        BukuModel(R.drawable.encyclopedia_of_science_cover, "Encyclopedia Of Science", "DK Publishing"),
        BukuModel(R.drawable.filsafat_sains_cover, "Filsafat Sains", "Jerome R. Ravertz")
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapterHorizontal = BukuHorizontalAdapter(daftarAwal.toMutableList()) { buku ->
            bukaDetailBuku(buku)
        }
        binding.rvJudulBaru.adapter = adapterHorizontal

        adapterVertikal = BukuVertikalAdapter(daftarRekomendasiAwal.toMutableList()) { buku ->
            bukaDetailBuku(buku)
        }
        binding.rvRekomendasi.adapter = adapterVertikal

        muatPdfDariSupabase()
    }

    private fun muatPdfDariSupabase() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getAllBuku()
                if (response.isSuccessful && isAdded) {
                    val dataSupabase = response.body().orEmpty()
                    Log.d("DIGIPERPUS_PDF", "Jumlah data Supabase: ${dataSupabase.size}")

                    if (dataSupabase.isNotEmpty()) {
                        val mergedHorizontal = daftarAwal.map { lokal ->
                            lokal.copy(pdfUrl = cariPdfUrlDiSupabase(lokal.judul, dataSupabase))
                        }
                        val mergedVertikal = daftarRekomendasiAwal.map { lokal ->
                            lokal.copy(pdfUrl = cariPdfUrlDiSupabase(lokal.judul, dataSupabase))
                        }

                        adapterHorizontal.updateData(mergedHorizontal)
                        adapterVertikal.updateData(mergedVertikal)
                    }
                } else if (isAdded) {
                    Log.e("DIGIPERPUS_PDF", "HTTP error: ${response.code()}")
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat PDF (${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("DIGIPERPUS_PDF", "Gagal terhubung ke Supabase", e)
                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        "Mode offline / gagal terhubung ke server",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun cariPdfUrlDiSupabase(judulLokal: String, daftarSupabase: List<Buku>): String? {
        val key = judulLokal.trim().lowercase()

        // 1. Cocokkan judul persis
        val exact = daftarSupabase.firstOrNull {
            it.judul.trim().lowercase() == key && !it.pdfUrl.isNullOrBlank()
        }
        if (exact != null) return exact.pdfUrl?.trim()

        // 2. Cocokkan kata kunci / alias
        val alias = daftarSupabase.firstOrNull { bukuApi ->
            val judulApi = bukuApi.judul.trim().lowercase()
            val cocok = when {
                "sherlock" in key -> "sherlock" in judulApi
                "statistika" in key -> "statistika" in judulApi
                else -> judulApi in key || key in judulApi
            }
            cocok && !bukuApi.pdfUrl.isNullOrBlank()
        }
        return alias?.pdfUrl?.trim()
    }

    private fun bukaDetailBuku(buku: BukuModel) {
        Log.d("DIGIPERPUS_PDF", "Buka detail: ${buku.judul} -> ${buku.pdfUrl}")
        val intent = Intent(requireContext(), DetailBukuActivity::class.java).apply {
            putExtra("EXTRA_JUDUL", buku.judul)
            putExtra("EXTRA_PENULIS", buku.penulis)
            putExtra("EXTRA_COVER", buku.cover)
            putExtra("EXTRA_PDF_URL", buku.pdfUrl)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}