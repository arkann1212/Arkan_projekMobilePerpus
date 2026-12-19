package com.example.projek_arkan.network

import com.example.projek_arkan.model.Buku
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    @GET("koleksi_buku")
    suspend fun getAllBuku(
        @Header("Accept-Profile") schema: String = "digiperpus",
        @Query("select") select: String = "*",
        @Query("order") order: String = "id.asc"
    ): Response<List<Buku>>

    @Headers("Prefer: return=representation")
    @POST("koleksi_buku")
    suspend fun insertBuku(
        @Header("Content-Profile") schema: String = "digiperpus",
        @Body buku: Buku
    ): Response<List<Buku>>

    @Headers("Prefer: return=representation")
    @PATCH("koleksi_buku")
    suspend fun updateBuku(
        @Header("Content-Profile") schema: String = "digiperpus",
        @Query("id") idFilter: String, // contoh: "eq.1"
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<Buku>>

    @DELETE("koleksi_buku")
    suspend fun deleteBuku(
        @Header("Content-Profile") schema: String = "digiperpus",
        @Query("id") idFilter: String // contoh: "eq.1"
    ): Response<Unit>
}