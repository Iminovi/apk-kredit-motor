package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.KreditorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KreditorDao {
  @Query("SELECT * FROM kreditor ORDER BY createdAt DESC")
  fun getAllKreditor(): Flow<List<KreditorEntity>>

  @Query("SELECT COUNT(*) FROM kreditor")
  suspend fun countAll(): Int

  @Query("SELECT COUNT(*) FROM pengajuan_kredit WHERE kreditorId = :kreditorId")
  suspend fun countReferencedPengajuan(kreditorId: Long): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(kreditor: KreditorEntity): Long

  @Update
  suspend fun update(kreditor: KreditorEntity)

  @Delete
  suspend fun delete(kreditor: KreditorEntity)
}
