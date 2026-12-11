package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.TransaksiKeuanganEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransaksiDao {
  @Query("SELECT * FROM transaksi_keuangan ORDER BY tanggalTransaksi DESC")
  fun getAllTransaksi(): Flow<List<TransaksiKeuanganEntity>>

  @Query("SELECT COALESCE(SUM(nominal), 0) FROM transaksi_keuangan")
  fun getTotalPendapatan(): Flow<Long>

  @Query("SELECT COUNT(*) FROM transaksi_keuangan WHERE pengajuanId = :pengajuanId AND jenis = :jenis")
  suspend fun countByPengajuanAndJenis(pengajuanId: Long, jenis: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(transaksi: TransaksiKeuanganEntity): Long

  @Delete
  suspend fun delete(transaksi: TransaksiKeuanganEntity)
}
