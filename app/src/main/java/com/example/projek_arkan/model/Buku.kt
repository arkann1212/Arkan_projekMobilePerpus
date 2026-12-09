package com.example.projek_arkan.model

import com.google.gson.annotations.SerializedName

data class Buku(
    val id: Long? = null,
    val judul: String,
    val penulis: String,
    @SerializedName("pdf_url")
    val pdfUrl: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)