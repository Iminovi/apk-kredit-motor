package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "petugas")
data class PetugasEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val kodePetugas: String,
  val nama: String,
  val jabatan: String,
  val noTelepon: String,
  val createdAt: Long = System.currentTimeMillis(),
)
