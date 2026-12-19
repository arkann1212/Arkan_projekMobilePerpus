package com.example.projek_arkan.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "riwayat_baca",
    indices = [Index(value = ["judul"], unique = true)]
)
data class RiwayatBacaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val judul: String,
    val penulis: String,
    val cover: Int,
    val pdfUrl: String?,
    val localPdfPath: String? = null,
    val halamanTerakhir: Int = 0,
    val totalHalaman: Int = 0,
    val progresPersen: Int = 0,
    val waktuTerakhirBaca: Long = System.currentTimeMillis()
)