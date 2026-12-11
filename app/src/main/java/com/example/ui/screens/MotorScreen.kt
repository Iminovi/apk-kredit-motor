package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.entity.MotorEntity
import com.example.domain.Formatters
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyDataState
import com.example.ui.components.FintechCard
import com.example.ui.components.KreditTopBar
import com.example.ui.components.MonoNominalText
import com.example.ui.components.NumericOutlinedField
import com.example.ui.components.SearchInputBar

@Composable
fun MotorScreen(
  motorList: List<MotorEntity>,
  onSaveMotor: (MotorEntity) -> Unit,
  onDeleteMotor: (MotorEntity) -> Unit,
  onMuatDataContoh: () -> Unit,
  onBack: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var editingMotor by remember { mutableStateOf<MotorEntity?>(null) }
  var showFormDialog by remember { mutableStateOf(false) }
  var deletingMotor by remember { mutableStateOf<MotorEntity?>(null) }

  val filtered = remember(motorList, searchQuery) {
    val q = searchQuery.trim().lowercase()
    if (q.isEmpty()) motorList
    else motorList.filter {
      it.merk.lowercase().contains(q) ||
        it.tipe.lowercase().contains(q) ||
        it.kodeMotor.lowercase().contains(q) ||
        it.kategori.lowercase().contains(q)
    }
  }

  Scaffold(
    topBar = {
      KreditTopBar(title = "Data Motor", onBack = onBack)
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingMotor = null
          showFormDialog = true
        },
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = Color.White,
        modifier = Modifier.testTag("fab_tambah_motor"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Tambah Motor")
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
          .widthIn(max = 840.dp)
          .fillMaxSize()
          .padding(horizontal = 16.dp),
      ) {
        SearchInputBar(
          query = searchQuery,
          onQueryChange = { searchQuery = it },
          placeholder = "Cari merk, tipe, kode, atau kategori motor...",
          testTag = "search_motor",
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
          EmptyDataState(
            icon = Icons.Rounded.TwoWheeler,
            title = if (motorList.isEmpty()) "Belum Ada Data Motor" else "Motor Tidak Ditemukan",
            description = if (motorList.isEmpty()) {
              "Tambahkan katalog sepeda motor lengkap dengan harga OTR dan stok unit."
            } else {
              "Coba kata kunci pencarian lain."
            },
            primaryActionLabel = "Tambah Motor",
            onPrimaryAction = {
              editingMotor = null
              showFormDialog = true
            },
            secondaryActionLabel = if (motorList.isEmpty()) "Muat Data Contoh" else null,
            onSecondaryAction = if (motorList.isEmpty()) onMuatDataContoh else null,
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(filtered, key = { it.id }) { motor ->
              MotorItemCard(
                motor = motor,
                onEdit = {
                  editingMotor = motor
                  showFormDialog = true
                },
                onDelete = { deletingMotor = motor },
              )
            }
          }
        }
      }
    }
  }

  if (showFormDialog) {
    MotorFormDialog(
      initial = editingMotor,
      nextIndex = motorList.size + 1,
      onDismiss = { showFormDialog = false },
      onSave = { entity ->
        onSaveMotor(entity)
        showFormDialog = false
      },
    )
  }

  deletingMotor?.let { target ->
    ConfirmDeleteDialog(
      title = "Hapus Data Motor?",
      message = "Yakin ingin menghapus ${target.merk} ${target.tipe} (${target.kodeMotor})?",
      onConfirm = {
        onDeleteMotor(target)
        deletingMotor = null
      },
      onDismiss = { deletingMotor = null },
    )
  }
}

@Composable
private fun MotorItemCard(
  motor: MotorEntity,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  FintechCard(modifier = Modifier.testTag("motor_card_${motor.id}")) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.TwoWheeler,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "${motor.merk} ${motor.tipe}",
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = motor.kodeMotor,
              style = MaterialTheme.typography.labelSmall,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          Text(
            text = "${motor.kategori} • ${motor.tahun} • ${motor.warna}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          MonoNominalText(
            text = Formatters.formatRupiah(motor.hargaOtr),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Stok: ${motor.stok}",
            style = MaterialTheme.typography.labelMedium,
            color = if (motor.stok > 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      IconButton(
        onClick = onEdit,
        modifier = Modifier.testTag("edit_motor_${motor.id}"),
      ) {
        Icon(Icons.Rounded.Edit, contentDescription = "Ubah Motor")
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_motor_${motor.id}"),
      ) {
        Icon(
          Icons.Rounded.DeleteOutline,
          contentDescription = "Hapus Motor",
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MotorFormDialog(
  initial: MotorEntity?,
  nextIndex: Int,
  onDismiss: () -> Unit,
  onSave: (MotorEntity) -> Unit,
) {
  var kode by remember {
    mutableStateOf(initial?.kodeMotor ?: "MTR-${nextIndex.toString().padStart(3, '0')}")
  }
  var merk by remember { mutableStateOf(initial?.merk ?: "Honda") }
  var tipe by remember { mutableStateOf(initial?.tipe ?: "") }
  var tahun by remember { mutableStateOf((initial?.tahun ?: 2026).toString()) }
  var warna by remember { mutableStateOf(initial?.warna ?: "") }
  var kategori by remember { mutableStateOf(initial?.kategori ?: "Matik") }
  var hargaOtr by remember { mutableStateOf(initial?.hargaOtr?.toString() ?: "") }
  var stok by remember { mutableStateOf((initial?.stok ?: 5).toString()) }
  var kategoriExpanded by remember { mutableStateOf(false) }
  var showError by remember { mutableStateOf(false) }

  val kategoriOptions = listOf("Matik", "Bebek", "Sport", "Listrik")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (initial == null) "Tambah Data Motor" else "Ubah Data Motor",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = kode,
            onValueChange = { kode = it },
            label = { Text("Kode") },
            singleLine = true,
            isError = showError && kode.isBlank(),
            modifier = Modifier
              .weight(1f)
              .testTag("input_motor_kode"),
          )
          OutlinedTextField(
            value = merk,
            onValueChange = { merk = it },
            label = { Text("Merk") },
            singleLine = true,
            isError = showError && merk.isBlank(),
            modifier = Modifier
              .weight(1f)
              .testTag("input_motor_merk"),
          )
        }
        OutlinedTextField(
          value = tipe,
          onValueChange = { tipe = it },
          label = { Text("Tipe / Model Motor") },
          placeholder = { Text("Contoh: Vario 160 ABS") },
          singleLine = true,
          isError = showError && tipe.isBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_motor_tipe"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ExposedDropdownMenuBox(
            expanded = kategoriExpanded,
            onExpandedChange = { kategoriExpanded = !kategoriExpanded },
            modifier = Modifier.weight(1f),
          ) {
            OutlinedTextField(
              value = kategori,
              onValueChange = {},
              readOnly = true,
              label = { Text("Kategori") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = kategoriExpanded) },
              modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            )
            ExposedDropdownMenu(
              expanded = kategoriExpanded,
              onDismissRequest = { kategoriExpanded = false },
            ) {
              kategoriOptions.forEach { option ->
                DropdownMenuItem(
                  text = { Text(option) },
                  onClick = {
                    kategori = option
                    kategoriExpanded = false
                  },
                )
              }
            }
          }
          OutlinedTextField(
            value = tahun,
            onValueChange = { tahun = it.filter { c -> c.isDigit() }.take(4) },
            label = { Text("Tahun") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(0.8f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = warna,
            onValueChange = { warna = it },
            label = { Text("Warna") },
            singleLine = true,
            modifier = Modifier.weight(1.2f),
          )
          OutlinedTextField(
            value = stok,
            onValueChange = { stok = it.filter { c -> c.isDigit() } },
            label = { Text("Stok") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(0.8f),
          )
        }
        NumericOutlinedField(
          value = hargaOtr,
          onValueChange = { hargaOtr = it },
          label = "Harga OTR",
          supportingText = hargaOtr.toLongOrNull()?.let { Formatters.formatRupiah(it) },
          isError = showError && (hargaOtr.toLongOrNull() ?: 0L) <= 0L,
          testTag = "input_motor_harga",
        )
        if (showError && (merk.isBlank() || tipe.isBlank() || (hargaOtr.toLongOrNull() ?: 0L) <= 0L)) {
          Text(
            text = "Harap isi merk, tipe, dan harga OTR lebih dari 0.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val hargaVal = hargaOtr.toLongOrNull() ?: 0L
          if (kode.isBlank() || merk.isBlank() || tipe.isBlank() || hargaVal <= 0L) {
            showError = true
          } else {
            onSave(
              MotorEntity(
                id = initial?.id ?: 0L,
                kodeMotor = kode.trim(),
                merk = merk.trim(),
                tipe = tipe.trim(),
                tahun = tahun.toIntOrNull() ?: 2026,
                warna = warna.ifBlank { "Hitam" }.trim(),
                kategori = kategori,
                hargaOtr = hargaVal,
                stok = stok.toIntOrNull() ?: 0,
                createdAt = initial?.createdAt ?: System.currentTimeMillis(),
              )
            )
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
        modifier = Modifier.testTag("save_motor_button"),
      ) {
        Text("Simpan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
