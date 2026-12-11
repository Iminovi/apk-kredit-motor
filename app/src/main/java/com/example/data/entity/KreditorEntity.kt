package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kreditor")
data class KreditorEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val nik: String,
  val nama: String,
  val noTelepon: String,
  val alamat: String,
  val pekerjaan: String,
  val penghasilanBulanan: Long,
  val createdAt: Long = System.currentTimeMillis(),
)
