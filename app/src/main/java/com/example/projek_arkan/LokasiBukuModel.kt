package com.example.projek_arkan

data class LokasiBukuModel(
    val nama: String,
    val kategori: String, // "Perpustakaan" atau "Toko Buku"
    val alamat: String,
    val jamBuka: String,
    val queryMaps: String
)

object DaftarLokasiPekanbaru {
    val semua: List<LokasiBukuModel> = listOf(
        LokasiBukuModel(
            nama = "Perpustakaan Soeman HS Provinsi Riau",
            kategori = "Perpustakaan",
            alamat = "Jl. Jend. Sudirman No.462, Jadirejo, Sukajadi, Pekanbaru",
            jamBuka = "08.00 - 16.30 WIB (bervariasi per hari)",
            queryMaps = "Perpustakaan Soeman HS Provinsi Riau Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Dispusip Pekanbaru",
            kategori = "Perpustakaan",
            alamat = "Jl. Dr. Sutomo No.1, Suka Mulia, Sail, Pekanbaru",
            jamBuka = "08.00 - 16.30 WIB (bervariasi per hari)",
            queryMaps = "Dinas Perpustakaan dan Kearsipan Kota Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Perpustakaan Universitas Riau",
            kategori = "Perpustakaan",
            alamat = "Simpang Baru, Binawidya, Pekanbaru",
            jamBuka = "08.00 - 16.00 WIB",
            queryMaps = "Perpustakaan Universitas Riau Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Perpustakaan Umar Bin Khatab",
            kategori = "Perpustakaan",
            alamat = "Jl. Delima No.149, Tobek Godang, Binawidya, Pekanbaru",
            jamBuka = "Cek di Google Maps",
            queryMaps = "Perpustakaan Umar Bin Khatab Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "PERPUSTAKAAN RISALAH ILMU",
            kategori = "Perpustakaan",
            alamat = "Rintis, Lima Puluh, Pekanbaru",
            jamBuka = "Cek di Google Maps",
            queryMaps = "PERPUSTAKAAN RISALAH ILMU Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Gramedia Sudirman Pekanbaru",
            kategori = "Toko Buku",
            alamat = "Jl. Jend. Sudirman No.245, Simpang Empat, Pekanbaru Kota",
            jamBuka = "09.00 - 22.00 WIB",
            queryMaps = "Gramedia Sudirman Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Gramedia Mall Pekanbaru",
            kategori = "Toko Buku",
            alamat = "Mal Pekanbaru, Jl. Jend. Sudirman No.123 Lt 2",
            jamBuka = "10.00 - 21.30 WIB",
            queryMaps = "Gramedia Mall Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Gramedia Mall SKA Pekanbaru",
            kategori = "Toko Buku",
            alamat = "Mall SKA Lt 2F, Jl. Soekarno Hatta, Marpoyan Damai",
            jamBuka = "10.00 - 21.30 WIB",
            queryMaps = "Gramedia Mall Ska Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Toko Buku Zanafa",
            kategori = "Toko Buku",
            alamat = "Kompleks Metropolitan City Giant, Binawidya, Pekanbaru",
            jamBuka = "09.30 - 21.30 WIB",
            queryMaps = "Toko Buku Zanafa Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Toko Buku & Alat Tulis Riau Agung",
            kategori = "Toko Buku",
            alamat = "Jl. Jend. A. Yani No.16, Senapelan, Pekanbaru",
            jamBuka = "09.00 - 22.00 WIB",
            queryMaps = "Toko Buku Riau Agung Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Pustaka 2000 Toko Buku",
            kategori = "Toko Buku",
            alamat = "Sialang Munggu, Tuah Madani, Pekanbaru",
            jamBuka = "09.00 - 21.30 WIB",
            queryMaps = "Pustaka 2000 Toko Buku Pekanbaru"
        ),
        LokasiBukuModel(
            nama = "Toko Buku Budi",
            kategori = "Toko Buku",
            alamat = "Jl. Jend. Sudirman, Sukaramai, Pekanbaru Kota",
            jamBuka = "08.00 - 18.00 WIB",
            queryMaps = "Toko Buku Budi Pekanbaru"
        )
    )
}