package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.entity.PengajuanKreditEntity
import com.example.data.entity.PengajuanWithRelations
import kotlinx.coroutines.flow.Flow

@Dao
interface PengajuanDao {
  @Transaction
  @Query("SELECT * FROM pengajuan_kredit ORDER BY tanggalPengajuan DESC")
  fun getAllPengajuanWithRelations(): Flow<List<PengajuanWithRelations>>

  @Transaction
  @Query("SELECT * FROM pengajuan_kredit WHERE id = :id")
  fun getPengajuanWithRelationsById(id: Long): Flow<PengajuanWithRelations?>

  @Query("SELECT * FROM pengajuan_kredit WHERE id = :id")
  suspend fun getById(id: Long): PengajuanKreditEntity?

  @Query("UPDATE pengajuan_kredit SET status = :status WHERE id = :id")
  suspend fun updateStatus(id: Long, status: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(pengajuan: PengajuanKreditEntity): Long

  @Update
  suspend fun update(pengajuan: PengajuanKreditEntity)

  @Delete
  suspend fun delete(pengajuan: PengajuanKreditEntity)
}
