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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Phone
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
import com.example.data.entity.PetugasEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyDataState
import com.example.ui.components.FintechCard
import com.example.ui.components.KreditTopBar
import com.example.ui.components.SearchInputBar

@Composable
fun PetugasScreen(
  petugasList: List<PetugasEntity>,
  onSavePetugas: (PetugasEntity) -> Unit,
  onDeletePetugas: (PetugasEntity) -> Unit,
  onMuatDataContoh: () -> Unit,
  onBack: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var editingPetugas by remember { mutableStateOf<PetugasEntity?>(null) }
  var showFormDialog by remember { mutableStateOf(false) }
  var deletingPetugas by remember { mutableStateOf<PetugasEntity?>(null) }

  val filtered = remember(petugasList, searchQuery) {
    val q = searchQuery.trim().lowercase()
    if (q.isEmpty()) petugasList
    else petugasList.filter {
      it.nama.lowercase().contains(q) ||
        it.kodePetugas.lowercase().contains(q) ||
        it.jabatan.lowercase().contains(q)
    }
  }

  Scaffold(
    topBar = {
      KreditTopBar(title = "Data Petugas", onBack = onBack)
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingPetugas = null
          showFormDialog = true
        },
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = Color.White,
        modifier = Modifier.testTag("fab_tambah_petugas"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Tambah Petugas")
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
          placeholder = "Cari nama, kode, atau jabatan petugas...",
          testTag = "search_petugas",
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
          EmptyDataState(
            icon = Icons.Rounded.Badge,
            title = if (petugasList.isEmpty()) "Belum Ada Data Petugas" else "Petugas Tidak Ditemukan",
            description = if (petugasList.isEmpty()) {
              "Tambahkan data petugas surveyor atau admin kredit untuk menangani pengajuan."
            } else {
              "Coba kata kunci pencarian lain."
            },
            primaryActionLabel = "Tambah Petugas",
            onPrimaryAction = {
              editingPetugas = null
              showFormDialog = true
            },
            secondaryActionLabel = if (petugasList.isEmpty()) "Muat Data Contoh" else null,
            onSecondaryAction = if (petugasList.isEmpty()) onMuatDataContoh else null,
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(filtered, key = { it.id }) { petugas ->
              PetugasItemCard(
                petugas = petugas,
                onEdit = {
                  editingPetugas = petugas
                  showFormDialog = true
                },
                onDelete = { deletingPetugas = petugas },
              )
            }
          }
        }
      }
    }
  }

  if (showFormDialog) {
    PetugasFormDialog(
      initial = editingPetugas,
      nextIndex = petugasList.size + 1,
      onDismiss = { showFormDialog = false },
      onSave = { entity ->
        onSavePetugas(entity)
        showFormDialog = false
      },
    )
  }

  deletingPetugas?.let { target ->
    ConfirmDeleteDialog(
      title = "Hapus Petugas?",
      message = "Yakin ingin menghapus petugas ${target.nama} (${target.kodePetugas})?",
      onConfirm = {
        onDeletePetugas(target)
        deletingPetugas = null
      },
      onDismiss = { deletingPetugas = null },
    )
  }
}

@Composable
private fun PetugasItemCard(
  petugas: PetugasEntity,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  FintechCard(modifier = Modifier.testTag("petugas_card_${petugas.id}")) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        modifier = Modifier.size(46.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = petugas.nama.take(2).uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = petugas.nama,
            style = MaterialTheme.typography.titleMedium,
          )
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = petugas.kodePetugas,
              style = MaterialTheme.typography.labelSmall,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = petugas.jabatan,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.SemiBold,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Phone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = petugas.noTelepon,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      IconButton(
        onClick = onEdit,
        modifier = Modifier.testTag("edit_petugas_${petugas.id}"),
      ) {
        Icon(Icons.Rounded.Edit, contentDescription = "Ubah Petugas")
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_petugas_${petugas.id}"),
      ) {
        Icon(
          Icons.Rounded.DeleteOutline,
          contentDescription = "Hapus Petugas",
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PetugasFormDialog(
  initial: PetugasEntity?,
  nextIndex: Int,
  onDismiss: () -> Unit,
  onSave: (PetugasEntity) -> Unit,
) {
  var kode by remember {
    mutableStateOf(initial?.kodePetugas ?: "PTG-${nextIndex.toString().padStart(3, '0')}")
  }
  var nama by remember { mutableStateOf(initial?.nama ?: "") }
  var jabatan by remember { mutableStateOf(initial?.jabatan ?: "Surveyor Lapangan") }
  var telepon by remember { mutableStateOf(initial?.noTelepon ?: "") }
  var jabatanExpanded by remember { mutableStateOf(false) }
  var showError by remember { mutableStateOf(false) }

  val jabatanOptions = listOf("Surveyor Lapangan", "Admin Kredit", "Marketing Dealer", "Kepala Cabang")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (initial == null) "Tambah Data Petugas" else "Ubah Data Petugas",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = kode,
          onValueChange = { kode = it },
          label = { Text("Kode Petugas") },
          singleLine = true,
          isError = showError && kode.isBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_petugas_kode"),
        )
        OutlinedTextField(
          value = nama,
          onValueChange = { nama = it },
          label = { Text("Nama Lengkap") },
          singleLine = true,
          isError = showError && nama.isBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_petugas_nama"),
        )
        ExposedDropdownMenuBox(
          expanded = jabatanExpanded,
          onExpandedChange = { jabatanExpanded = !jabatanExpanded },
        ) {
          OutlinedTextField(
            value = jabatan,
            onValueChange = {},
            readOnly = true,
            label = { Text("Jabatan") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jabatanExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = jabatanExpanded,
            onDismissRequest = { jabatanExpanded = false },
          ) {
            jabatanOptions.forEach { option ->
              DropdownMenuItem(
                text = { Text(option) },
                onClick = {
                  jabatan = option
                  jabatanExpanded = false
                },
              )
            }
          }
        }
        OutlinedTextField(
          value = telepon,
          onValueChange = { telepon = it.filter { ch -> ch.isDigit() || ch == '+' } },
          label = { Text("Nomor Telepon / WhatsApp") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          isError = showError && telepon.isBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_petugas_telepon"),
        )
        if (showError && (kode.isBlank() || nama.isBlank() || telepon.isBlank())) {
          Text(
            text = "Harap lengkapi kode, nama, dan nomor telepon petugas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (kode.isBlank() || nama.isBlank() || telepon.isBlank()) {
            showError = true
          } else {
            onSave(
              PetugasEntity(
                id = initial?.id ?: 0L,
                kodePetugas = kode.trim(),
                nama = nama.trim(),
                jabatan = jabatan.trim(),
                noTelepon = telepon.trim(),
                createdAt = initial?.createdAt ?: System.currentTimeMillis(),
              )
            )
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
        modifier = Modifier.testTag("save_petugas_button"),
      ) {
        Text("Simpan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
