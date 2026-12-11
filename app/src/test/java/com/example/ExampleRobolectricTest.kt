package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.KreditRepository
import com.example.data.entity.JenisTransaksi
import com.example.data.entity.KreditorEntity
import com.example.data.entity.MotorEntity
import com.example.data.entity.PengajuanKreditEntity
import com.example.data.entity.PetugasEntity
import com.example.data.entity.StatusPengajuan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var db: AppDatabase
  private lateinit var repository: KreditRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repository = KreditRepository(db)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name matches Kredit Motor`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Kredit Motor", appName)
  }

  @Test
  fun `pengajuan and payment flow updates total pendapatan and status`() = runBlocking {
    val petugasId = repository.savePetugas(
      PetugasEntity(kodePetugas = "PTG-001", nama = "Budi", jabatan = "Surveyor", noTelepon = "08123")
    )
    val motorId = repository.saveMotor(
      MotorEntity(
        kodeMotor = "MTR-001",
        merk = "Honda",
        tipe = "Vario 160",
        tahun = 2026,
        warna = "Hitam",
        kategori = "Matik",
        hargaOtr = 25_000_000L,
        stok = 3,
      )
    )
    val kreditorId = repository.saveKreditor(
      KreditorEntity(
        nik = "3273011508920004",
        nama = "Andi",
        noTelepon = "085611",
        alamat = "Bandung",
        pekerjaan = "Karyawan",
        penghasilanBulanan = 7_000_000L,
      )
    )

    val pengajuanId = repository.savePengajuan(
      PengajuanKreditEntity(
        nomorPengajuan = "PK-0001",
        kreditorId = kreditorId,
        motorId = motorId,
        petugasId = petugasId,
        hargaOtr = 25_000_000L,
        dp = 5_000_000L,
        tenorBulan = 2,
        bungaFlatPersen = 12.0,
        biayaAdmin = 500_000L,
        biayaAsuransi = 500_000L,
        pokokHutang = 20_000_000L,
        totalBunga = 400_000L,
        angsuranPerBulan = 10_200_000L,
        totalTagihan = 20_400_000L,
        totalBayarPertama = 6_000_000L,
      )
    )

    repository.updateStatusPengajuan(pengajuanId, StatusPengajuan.DISETUJUI)
    val detail1 = repository.observePengajuanById(pengajuanId).first()!!
    repository.catatPembayaran(detail1, JenisTransaksi.DP_AWAL, 6_000_000L, "TDP")
    repository.catatPembayaran(detail1, JenisTransaksi.ANGSURAN, 10_200_000L, "Cicilan 1")
    val detail2 = repository.observePengajuanById(pengajuanId).first()!!
    repository.catatPembayaran(detail2, JenisTransaksi.ANGSURAN, 10_200_000L, "Cicilan 2")

    val finalDetail = repository.observePengajuanById(pengajuanId).first()!!
    assertEquals(StatusPengajuan.LUNAS, finalDetail.statusEnum)
    assertEquals(26_400_000L, repository.totalPendapatan.first())

    val deleteReferenced = repository.deletePetugas(
      PetugasEntity(id = petugasId, kodePetugas = "PTG-001", nama = "Budi", jabatan = "Surveyor", noTelepon = "08123")
    )
    assertTrue(deleteReferenced.isFailure)
  }
}
