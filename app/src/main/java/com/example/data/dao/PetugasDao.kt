package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.PetugasEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PetugasDao {
  @Query("SELECT * FROM petugas ORDER BY createdAt DESC")
  fun getAllPetugas(): Flow<List<PetugasEntity>>

  @Query("SELECT COUNT(*) FROM petugas")
  suspend fun countAll(): Int

  @Query("SELECT COUNT(*) FROM pengajuan_kredit WHERE petugasId = :petugasId")
  suspend fun countReferencedPengajuan(petugasId: Long): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(petugas: PetugasEntity): Long

  @Update
  suspend fun update(petugas: PetugasEntity)

  @Delete
  suspend fun delete(petugas: PetugasEntity)
}
