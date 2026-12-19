package com.example.projek_arkan

data class BukuModel(
    val cover: Int,
    val judul: String,
    val penulis: String,
    val pdfUrl: String? = null
)