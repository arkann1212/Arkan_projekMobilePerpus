package com.example.projek_arkan.Tab

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projek_arkan.PdfReaderActivity
import com.example.projek_arkan.RecyclerView.RiwayatBacaAdapter
import com.example.projek_arkan.data.AppDatabase
import com.example.projek_arkan.data.entity.RiwayatBacaEntity
import com.example.projek_arkan.databinding.FragmentRiwayatBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RiwayatFragment : Fragment() {
    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RiwayatBacaAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RiwayatBacaAdapter(mutableListOf()) { item: RiwayatBacaEntity ->
            val intent = Intent(requireContext(), PdfReaderActivity::class.java).apply {
                putExtra("EXTRA_JUDUL", item.judul)
                putExtra("EXTRA_PENULIS", item.penulis)
                putExtra("EXTRA_COVER", item.cover)
                putExtra("EXTRA_PDF_URL", item.pdfUrl)
                putExtra("EXTRA_LOCAL_PDF_PATH", item.localPdfPath)
            }
            startActivity(intent)
        }

        binding.rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRiwayat.adapter = adapter
        binding.rvRiwayat.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )

        val dao = AppDatabase.getInstance(requireContext()).riwayatBacaDao()
        viewLifecycleOwner.lifecycleScope.launch {
            dao.amatiSemuaRiwayat().collectLatest { list ->
                if (_binding != null) adapter.updateData(list)
            }
        }
    }

    override fun onDestroyView() {
        binding.rvRiwayat.adapter = null
        _binding = null
        super.onDestroyView()
    }
}