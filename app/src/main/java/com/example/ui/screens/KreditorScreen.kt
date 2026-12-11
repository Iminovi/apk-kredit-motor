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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.entity.KreditorEntity
import com.example.domain.Formatters
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyDataState
import com.example.ui.components.FintechCard
import com.example.ui.components.KreditTopBar
import com.example.ui.components.MonoNominalText
import com.example.ui.components.NumericOutlinedField
import com.example.ui.components.SearchInputBar

@Composable
fun KreditorScreen(
  kreditorList: List<KreditorEntity>,
  onSaveKreditor: (KreditorEntity) -> Unit,
  onDeleteKreditor: (KreditorEntity) -> Unit,
  onMuatDataContoh: () -> Unit,
  onBack: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var editingKreditor by remember { mutableStateOf<KreditorEntity?>(null) }
  var showFormDialog by remember { mutableStateOf(false) }
  var deletingKreditor by remember { mutableStateOf<KreditorEntity?>(null) }

  val filtered = remember(kreditorList, searchQuery) {
    val q = searchQuery.trim().lowercase()
    if (q.isEmpty()) kreditorList
    else kreditorList.filter {
      it.nama.lowercase().contains(q) ||
        it.nik.lowercase().contains(q) ||
        it.pekerjaan.lowercase().contains(q) ||
        it.alamat.lowercase().contains(q)
    }
  }

  Scaffold(
    topBar = {
      KreditTopBar(title = "Data Kreditor", onBack = onBack)
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingKreditor = null
          showFormDialog = true
        },
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = Color.White,
        modifier = Modifier.testTag("fab_tambah_kreditor"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Tambah Kreditor")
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
          placeholder = "Cari nama, NIK, pekerjaan, atau alamat...",
          testTag = "search_kreditor",
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
          EmptyDataState(
            icon = Icons.Rounded.People,
            title = if (kreditorList.isEmpty()) "Belum Ada Data Kreditor" else "Kreditor Tidak Ditemukan",
            description = if (kreditorList.isEmpty()) {
              "Tambahkan data pemohon kredit (KTP, kontak, alamat, dan penghasilan)."
            } else {
              "Coba kata kunci pencarian lain."
            },
            primaryActionLabel = "Tambah Kreditor",
            onPrimaryAction = {
              editingKreditor = null
              showFormDialog = true
            },
            secondaryActionLabel = if (kreditorList.isEmpty()) "Muat Data Contoh" else null,
            onSecondaryAction = if (kreditorList.isEmpty()) onMuatDataContoh else null,
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(filtered, key = { it.id }) { kreditor ->
              KreditorItemCard(
                kreditor = kreditor,
                onEdit = {
                  editingKreditor = kreditor
                  showFormDialog = true
                },
                onDelete = { deletingKreditor = kreditor },
              )
            }
          }
        }
      }
    }
  }

  if (showFormDialog) {
    KreditorFormDialog(
      initial = editingKreditor,
      onDismiss = { showFormDialog = false },
      onSave = { entity ->
        onSaveKreditor(entity)
        showFormDialog = false
      },
    )
  }

  deletingKreditor?.let { target ->
    ConfirmDeleteDialog(
      title = "Hapus Data Kreditor?",
      message = "Yakin ingin menghapus kreditor ${target.nama} (NIK: ${target.nik})?",
      onConfirm = {
        onDeleteKreditor(target)
        deletingKreditor = null
      },
      onDismiss = { deletingKreditor = null },
    )
  }
}

@Composable
private fun KreditorItemCard(
  kreditor: KreditorEntity,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  FintechCard(modifier = Modifier.testTag("kreditor_card_${kreditor.id}")) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          modifier = Modifier.size(44.dp),
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = kreditor.nama.take(2).uppercase(),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = kreditor.nama,
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = "NIK: ${kreditor.nik}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onEdit,
          modifier = Modifier.testTag("edit_kreditor_${kreditor.id}"),
        ) {
          Icon(Icons.Rounded.Edit, contentDescription = "Ubah Kreditor")
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_kreditor_${kreditor.id}"),
        ) {
          Icon(
            Icons.Rounded.DeleteOutline,
            contentDescription = "Hapus Kreditor",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = kreditor.pekerjaan,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "Penghasilan: ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          MonoNominalText(
            text = Formatters.formatRupiah(kreditor.penghasilanBulanan),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.tertiary,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            Icons.Rounded.Phone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = kreditor.noTelepon,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = kreditor.alamat,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun KreditorFormDialog(
  initial: KreditorEntity?,
  onDismiss: () -> Unit,
  onSave: (KreditorEntity) -> Unit,
) {
  var nik by remember { mutableStateOf(initial?.nik ?: "") }
  var nama by remember { mutableStateOf(initial?.nama ?: "") }
  var telepon by remember { mutableStateOf(initial?.noTelepon ?: "") }
  var pekerjaan by remember { mutableStateOf(initial?.pekerjaan ?: "") }
  var penghasilan by remember { mutableStateOf(initial?.penghasilanBulanan?.toString() ?: "") }
  var alamat by remember { mutableStateOf(initial?.alamat ?: "") }
  var showError by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (initial == null) "Tambah Data Kreditor" else "Ubah Data Kreditor",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = nik,
          onValueChange = { nik = it.filter { ch -> ch.isDigit() }.take(16) },
          label = { Text("NIK (16 Digit KTP)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          isError = showError && nik.length < 8,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_kreditor_nik"),
        )
        OutlinedTextField(
          value = nama,
          onValueChange = { nama = it },
          label = { Text("Nama Lengkap") },
          singleLine = true,
          isError = showError && nama.isBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_kreditor_nama"),
        )
        OutlinedTextField(
          value = telepon,
          onValueChange = { telepon = it.filter { ch -> ch.isDigit() || ch == '+' } },
          label = { Text("Nomor Telepon") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          isError = showError && telepon.isBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_kreditor_telepon"),
        )
        OutlinedTextField(
          value = pekerjaan,
          onValueChange = { pekerjaan = it },
          label = { Text("Pekerjaan") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        NumericOutlinedField(
          value = penghasilan,
          onValueChange = { penghasilan = it },
          label = "Penghasilan per Bulan",
          supportingText = penghasilan.toLongOrNull()?.let { Formatters.formatRupiah(it) },
          testTag = "input_kreditor_penghasilan",
        )
        OutlinedTextField(
          value = alamat,
          onValueChange = { alamat = it },
          label = { Text("Alamat Lengkap") },
          minLines = 2,
          maxLines = 3,
          isError = showError && alamat.isBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_kreditor_alamat"),
        )
        if (showError && (nik.length < 8 || nama.isBlank() || telepon.isBlank() || alamat.isBlank())) {
          Text(
            text = "Harap isi NIK (min. 8 digit), nama, telepon, dan alamat kreditor.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (nik.length < 8 || nama.isBlank() || telepon.isBlank() || alamat.isBlank()) {
            showError = true
          } else {
            onSave(
              KreditorEntity(
                id = initial?.id ?: 0L,
                nik = nik.trim(),
                nama = nama.trim(),
                noTelepon = telepon.trim(),
                alamat = alamat.trim(),
                pekerjaan = pekerjaan.ifBlank { "Karyawan" }.trim(),
                penghasilanBulanan = penghasilan.toLongOrNull() ?: 0L,
                createdAt = initial?.createdAt ?: System.currentTimeMillis(),
              )
            )
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
        modifier = Modifier.testTag("save_kreditor_button"),
      ) {
        Text("Simpan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
