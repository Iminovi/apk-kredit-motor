package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class JenisTransaksi(val label: String) {
  DP_AWAL("DP & Biaya Awal"),
  ANGSURAN("Angsuran Bulanan"),
}

@Entity(
  tableName = "transaksi_keuangan",
  foreignKeys = [
    ForeignKey(
      entity = PengajuanKreditEntity::class,
      parentColumns = ["id"],
      childColumns = ["pengajuanId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["pengajuanId"])],
)
data class TransaksiKeuanganEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val pengajuanId: Long,
  val nomorPengajuan: String,
  val namaKreditor: String,
  val namaMotor: String,
  val jenis: String,
  val angsuranKe: Int = 0,
  val nominal: Long,
  val tanggalTransaksi: Long = System.currentTimeMillis(),
  val keterangan: String = "",
) {
  val jenisEnum: JenisTransaksi
    get() = runCatching { JenisTransaksi.valueOf(jenis) }.getOrDefault(JenisTransaksi.ANGSURAN)
}
