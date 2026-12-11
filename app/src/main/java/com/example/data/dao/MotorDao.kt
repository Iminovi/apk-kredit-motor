package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.MotorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MotorDao {
  @Query("SELECT * FROM motor ORDER BY createdAt DESC")
  fun getAllMotor(): Flow<List<MotorEntity>>

  @Query("SELECT COUNT(*) FROM motor")
  suspend fun countAll(): Int

  @Query("SELECT COUNT(*) FROM pengajuan_kredit WHERE motorId = :motorId")
  suspend fun countReferencedPengajuan(motorId: Long): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(motor: MotorEntity): Long

  @Update
  suspend fun update(motor: MotorEntity)

  @Delete
  suspend fun delete(motor: MotorEntity)
}
