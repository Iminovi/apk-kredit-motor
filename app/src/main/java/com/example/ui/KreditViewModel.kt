package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.KreditRepository
import com.example.data.entity.JenisTransaksi
import com.example.data.entity.KreditorEntity
import com.example.data.entity.MotorEntity
import com.example.data.entity.PengajuanKreditEntity
import com.example.data.entity.PengajuanWithRelations
import com.example.data.entity.PetugasEntity
import com.example.data.entity.StatusPengajuan
import com.example.data.entity.TransaksiKeuanganEntity
import com.example.domain.CreditCalculator
import com.example.domain.SimulasiKredit
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KalkulatorUiState(
  val selectedMotorId: Long? = null,
  val hargaOtrText: String = "25000000",
  val dpText: String = "5000000",
  val tenorBulan: Int = 24,
  val bungaFlatText: String = "12.0",
  val biayaAdminText: String = "650000",
  val biayaAsuransiText: String = "850000",
) {
  val simulasi: SimulasiKredit
    get() {
      val harga = hargaOtrText.filter { it.isDigit() }.toLongOrNull() ?: 0L
      val dp = dpText.filter { it.isDigit() }.toLongOrNull() ?: 0L
      val bunga = bungaFlatText.replace(',', '.').toDoubleOrNull() ?: 0.0
      val admin = biayaAdminText.filter { it.isDigit() }.toLongOrNull() ?: 0L
      val asuransi = biayaAsuransiText.filter { it.isDigit() }.toLongOrNull() ?: 0L
      return CreditCalculator.hitungBungaFlat(
        hargaOtr = harga,
        dp = dp,
        tenorBulan = tenorBulan,
        bungaFlatPersenPerTahun = bunga,
        biayaAdmin = admin,
        biayaAsuransi = asuransi,
      )
    }
}

data class PengajuanPrefill(
  val motorId: Long? = null,
  val hargaOtr: Long = 0L,
  val dp: Long = 0L,
  val tenorBulan: Int = 24,
  val bungaFlatPersen: Double = 12.0,
  val biayaAdmin: Long = 650_000L,
  val biayaAsuransi: Long = 850_000L,
)

class KreditViewModel(private val repository: KreditRepository) : ViewModel() {

  val petugasList: StateFlow<List<PetugasEntity>> = repository.allPetugas
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val motorList: StateFlow<List<MotorEntity>> = repository.allMotor
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val kreditorList: StateFlow<List<KreditorEntity>> = repository.allKreditor
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val pengajuanList: StateFlow<List<PengajuanWithRelations>> = repository.allPengajuan
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val transaksiList: StateFlow<List<TransaksiKeuanganEntity>> = repository.allTransaksi
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val totalPendapatan: StateFlow<Long> = repository.totalPendapatan
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

  private val _kalkulatorState = MutableStateFlow(KalkulatorUiState())
  val kalkulatorState: StateFlow<KalkulatorUiState> = _kalkulatorState.asStateFlow()

  private val _pendingPengajuanPrefill = MutableStateFlow<PengajuanPrefill?>(null)
  val pendingPengajuanPrefill: StateFlow<PengajuanPrefill?> = _pendingPengajuanPrefill.asStateFlow()

  private val _snackbarMessages = MutableSharedFlow<String>()
  val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

  fun observePengajuanDetail(id: Long) = repository.observePengajuanById(id)

  fun emitMessage(message: String) {
    viewModelScope.launch { _snackbarMessages.emit(message) }
  }

  // --- Petugas CRUD ---
  fun savePetugas(petugas: PetugasEntity) {
    viewModelScope.launch {
      val isNew = petugas.id == 0L
      repository.savePetugas(petugas)
      _snackbarMessages.emit(if (isNew) "Data petugas berhasil ditambahkan." else "Data petugas berhasil diperbarui.")
    }
  }

  fun deletePetugas(petugas: PetugasEntity) {
    viewModelScope.launch {
      repository.deletePetugas(petugas)
        .onSuccess { _snackbarMessages.emit("Data petugas dihapus.") }
        .onFailure { _snackbarMessages.emit(it.message ?: "Gagal menghapus petugas.") }
    }
  }

  // --- Motor CRUD ---
  fun saveMotor(motor: MotorEntity) {
    viewModelScope.launch {
      val isNew = motor.id == 0L
      repository.saveMotor(motor)
      _snackbarMessages.emit(if (isNew) "Data motor berhasil ditambahkan." else "Data motor berhasil diperbarui.")
    }
  }

  fun deleteMotor(motor: MotorEntity) {
    viewModelScope.launch {
      repository.deleteMotor(motor)
        .onSuccess { _snackbarMessages.emit("Data motor dihapus.") }
        .onFailure { _snackbarMessages.emit(it.message ?: "Gagal menghapus motor.") }
    }
  }

  // --- Kreditor CRUD ---
  fun saveKreditor(kreditor: KreditorEntity) {
    viewModelScope.launch {
      val isNew = kreditor.id == 0L
      repository.saveKreditor(kreditor)
      _snackbarMessages.emit(if (isNew) "Data kreditor berhasil ditambahkan." else "Data kreditor berhasil diperbarui.")
    }
  }

  fun deleteKreditor(kreditor: KreditorEntity) {
    viewModelScope.launch {
      repository.deleteKreditor(kreditor)
        .onSuccess { _snackbarMessages.emit("Data kreditor dihapus.") }
        .onFailure { _snackbarMessages.emit(it.message ?: "Gagal menghapus kreditor.") }
    }
  }

  // --- Pengajuan Kredit CRUD & Status ---
  fun savePengajuan(pengajuan: PengajuanKreditEntity, onSaved: (Long) -> Unit = {}) {
    viewModelScope.launch {
      val isNew = pengajuan.id == 0L
      val id = repository.savePengajuan(pengajuan)
      _snackbarMessages.emit(if (isNew) "Pengajuan kredit berhasil disimpan." else "Pengajuan kredit diperbarui.")
      onSaved(id)
    }
  }

  fun updateStatusPengajuan(pengajuanId: Long, status: StatusPengajuan) {
    viewModelScope.launch {
      repository.updateStatusPengajuan(pengajuanId, status)
      _snackbarMessages.emit("Status pengajuan diubah menjadi ${status.label}.")
    }
  }

  fun deletePengajuan(pengajuan: PengajuanKreditEntity, onDeleted: () -> Unit = {}) {
    viewModelScope.launch {
      repository.deletePengajuan(pengajuan)
      _snackbarMessages.emit("Data pengajuan kredit dihapus.")
      onDeleted()
    }
  }

  fun catatPembayaran(
    detail: PengajuanWithRelations,
    jenis: JenisTransaksi,
    nominal: Long,
    keterangan: String,
  ) {
    viewModelScope.launch {
      repository.catatPembayaran(detail, jenis, nominal, keterangan)
        .onSuccess { _snackbarMessages.emit("Pembayaran ${jenis.label} berhasil dicatat.") }
        .onFailure { _snackbarMessages.emit(it.message ?: "Gagal mencatat pembayaran.") }
    }
  }

  fun deleteTransaksi(transaksi: TransaksiKeuanganEntity) {
    viewModelScope.launch {
      repository.deleteTransaksi(transaksi)
      _snackbarMessages.emit("Transaksi pembayaran dihapus dari laporan.")
    }
  }

  // --- Kalkulator ---
  fun pilihMotorDiKalkulator(motor: MotorEntity?) {
    if (motor == null) {
      _kalkulatorState.update { it.copy(selectedMotorId = null) }
    } else {
      val suggestedDp = (motor.hargaOtr * 0.2).toLong()
      _kalkulatorState.update {
        it.copy(
          selectedMotorId = motor.id,
          hargaOtrText = motor.hargaOtr.toString(),
          dpText = suggestedDp.toString(),
        )
      }
    }
  }

  fun updateKalkulatorInputs(
    hargaOtrText: String? = null,
    dpText: String? = null,
    tenorBulan: Int? = null,
    bungaFlatText: String? = null,
    biayaAdminText: String? = null,
    biayaAsuransiText: String? = null,
  ) {
    _kalkulatorState.update { current ->
      current.copy(
        hargaOtrText = hargaOtrText ?: current.hargaOtrText,
        dpText = dpText ?: current.dpText,
        tenorBulan = tenorBulan ?: current.tenorBulan,
        bungaFlatText = bungaFlatText ?: current.bungaFlatText,
        biayaAdminText = biayaAdminText ?: current.biayaAdminText,
        biayaAsuransiText = biayaAsuransiText ?: current.biayaAsuransiText,
      )
    }
  }

  fun siapkanPengajuanDariKalkulator() {
    val state = _kalkulatorState.value
    val sim = state.simulasi
    _pendingPengajuanPrefill.value = PengajuanPrefill(
      motorId = state.selectedMotorId,
      hargaOtr = sim.hargaOtr,
      dp = sim.dp,
      tenorBulan = sim.tenorBulan,
      bungaFlatPersen = sim.bungaFlatPersenPerTahun,
      biayaAdmin = sim.biayaAdmin,
      biayaAsuransi = sim.biayaAsuransi,
    )
  }

  fun consumePengajuanPrefill(): PengajuanPrefill? {
    val value = _pendingPengajuanPrefill.value
    _pendingPengajuanPrefill.value = null
    return value
  }

  fun muatDataContoh() {
    viewModelScope.launch {
      repository.muatDataContoh()
      _snackbarMessages.emit("Data contoh petugas, motor, kreditor, dan pengajuan dimuat.")
    }
  }

  class Factory(private val repository: KreditRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(KreditViewModel::class.java)) {
        return KreditViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
