package com.example

import com.example.domain.CreditCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class CreditCalculatorTest {
  @Test
  fun `flat rate calculation with admin and insurance fees is accurate`() {
    val sim = CreditCalculator.hitungBungaFlat(
      hargaOtr = 25_000_000L,
      dp = 5_000_000L,
      tenorBulan = 24,
      bungaFlatPersenPerTahun = 12.0,
      biayaAdmin = 650_000L,
      biayaAsuransi = 850_000L,
    )

    assertEquals(20_000_000L, sim.pokokHutang)
    assertEquals(4_800_000L, sim.totalBunga)
    assertEquals(24_800_000L, sim.totalPinjamanDanBunga)
    assertEquals(1_033_333L, sim.angsuranPerBulan)
    assertEquals(6_500_000L, sim.totalBayarPertama)
  }
}
