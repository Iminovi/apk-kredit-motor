package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entity.KreditorEntity
import com.example.data.entity.MotorEntity
import com.example.data.entity.PengajuanKreditEntity
import com.example.data.entity.PengajuanWithRelations
import com.example.data.entity.PetugasEntity
import com.example.data.entity.StatusPengajuan
import com.example.domain.CreditCalculator
import com.example.domain.Formatters
import com.example.ui.PengajuanPrefill
import com.example.ui.components.DetailInfoRow
import com.example.ui.components.EmptyDataState
import com.example.ui.components.FintechCard
import com.example.ui.components.KreditTopBar
import com.example.ui.components.MonoNominalText
import com.example.ui.components.NumericOutlinedField
import com.example.ui.components.SearchInputBar
import com.example.ui.components.StatusBadge

@Composable
fun PengajuanScreen(
  pengajuanList: List<PengajuanWithRelations>,
  kreditorList: List<KreditorEntity>,
  motorList: List<MotorEntity>,
  petugasList: List<PetugasEntity>,
  prefill: PengajuanPrefill?,
  onConsumePrefill: () -> Unit,
  onSavePengajuan: (PengajuanKreditEntity) -> Unit,
  onOpenDetail: (Long) -> Unit,
  onMuatDataContoh: () -> Unit,
  onBack: (() -> Unit)? = null,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedStatusFilter by remember { mutableStateOf<StatusPengajuan?>(null) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var activePrefill by remember { mutableStateOf<PengajuanPrefill?>(null) }

  LaunchedEffect(prefill) {
    if (prefill != null) {
      activePrefill = prefill
      onConsumePrefill()
      showCreateDialog = true
    }
  }

  val filtered = remember(pengajuanList, searchQuery, selectedStatusFilter) {
    val q = searchQuery.trim().lowercase()
    pengajuanList.filter { item ->
      val matchesStatus = selectedStatusFilter == null || item.statusEnum == selectedStatusFilter
      val matchesQuery = q.isEmpty() ||
        item.pengajuan.nomorPengajuan.lowercase().contains(q) ||
        (item.kreditor?.nama?.lowercase()?.contains(q) == true) ||
        (item.motor?.let { "${it.merk} ${it.tipe}".lowercase().contains(q) } == true) ||
        (item.petugas?.nama?.lowercase()?.contains(q) == true)
      matchesStatus && matchesQuery
    }
  }

  val masterDataReady = kreditorList.isNotEmpty() && motorList.isNotEmpty() && petugasList.isNotEmpty()

  Scaffold(
    topBar = {
      if (onBack != null) {
        KreditTopBar(title = "Data Pengajuan Kredit", onBack = onBack)
      }
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          activePrefill = null
          showCreateDialog = true
        },
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = Color.White,
        modifier = Modifier.testTag("fab_tambah_pengajuan"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Buat Pengajuan Kredit")
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 860.dp)
          .fillMaxSize()
          .padding(horizontal = 16.dp),
      ) {
        Spacer(modifier = Modifier.height(if (onBack == null) 12.dp else 4.dp))
        SearchInputBar(
          query = searchQuery,
          onQueryChange = { searchQuery = it },
          placeholder = "Cari nomor pengajuan, kreditor, motor, atau petugas...",
          testTag = "search_pengajuan",
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedStatusFilter == null,
            onClick = { selectedStatusFilter = null },
            label = { Text("Semua (${pengajuanList.size})") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = Color.White,
            ),
          )
          StatusPengajuan.entries.forEach { status ->
            val count = pengajuanList.count { it.statusEnum == status }
            FilterChip(
              selected = selectedStatusFilter == status,
              onClick = {
                selectedStatusFilter = if (selectedStatusFilter == status) null else status
              },
              label = { Text("${status.label} ($count)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = Color.White,
              ),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
          EmptyDataState(
            icon = Icons.Rounded.Assignment,
            title = if (pengajuanList.isEmpty()) "Belum Ada Pengajuan Kredit" else "Pengajuan Tidak Ditemukan",
            description = if (pengajuanList.isEmpty()) {
              "Buat berkas pengajuan kredit baru dengan memilih kreditor, unit motor, dan petugas penanggung jawab."
            } else {
              "Ubah filter status atau kata kunci pencarian."
            },
            primaryActionLabel = "Buat Pengajuan",
            onPrimaryAction = {
              activePrefill = null
              showCreateDialog = true
            },
            secondaryActionLabel = if (pengajuanList.isEmpty() && !masterDataReady) "Muat Data Contoh" else null,
            onSecondaryAction = if (pengajuanList.isEmpty() && !masterDataReady) onMuatDataContoh else null,
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(filtered, key = { it.pengajuan.id }) { item ->
              PengajuanListCard(
                item = item,
                onClick = { onOpenDetail(item.pengajuan.id) },
              )
            }
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    if (!masterDataReady) {
      AlertDialog(
        onDismissRequest = { showCreateDialog = false },
        title = { Text("Data Master Belum Lengkap") },
        text = {
          val missing = buildList {
            if (kreditorList.isEmpty()) add("Data Kreditor")
            if (motorList.isEmpty()) add("Data Motor")
            if (petugasList.isEmpty()) add("Data Petugas")
          }.joinToString(", ")
          Text(
            "Untuk membuat pengajuan kredit, pastikan Anda memiliki minimal 1 data pada: $missing. Anda dapat menambahkannya lewat menu Beranda atau memuat data contoh sekaligus."
          )
        },
        confirmButton = {
          Button(
            onClick = {
              onMuatDataContoh()
              showCreateDialog = false
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
          ) {
            Text("Muat Data Contoh")
          }
        },
        dismissButton = {
          TextButton(onClick = { showCreateDialog = false }) { Text("Tutup") }
        },
      )
    } else {
      PengajuanFormDialog(
        kreditorList = kreditorList,
        motorList = motorList,
        petugasList = petugasList,
        nextNumber = pengajuanList.size + 1,
        prefill = activePrefill,
        onDismiss = { showCreateDialog = false },
        onSave = { entity ->
          onSavePengajuan(entity)
          showCreateDialog = false
        },
      )
    }
  }
}

@Composable
private fun PengajuanListCard(
  item: PengajuanWithRelations,
  onClick: () -> Unit,
) {
  FintechCard(
    onClick = onClick,
    modifier = Modifier.testTag("pengajuan_list_card_${item.pengajuan.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = item.pengajuan.nomorPengajuan,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        StatusBadge(status = item.statusEnum)
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = item.kreditor?.nama ?: "Kreditor",
          style = MaterialTheme.typography.titleMedium,
        )
        Text(
          text = "${item.motor?.let { "${it.merk} ${it.tipe}" } ?: "Unit Motor"} • Petugas: ${item.petugas?.nama ?: "-"}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Cicilan / Bulan",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          MonoNominalText(
            text = Formatters.formatRupiah(item.pengajuan.angsuranPerBulan),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "Progres Angsuran",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${item.jumlahAngsuranTerbayar} / ${item.pengajuan.tenorBulan} bln",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PengajuanFormDialog(
  kreditorList: List<KreditorEntity>,
  motorList: List<MotorEntity>,
  petugasList: List<PetugasEntity>,
  nextNumber: Int,
  prefill: PengajuanPrefill?,
  onDismiss: () -> Unit,
  onSave: (PengajuanKreditEntity) -> Unit,
) {
  var selectedKreditor by remember { mutableStateOf(kreditorList.first()) }
  var selectedMotor by remember {
    mutableStateOf(
      prefill?.motorId?.let { id -> motorList.find { it.id == id } } ?: motorList.first()
    )
  }
  var selectedPetugas by remember { mutableStateOf(petugasList.first()) }

  var dpText by remember {
    mutableStateOf(
      (prefill?.dp?.takeIf { it > 0L } ?: (selectedMotor.hargaOtr * 20L / 100L)).toString()
    )
  }
  var tenorBulan by remember { mutableIntStateOf(prefill?.tenorBulan ?: 24) }
  var bungaText by remember { mutableStateOf((prefill?.bungaFlatPersen ?: 12.0).toString()) }
  var adminText by remember { mutableStateOf((prefill?.biayaAdmin ?: 650_000L).toString()) }
  var asuransiText by remember { mutableStateOf((prefill?.biayaAsuransi ?: 850_000L).toString()) }
  var catatan by remember { mutableStateOf("") }

  var kreditorExpanded by remember { mutableStateOf(false) }
  var motorExpanded by remember { mutableStateOf(false) }
  var petugasExpanded by remember { mutableStateOf(false) }
  var tenorExpanded by remember { mutableStateOf(false) }
  var showError by remember { mutableStateOf(false) }

  val hargaOtr = prefill?.hargaOtr?.takeIf { it > 0L && prefill.motorId == null } ?: selectedMotor.hargaOtr
  val dpVal = dpText.toLongOrNull() ?: 0L
  val bungaVal = bungaText.replace(',', '.').toDoubleOrNull() ?: 0.0
  val adminVal = adminText.toLongOrNull() ?: 0L
  val asuransiVal = asuransiText.toLongOrNull() ?: 0L

  val simulasi = CreditCalculator.hitungBungaFlat(
    hargaOtr = hargaOtr,
    dp = dpVal,
    tenorBulan = tenorBulan,
    bungaFlatPersenPerTahun = bungaVal,
    biayaAdmin = adminVal,
    biayaAsuransi = asuransiVal,
  )

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Buat Pengajuan Kredit", style = MaterialTheme.typography.titleLarge)
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ExposedDropdownMenuBox(
          expanded = kreditorExpanded,
          onExpandedChange = { kreditorExpanded = !kreditorExpanded },
        ) {
          OutlinedTextField(
            value = "${selectedKreditor.nama} (${selectedKreditor.nik})",
            onValueChange = {},
            readOnly = true,
            label = { Text("Kreditor") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = kreditorExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = kreditorExpanded,
            onDismissRequest = { kreditorExpanded = false },
          ) {
            kreditorList.forEach { k ->
              DropdownMenuItem(
                text = { Text("${k.nama} — ${k.pekerjaan}") },
                onClick = {
                  selectedKreditor = k
                  kreditorExpanded = false
                },
              )
            }
          }
        }

        ExposedDropdownMenuBox(
          expanded = motorExpanded,
          onExpandedChange = { motorExpanded = !motorExpanded },
        ) {
          OutlinedTextField(
            value = "${selectedMotor.merk} ${selectedMotor.tipe} (${Formatters.formatRupiah(selectedMotor.hargaOtr)})",
            onValueChange = {},
            readOnly = true,
            label = { Text("Unit Motor") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = motorExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = motorExpanded,
            onDismissRequest = { motorExpanded = false },
          ) {
            motorList.forEach { m ->
              DropdownMenuItem(
                text = { Text("${m.merk} ${m.tipe} — ${Formatters.formatRupiah(m.hargaOtr)}") },
                onClick = {
                  selectedMotor = m
                  dpText = (m.hargaOtr * 20L / 100L).toString()
                  motorExpanded = false
                },
              )
            }
          }
        }

        ExposedDropdownMenuBox(
          expanded = petugasExpanded,
          onExpandedChange = { petugasExpanded = !petugasExpanded },
        ) {
          OutlinedTextField(
            value = "${selectedPetugas.nama} (${selectedPetugas.jabatan})",
            onValueChange = {},
            readOnly = true,
            label = { Text("Petugas Penanggung Jawab") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = petugasExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = petugasExpanded,
            onDismissRequest = { petugasExpanded = false },
          ) {
            petugasList.forEach { p ->
              DropdownMenuItem(
                text = { Text("${p.nama} — ${p.jabatan}") },
                onClick = {
                  selectedPetugas = p
                  petugasExpanded = false
                },
              )
            }
          }
        }

        NumericOutlinedField(
          value = dpText,
          onValueChange = { dpText = it },
          label = "Uang Muka (DP)",
          supportingText = Formatters.formatRupiah(dpVal),
          isError = showError && (dpVal <= 0L || dpVal >= hargaOtr),
          testTag = "input_pengajuan_dp",
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ExposedDropdownMenuBox(
            expanded = tenorExpanded,
            onExpandedChange = { tenorExpanded = !tenorExpanded },
            modifier = Modifier.weight(1f),
          ) {
            OutlinedTextField(
              value = "$tenorBulan Bulan",
              onValueChange = {},
              readOnly = true,
              label = { Text("Tenor") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tenorExpanded) },
              modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            )
            ExposedDropdownMenu(
              expanded = tenorExpanded,
              onDismissRequest = { tenorExpanded = false },
            ) {
              listOf(12, 18, 24, 30, 36).forEach { t ->
                DropdownMenuItem(
                  text = { Text("$t Bulan") },
                  onClick = {
                    tenorBulan = t
                    tenorExpanded = false
                  },
                )
              }
            }
          }

          NumericOutlinedField(
            value = bungaText,
            onValueChange = { bungaText = it },
            label = "Bunga/Thn",
            prefixText = null,
            suffixText = "%",
            isDecimal = true,
            modifier = Modifier.weight(1f),
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          NumericOutlinedField(
            value = adminText,
            onValueChange = { adminText = it },
            label = "Biaya Admin",
            modifier = Modifier.weight(1f),
          )
          NumericOutlinedField(
            value = asuransiText,
            onValueChange = { asuransiText = it },
            label = "Asuransi",
            modifier = Modifier.weight(1f),
          )
        }

        OutlinedTextField(
          value = catatan,
          onValueChange = { catatan = it },
          label = { Text("Catatan Survei (Opsional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
          ) {
            DetailInfoRow("TDP (DP + Admin + Asuransi)", Formatters.formatRupiah(simulasi.totalBayarPertama), isMonospace = true)
            DetailInfoRow(
              "Angsuran / Bulan",
              Formatters.formatRupiah(simulasi.angsuranPerBulan),
              isMonospace = true,
              valueColor = MaterialTheme.colorScheme.secondary,
            )
          }
        }

        if (showError && (dpVal <= 0L || dpVal >= hargaOtr)) {
          Text(
            text = "DP harus lebih dari Rp 0 dan lebih kecil dari Harga OTR motor.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (dpVal <= 0L || dpVal >= hargaOtr) {
            showError = true
          } else {
            val nomor = "PK-${nextNumber.toString().padStart(4, '0')}"
            onSave(
              PengajuanKreditEntity(
                nomorPengajuan = nomor,
                kreditorId = selectedKreditor.id,
                motorId = selectedMotor.id,
                petugasId = selectedPetugas.id,
                hargaOtr = simulasi.hargaOtr,
                dp = simulasi.dp,
                tenorBulan = simulasi.tenorBulan,
                bungaFlatPersen = simulasi.bungaFlatPersenPerTahun,
                biayaAdmin = simulasi.biayaAdmin,
                biayaAsuransi = simulasi.biayaAsuransi,
                pokokHutang = simulasi.pokokHutang,
                totalBunga = simulasi.totalBunga,
                angsuranPerBulan = simulasi.angsuranPerBulan,
                totalTagihan = simulasi.totalPinjamanDanBunga,
                totalBayarPertama = simulasi.totalBayarPertama,
                status = StatusPengajuan.MENUNGGU.name,
                catatan = catatan.trim(),
              )
            )
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
        modifier = Modifier.testTag("save_pengajuan_button"),
      ) {
        Text("Simpan Pengajuan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
