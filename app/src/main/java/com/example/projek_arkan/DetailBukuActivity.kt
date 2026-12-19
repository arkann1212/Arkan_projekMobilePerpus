package com.example.projek_arkan

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projek_arkan.data.AppDatabase
import com.example.projek_arkan.data.entity.BukuTersimpanEntity
import com.example.projek_arkan.databinding.ActivityDetailBukuBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailBukuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBukuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBukuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarDetail.navigationIcon?.setTint(getColor(R.color.navy))
        binding.toolbarDetail.setNavigationOnClickListener {
            finish()
        }

        // 1. Ambil data buku dari BerandaFragment / TersimpanFragment / RiwayatFragment
        val judul = intent.getStringExtra("EXTRA_JUDUL")?.trim().orEmpty().ifBlank { "Tanpa Judul" }
        val penulis = intent.getStringExtra("EXTRA_PENULIS")?.trim().orEmpty().ifBlank { "Tanpa Penulis" }
        val cover = intent.getIntExtra("EXTRA_COVER", R.drawable.encyclopedia_of_science_cover)
        val pdfUrl = intent.getStringExtra("EXTRA_PDF_URL")?.trim()

        binding.JudulDetail.text = judul
        binding.PenulisDetail.text = penulis
        binding.CoverDetail.setImageResource(cover)

        // 2. Tombol Baca Buku -> buka PdfReaderActivity
        binding.btnBacaBuku.setOnClickListener {
            if (!isValidPdfUrl(pdfUrl)) {
                Toast.makeText(this, "File PDF belum tersedia untuk buku ini", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val readerIntent = Intent(this, PdfReaderActivity::class.java).apply {
                putExtra("EXTRA_JUDUL", judul)
                putExtra("EXTRA_PENULIS", penulis)
                putExtra("EXTRA_COVER", cover)
                putExtra("EXTRA_PDF_URL", pdfUrl)
            }
            startActivity(readerIntent)
        }

        // 3. Tombol Unduh / Simpan -> simpan ke Room beserta pdfUrl
        binding.btnUnduh.setOnClickListener {
            tampilkanDialogSimpan(judul, penulis, cover, pdfUrl)
        }
    }

    private fun isValidPdfUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return url.startsWith("https://", ignoreCase = true) ||
                url.startsWith("http://", ignoreCase = true)
    }

    private fun tampilkanDialogSimpan(
        judul: String,
        penulis: String,
        cover: Int,
        pdfUrl: String?
    ) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Simpan Buku")
            .setMessage("Unduh dan tambahkan '$judul' ke daftar Tersimpan?")
            .setPositiveButton("Simpan") { _, _ ->
                val db = AppDatabase.getInstance(this)
                lifecycleScope.launch {
                    try {
                        val sudahAda = withContext(Dispatchers.IO) {
                            db.bukuTersimpanDao().getAll().any {
                                it.judul.equals(judul, ignoreCase = true)
                            }
                        }

                        if (sudahAda) {
                            Toast.makeText(
                                this@DetailBukuActivity,
                                "'$judul' sudah ada di daftar Tersimpan",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@launch
                        }

                        withContext(Dispatchers.IO) {
                            val entity = BukuTersimpanEntity(
                                judul = judul,
                                penulis = penulis,
                                cover = cover,
                                pdfUrl = pdfUrl
                            )
                            db.bukuTersimpanDao().insert(entity)
                        }

                        Toast.makeText(
                            this@DetailBukuActivity,
                            "Buku berhasil disimpan!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (_: Exception) {
                        Toast.makeText(
                            this@DetailBukuActivity,
                            "Gagal menyimpan buku",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}