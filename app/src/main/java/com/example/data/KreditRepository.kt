package com.example.data

import androidx.room.withTransaction
import com.example.data.entity.JenisTransaksi
import com.example.data.entity.KreditorEntity
import com.example.data.entity.MotorEntity
import com.example.data.entity.PengajuanKreditEntity
import com.example.data.entity.PengajuanWithRelations
import com.example.data.entity.PetugasEntity
import com.example.data.entity.StatusPengajuan
import com.example.data.entity.TransaksiKeuanganEntity
import com.example.domain.CreditCalculator
import kotlinx.coroutines.flow.Flow

class KreditRepository(private val db: AppDatabase) {
  private val petugasDao = db.petugasDao()
  private val motorDao = db.motorDao()
  private val kreditorDao = db.kreditorDao()
  private val pengajuanDao = db.pengajuanDao()
  private val transaksiDao = db.transaksiDao()

  val allPetugas: Flow<List<PetugasEntity>> = petugasDao.getAllPetugas()
  val allMotor: Flow<List<MotorEntity>> = motorDao.getAllMotor()
  val allKreditor: Flow<List<KreditorEntity>> = kreditorDao.getAllKreditor()
  val allPengajuan: Flow<List<PengajuanWithRelations>> = pengajuanDao.getAllPengajuanWithRelations()
  val allTransaksi: Flow<List<TransaksiKeuanganEntity>> = transaksiDao.getAllTransaksi()
  val totalPendapatan: Flow<Long> = transaksiDao.getTotalPendapatan()

  fun observePengajuanById(id: Long): Flow<PengajuanWithRelations?> =
    pengajuanDao.getPengajuanWithRelationsById(id)

  suspend fun savePetugas(petugas: PetugasEntity): Long {
    return if (petugas.id == 0L) {
      petugasDao.insert(petugas)
    } else {
      petugasDao.update(petugas)
      petugas.id
    }
  }

  suspend fun deletePetugas(petugas: PetugasEntity): Result<Unit> {
    val refCount = petugasDao.countReferencedPengajuan(petugas.id)
    if (refCount > 0) {
      return Result.failure(
        IllegalStateException("Tidak dapat menghapus petugas karena terhubung dengan $refCount pengajuan kredit.")
      )
    }
    petugasDao.delete(petugas)
    return Result.success(Unit)
  }

  suspend fun saveMotor(motor: MotorEntity): Long {
    return if (motor.id == 0L) {
      motorDao.insert(motor)
    } else {
      motorDao.update(motor)
      motor.id
    }
  }

  suspend fun deleteMotor(motor: MotorEntity): Result<Unit> {
    val refCount = motorDao.countReferencedPengajuan(motor.id)
    if (refCount > 0) {
      return Result.failure(
        IllegalStateException("Tidak dapat menghapus motor karena terhubung dengan $refCount pengajuan kredit.")
      )
    }
    motorDao.delete(motor)
    return Result.success(Unit)
  }

  suspend fun saveKreditor(kreditor: KreditorEntity): Long {
    return if (kreditor.id == 0L) {
      kreditorDao.insert(kreditor)
    } else {
      kreditorDao.update(kreditor)
      kreditor.id
    }
  }

  suspend fun deleteKreditor(kreditor: KreditorEntity): Result<Unit> {
    val refCount = kreditorDao.countReferencedPengajuan(kreditor.id)
    if (refCount > 0) {
      return Result.failure(
        IllegalStateException("Tidak dapat menghapus kreditor karena terhubung dengan $refCount pengajuan kredit.")
      )
    }
    kreditorDao.delete(kreditor)
    return Result.success(Unit)
  }

  suspend fun savePengajuan(pengajuan: PengajuanKreditEntity): Long {
    return if (pengajuan.id == 0L) {
      pengajuanDao.insert(pengajuan)
    } else {
      pengajuanDao.update(pengajuan)
      pengajuan.id
    }
  }

  suspend fun updateStatusPengajuan(pengajuanId: Long, status: StatusPengajuan) {
    pengajuanDao.updateStatus(pengajuanId, status.name)
  }

  suspend fun deletePengajuan(pengajuan: PengajuanKreditEntity) {
    pengajuanDao.delete(pengajuan)
  }

  suspend fun catatPembayaran(
    detail: PengajuanWithRelations,
    jenis: JenisTransaksi,
    nominal: Long,
    keterangan: String,
  ): Result<Unit> {
    if (nominal <= 0L) {
      return Result.failure(IllegalArgumentException("Nominal pembayaran harus lebih dari Rp 0."))
    }
    db.withTransaction {
      val existingInstallments = transaksiDao.countByPengajuanAndJenis(
        detail.pengajuan.id,
        JenisTransaksi.ANGSURAN.name,
      )
      val angsuranKe = if (jenis == JenisTransaksi.ANGSURAN) existingInstallments + 1 else 0
      val namaKreditor = detail.kreditor?.nama ?: "Kreditor"
      val namaMotor = detail.motor?.let { "${it.merk} ${it.tipe}" } ?: "Unit Motor"

      transaksiDao.insert(
        TransaksiKeuanganEntity(
          pengajuanId = detail.pengajuan.id,
          nomorPengajuan = detail.pengajuan.nomorPengajuan,
          namaKreditor = namaKreditor,
          namaMotor = namaMotor,
          jenis = jenis.name,
          angsuranKe = angsuranKe,
          nominal = nominal,
          keterangan = keterangan.ifBlank {
            if (jenis == JenisTransaksi.DP_AWAL) {
              "Pelunasan TDP (DP + Admin + Asuransi)"
            } else {
              "Pembayaran Angsuran ke-$angsuranKe"
            }
          },
        )
      )

      if (jenis == JenisTransaksi.ANGSURAN && angsuranKe >= detail.pengajuan.tenorBulan) {
        pengajuanDao.updateStatus(detail.pengajuan.id, StatusPengajuan.LUNAS.name)
      }
    }
    return Result.success(Unit)
  }

  suspend fun deleteTransaksi(transaksi: TransaksiKeuanganEntity) {
    db.withTransaction {
      transaksiDao.delete(transaksi)
      val pengajuan = pengajuanDao.getById(transaksi.pengajuanId)
      if (pengajuan != null && pengajuan.status == StatusPengajuan.LUNAS.name) {
        val remaining = transaksiDao.countByPengajuanAndJenis(
          pengajuan.id,
          JenisTransaksi.ANGSURAN.name,
        )
        if (remaining < pengajuan.tenorBulan) {
          pengajuanDao.updateStatus(pengajuan.id, StatusPengajuan.DISETUJUI.name)
        }
      }
    }
  }

  suspend fun muatDataContoh() {
    db.withTransaction {
      val now = System.currentTimeMillis()
      val petugas1Id = if (petugasDao.countAll() == 0) {
        petugasDao.insert(
          PetugasEntity(
            kodePetugas = "PTG-001",
            nama = "Budi Santoso",
            jabatan = "Surveyor Lapangan",
            noTelepon = "081234567890",
            createdAt = now - 86_400_000L * 5,
          )
        )
      } else null

      if (petugasDao.countAll() <= 1) {
        petugasDao.insert(
          PetugasEntity(
            kodePetugas = "PTG-002",
            nama = "Rina Wijaya",
            jabatan = "Admin Kredit",
            noTelepon = "081398765432",
            createdAt = now - 86_400_000L * 4,
          )
        )
      }

      val motor1Id = if (motorDao.countAll() == 0) {
        motorDao.insert(
          MotorEntity(
            kodeMotor = "MTR-001",
            merk = "Honda",
            tipe = "Vario 160 ABS",
            tahun = 2026,
            warna = "Hitam Matte",
            kategori = "Matik",
            hargaOtr = 29_800_000L,
            stok = 6,
            createdAt = now - 86_400_000L * 4,
          )
        )
      } else null

      val motor2Id = if (motorDao.countAll() <= 1) {
        motorDao.insert(
          MotorEntity(
            kodeMotor = "MTR-002",
            merk = "Yamaha",
            tipe = "NMAX Turbo",
            tahun = 2026,
            warna = "Biru Navy",
            kategori = "Matik",
            hargaOtr = 37_750_000L,
            stok = 4,
            createdAt = now - 86_400_000L * 3,
          )
        )
      } else null

      if (motorDao.countAll() <= 2) {
        motorDao.insert(
          MotorEntity(
            kodeMotor = "MTR-003",
            merk = "Honda",
            tipe = "Beat Street",
            tahun = 2026,
            warna = "Perak Metalik",
            kategori = "Matik",
            hargaOtr = 19_400_000L,
            stok = 9,
            createdAt = now - 86_400_000L * 2,
          )
        )
      }

      val kreditor1Id = if (kreditorDao.countAll() == 0) {
        kreditorDao.insert(
          KreditorEntity(
            nik = "3273011508920004",
            nama = "Andi Pratama",
            noTelepon = "085611223344",
            alamat = "Jl. Merdeka No. 45, Bandung",
            pekerjaan = "Karyawan Swasta",
            penghasilanBulanan = 7_500_000L,
            createdAt = now - 86_400_000L * 3,
          )
        )
      } else null

      val kreditor2Id = if (kreditorDao.countAll() <= 1) {
        kreditorDao.insert(
          KreditorEntity(
            nik = "3273022104950009",
            nama = "Siti Rahmawati",
            noTelepon = "087855667788",
            alamat = "Jl. Diponegoro No. 18, Bandung",
            pekerjaan = "Wiraswasta",
            penghasilanBulanan = 9_200_000L,
            createdAt = now - 86_400_000L * 2,
          )
        )
      } else null

      if (petugas1Id != null && motor1Id != null && kreditor1Id != null) {
        val sim1 = CreditCalculator.hitungBungaFlat(
          hargaOtr = 29_800_000L,
          dp = 5_000_000L,
          tenorBulan = 24,
          bungaFlatPersenPerTahun = 12.0,
          biayaAdmin = 650_000L,
          biayaAsuransi = 850_000L,
        )
        val p1Id = pengajuanDao.insert(
          PengajuanKreditEntity(
            nomorPengajuan = "PK-202612-001",
            kreditorId = kreditor1Id,
            motorId = motor1Id,
            petugasId = petugas1Id,
            hargaOtr = sim1.hargaOtr,
            dp = sim1.dp,
            tenorBulan = sim1.tenorBulan,
            bungaFlatPersen = sim1.bungaFlatPersenPerTahun,
            biayaAdmin = sim1.biayaAdmin,
            biayaAsuransi = sim1.biayaAsuransi,
            pokokHutang = sim1.pokokHutang,
            totalBunga = sim1.totalBunga,
            angsuranPerBulan = sim1.angsuranPerBulan,
            totalTagihan = sim1.totalPinjamanDanBunga,
            totalBayarPertama = sim1.totalBayarPertama,
            status = StatusPengajuan.DISETUJUI.name,
            catatan = "Dokumen KTP & slip gaji terverifikasi",
            tanggalPengajuan = now - 86_400_000L * 2,
          )
        )
        transaksiDao.insert(
          TransaksiKeuanganEntity(
            pengajuanId = p1Id,
            nomorPengajuan = "PK-202612-001",
            namaKreditor = "Andi Pratama",
            namaMotor = "Honda Vario 160 ABS",
            jenis = JenisTransaksi.DP_AWAL.name,
            angsuranKe = 0,
            nominal = sim1.totalBayarPertama,
            tanggalTransaksi = now - 86_400_000L * 2,
            keterangan = "Pelunasan TDP (DP + Admin + Asuransi)",
          )
        )
        transaksiDao.insert(
          TransaksiKeuanganEntity(
            pengajuanId = p1Id,
            nomorPengajuan = "PK-202612-001",
            namaKreditor = "Andi Pratama",
            namaMotor = "Honda Vario 160 ABS",
            jenis = JenisTransaksi.ANGSURAN.name,
            angsuranKe = 1,
            nominal = sim1.angsuranPerBulan,
            tanggalTransaksi = now - 86_400_000L,
            keterangan = "Pembayaran Angsuran ke-1",
          )
        )
      }

      if (petugas1Id != null && motor2Id != null && kreditor2Id != null) {
        val sim2 = CreditCalculator.hitungBungaFlat(
          hargaOtr = 37_750_000L,
          dp = 7_500_000L,
          tenorBulan = 36,
          bungaFlatPersenPerTahun = 11.5,
          biayaAdmin = 750_000L,
          biayaAsuransi = 1_100_000L,
        )
        pengajuanDao.insert(
          PengajuanKreditEntity(
            nomorPengajuan = "PK-202612-002",
            kreditorId = kreditor2Id,
            motorId = motor2Id,
            petugasId = petugas1Id,
            hargaOtr = sim2.hargaOtr,
            dp = sim2.dp,
            tenorBulan = sim2.tenorBulan,
            bungaFlatPersen = sim2.bungaFlatPersenPerTahun,
            biayaAdmin = sim2.biayaAdmin,
            biayaAsuransi = sim2.biayaAsuransi,
            pokokHutang = sim2.pokokHutang,
            totalBunga = sim2.totalBunga,
            angsuranPerBulan = sim2.angsuranPerBulan,
            totalTagihan = sim2.totalPinjamanDanBunga,
            totalBayarPertama = sim2.totalBayarPertama,
            status = StatusPengajuan.MENUNGGU.name,
            catatan = "Menunggu jadwal survei rumah",
            tanggalPengajuan = now - 3_600_000L * 4,
          )
        )
      }
    }
  }
}
