package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "motor")
data class MotorEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val kodeMotor: String,
  val merk: String,
  val tipe: String,
  val tahun: Int,
  val warna: String,
  val kategori: String,
  val hargaOtr: Long,
  val stok: Int,
  val createdAt: Long = System.currentTimeMillis(),
)
