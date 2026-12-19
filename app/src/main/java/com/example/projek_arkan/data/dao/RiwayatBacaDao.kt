package com.example.projek_arkan.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.projek_arkan.data.entity.RiwayatBacaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RiwayatBacaDao {
    @Query("SELECT * FROM riwayat_baca ORDER BY waktuTerakhirBaca DESC")
    fun amatiSemuaRiwayat(): Flow<List<RiwayatBacaEntity>>

    @Query("SELECT * FROM riwayat_baca WHERE judul = :judul LIMIT 1")
    suspend fun cariByJudul(judul: String): RiwayatBacaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRiwayat(item: RiwayatBacaEntity)
}