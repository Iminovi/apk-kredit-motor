package com.example.domain

import kotlin.math.roundToLong

data class SimulasiKredit(
  val hargaOtr: Long,
  val dp: Long,
  val persentaseDp: Double,
  val tenorBulan: Int,
  val bungaFlatPersenPerTahun: Double,
  val biayaAdmin: Long,
  val biayaAsuransi: Long,
  val pokokHutang: Long,
  val totalBunga: Long,
  val totalPinjamanDanBunga: Long,
  val angsuranPerBulan: Long,
  val totalBayarPertama: Long,
  val totalKeseluruhanDibayar: Long,
)

object CreditCalculator {
  fun hitungBungaFlat(
    hargaOtr: Long,
    dp: Long,
    tenorBulan: Int,
    bungaFlatPersenPerTahun: Double,
    biayaAdmin: Long,
    biayaAsuransi: Long,
  ): SimulasiKredit {
    val safeOtr = hargaOtr.coerceAtLeast(0L)
    val safeDp = dp.coerceIn(0L, safeOtr)
    val safeTenor = tenorBulan.coerceAtLeast(1)
    val safeBunga = bungaFlatPersenPerTahun.coerceAtLeast(0.0)
    val safeAdmin = biayaAdmin.coerceAtLeast(0L)
    val safeAsuransi = biayaAsuransi.coerceAtLeast(0L)

    val pokokHutang = (safeOtr - safeDp).coerceAtLeast(0L)
    val tahun = safeTenor.toDouble() / 12.0
    val totalBunga = (pokokHutang.toDouble() * (safeBunga / 100.0) * tahun).roundToLong()
    val totalPinjamanDanBunga = pokokHutang + totalBunga
    val angsuranPerBulan = (totalPinjamanDanBunga.toDouble() / safeTenor.toDouble()).roundToLong()
    val totalBayarPertama = safeDp + safeAdmin + safeAsuransi
    val totalKeseluruhanDibayar = totalBayarPertama + (angsuranPerBulan * safeTenor)
    val persentaseDp = if (safeOtr > 0L) (safeDp.toDouble() * 100.0) / safeOtr.toDouble() else 0.0

    return SimulasiKredit(
      hargaOtr = safeOtr,
      dp = safeDp,
      persentaseDp = persentaseDp,
      tenorBulan = safeTenor,
      bungaFlatPersenPerTahun = safeBunga,
      biayaAdmin = safeAdmin,
      biayaAsuransi = safeAsuransi,
      pokokHutang = pokokHutang,
      totalBunga = totalBunga,
      totalPinjamanDanBunga = totalPinjamanDanBunga,
      angsuranPerBulan = angsuranPerBulan,
      totalBayarPertama = totalBayarPertama,
      totalKeseluruhanDibayar = totalKeseluruhanDibayar,
    )
  }
}
