package com.example.projek_arkan

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projek_arkan.data.AppDatabase
import com.example.projek_arkan.data.entity.RiwayatBacaEntity
import com.example.projek_arkan.databinding.ActivityPdfReaderBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class PdfReaderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPdfReaderBinding

    private var parcelFileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    private var currentPage: PdfRenderer.Page? = null
    private var currentBitmap: Bitmap? = null

    private var pageIndex = 0
    private var localPdfPath: String? = null
    private var loadJob: Job? = null

    private var judul = "Tanpa Judul"
    private var penulis = "Tanpa Penulis"
    private var cover = R.drawable.encyclopedia_of_science_cover
    private var pdfUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        judul = intent.getStringExtra("EXTRA_JUDUL") ?: "Tanpa Judul"
        penulis = intent.getStringExtra("EXTRA_PENULIS") ?: "Tanpa Penulis"
        cover = intent.getIntExtra("EXTRA_COVER", R.drawable.encyclopedia_of_science_cover)
        pdfUrl = intent.getStringExtra("EXTRA_PDF_URL")?.trim()
        localPdfPath = intent.getStringExtra("EXTRA_LOCAL_PDF_PATH")?.trim()

        if (savedInstanceState != null) {
            pageIndex = savedInstanceState.getInt(STATE_PAGE_INDEX, 0)
            localPdfPath = savedInstanceState.getString(STATE_LOCAL_PDF_PATH) ?: localPdfPath
        }

        binding.toolbarPdf.title = judul
        binding.toolbarPdf.setNavigationOnClickListener { finish() }

        binding.btnPrevPage.setOnClickListener {
            if (pageIndex > 0) {
                renderPage(pageIndex - 1)
                simpanProgresRiwayat()
            }
        }

        binding.btnNextPage.setOnClickListener {
            val total = pdfRenderer?.pageCount ?: 0
            if (pageIndex + 1 < total) {
                renderPage(pageIndex + 1)
                simpanProgresRiwayat()
            }
        }

        setKontrolEnabled(false)
        muatPdfDanRiwayat()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_PAGE_INDEX, pageIndex)
        outState.putString(STATE_LOCAL_PDF_PATH, localPdfPath)
    }

    private fun muatPdfDanRiwayat() {
        val url = pdfUrl
        val cachedPath = localPdfPath

        if (url.isNullOrBlank() && cachedPath.isNullOrBlank()) {
            Toast.makeText(this, "URL PDF tidak tersedia", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadJob?.cancel()
        loadJob = lifecycleScope.launch {
            binding.progressPdf.visibility = View.VISIBLE

            val riwayatLama = withContext(Dispatchers.IO) {
                AppDatabase.getInstance(this@PdfReaderActivity)
                    .riwayatBacaDao()
                    .cariByJudul(judul)
            }

            val file = withContext(Dispatchers.IO) {
                val dariCache = cachedPath?.let { File(it) }
                if (dariCache != null && dariCache.exists() && dariCache.length() > 0L) {
                    dariCache
                } else if (!url.isNullOrBlank()) {
                    downloadPdfToCache(url)
                } else {
                    null
                }
            }

            binding.progressPdf.visibility = View.GONE

            if (isFinishing || isDestroyed) return@launch

            if (file == null || !file.exists() || file.length() == 0L) {
                Toast.makeText(this@PdfReaderActivity, "Gagal memuat atau mengunduh PDF", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            localPdfPath = file.absolutePath

            val dibuka = try {
                bukaRenderer(file)
                true
            } catch (_: Exception) {
                // Jika file cache korup/bukan PDF valid, hapus lalu coba unduh ulang sekali
                file.delete()
                if (!url.isNullOrBlank()) {
                    val freshFile = withContext(Dispatchers.IO) { downloadPdfToCache(url, forceDownload = true) }
                    if (freshFile != null && freshFile.exists()) {
                        try {
                            localPdfPath = freshFile.absolutePath
                            bukaRenderer(freshFile)
                            true
                        } catch (_: Exception) {
                            false
                        }
                    } else {
                        false
                    }
                } else {
                    false
                }
            }

            if (!dibuka) {
                Toast.makeText(this@PdfReaderActivity, "File PDF tidak valid atau rusak", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val total = pdfRenderer?.pageCount ?: 0
            if (total <= 0) {
                Toast.makeText(this@PdfReaderActivity, "PDF tidak memiliki halaman", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val targetPage = if (pageIndex > 0) pageIndex else (riwayatLama?.halamanTerakhir ?: 0)
            val startPage = targetPage.coerceIn(0, total - 1)
            renderPage(startPage)
            simpanProgresRiwayat()
        }
    }

    private fun downloadPdfToCache(urlString: String, forceDownload: Boolean = false): File? {
        return try {
            val safeName = "buku_${judul.hashCode()}.pdf"
            val outFile = File(cacheDir, safeName)
            if (!forceDownload && outFile.exists() && outFile.length() > 0L) {
                return outFile
            }

            val tempFile = File(cacheDir, "$safeName.tmp")
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("Accept", "application/pdf,*/*")
            }

            conn.connect()
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }

            conn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            conn.disconnect()

            if (!tempFile.exists() || tempFile.length() == 0L) {
                tempFile.delete()
                return null
            }

            if (outFile.exists()) outFile.delete()
            if (tempFile.renameTo(outFile)) outFile else tempFile
        } catch (_: Exception) {
            null
        }
    }

    private fun bukaRenderer(file: File) {
        tutupRenderer()
        val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        parcelFileDescriptor = pfd
        pdfRenderer = PdfRenderer(pfd)
    }

    private fun renderPage(index: Int) {
        val renderer = pdfRenderer ?: return
        val total = renderer.pageCount
        if (total <= 0) return

        pageIndex = index.coerceIn(0, total - 1)
        currentPage?.close()
        val page = renderer.openPage(pageIndex)
        currentPage = page

        val targetWidth = resources.displayMetrics.widthPixels.coerceAtLeast(480).coerceAtMost(1440)
        val aspectRatio = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
        val targetHeight = (targetWidth * aspectRatio).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

        binding.imgPdfPage.setImageBitmap(bitmap)
        currentBitmap?.recycle()
        currentBitmap = bitmap

        binding.tvPageInfo.text = "Halaman ${pageIndex + 1} / $total"
        binding.btnPrevPage.isEnabled = pageIndex > 0
        binding.btnNextPage.isEnabled = pageIndex + 1 < total
    }

    private fun setKontrolEnabled(enabled: Boolean) {
        binding.btnPrevPage.isEnabled = enabled
        binding.btnNextPage.isEnabled = enabled
    }

    private fun simpanProgresRiwayat() {
        val total = pdfRenderer?.pageCount ?: 0
        if (total <= 0) return

        val persen = (((pageIndex + 1).toFloat() / total.toFloat()) * 100)
            .toInt()
            .coerceIn(0, 100)

        val entity = RiwayatBacaEntity(
            judul = judul,
            penulis = penulis,
            cover = cover,
            pdfUrl = pdfUrl,
            localPdfPath = localPdfPath,
            halamanTerakhir = pageIndex,
            totalHalaman = total,
            progresPersen = persen,
            waktuTerakhirBaca = System.currentTimeMillis()
        )

        lifecycleScope.launch(Dispatchers.IO) {
            AppDatabase.getInstance(this@PdfReaderActivity)
                .riwayatBacaDao()
                .upsertRiwayat(entity)
        }
    }

    private fun tutupRenderer() {
        try {
            currentPage?.close()
            pdfRenderer?.close()
            parcelFileDescriptor?.close()
        } catch (_: Exception) {
        } finally {
            currentPage = null
            pdfRenderer = null
            parcelFileDescriptor = null
        }
    }

    override fun onPause() {
        super.onPause()
        simpanProgresRiwayat()
    }

    override fun onDestroy() {
        loadJob?.cancel()
        tutupRenderer()
        binding.imgPdfPage.setImageDrawable(null)
        currentBitmap?.recycle()
        currentBitmap = null
        super.onDestroy()
    }

    companion object {
        private const val STATE_PAGE_INDEX = "state_page_index"
        private const val STATE_LOCAL_PDF_PATH = "state_local_pdf_path"
    }
}