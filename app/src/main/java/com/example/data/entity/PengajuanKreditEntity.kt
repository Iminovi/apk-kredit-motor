package com.example.data.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class StatusPengajuan(val label: String) {
  MENUNGGU("Menunggu"),
  DISETUJUI("Disetujui"),
  DITOLAK("Ditolak"),
  LUNAS("Lunas"),
}

@Entity(
  tableName = "pengajuan_kredit",
  foreignKeys = [
    ForeignKey(
      entity = KreditorEntity::class,
      parentColumns = ["id"],
      childColumns = ["kreditorId"],
      onDelete = ForeignKey.RESTRICT,
    ),
    ForeignKey(
      entity = MotorEntity::class,
      parentColumns = ["id"],
      childColumns = ["motorId"],
      onDelete = ForeignKey.RESTRICT,
    ),
    ForeignKey(
      entity = PetugasEntity::class,
      parentColumns = ["id"],
      childColumns = ["petugasId"],
      onDelete = ForeignKey.RESTRICT,
    ),
  ],
  indices = [
    Index(value = ["kreditorId"]),
    Index(value = ["motorId"]),
    Index(value = ["petugasId"]),
  ],
)
data class PengajuanKreditEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val nomorPengajuan: String,
  val kreditorId: Long,
  val motorId: Long,
  val petugasId: Long,
  val hargaOtr: Long,
  val dp: Long,
  val tenorBulan: Int,
  val bungaFlatPersen: Double,
  val biayaAdmin: Long,
  val biayaAsuransi: Long,
  val pokokHutang: Long,
  val totalBunga: Long,
  val angsuranPerBulan: Long,
  val totalTagihan: Long,
  val totalBayarPertama: Long,
  val status: String = StatusPengajuan.MENUNGGU.name,
  val catatan: String = "",
  val tanggalPengajuan: Long = System.currentTimeMillis(),
)

data class PengajuanWithRelations(
  @Embedded val pengajuan: PengajuanKreditEntity,
  @Relation(parentColumn = "kreditorId", entityColumn = "id")
  val kreditor: KreditorEntity?,
  @Relation(parentColumn = "motorId", entityColumn = "id")
  val motor: MotorEntity?,
  @Relation(parentColumn = "petugasId", entityColumn = "id")
  val petugas: PetugasEntity?,
  @Relation(parentColumn = "id", entityColumn = "pengajuanId")
  val transaksiList: List<TransaksiKeuanganEntity> = emptyList(),
) {
  val statusEnum: StatusPengajuan
    get() = runCatching { StatusPengajuan.valueOf(pengajuan.status) }.getOrDefault(StatusPengajuan.MENUNGGU)

  val jumlahAngsuranTerbayar: Int
    get() = transaksiList.count { it.jenis == JenisTransaksi.ANGSURAN.name }

  val sudahBayarDp: Boolean
    get() = transaksiList.any { it.jenis == JenisTransaksi.DP_AWAL.name }

  val totalMasuk: Long
    get() = transaksiList.sumOf { it.nominal }
}
