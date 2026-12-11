package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.entity.JenisTransaksi
import com.example.data.entity.TransaksiKeuanganEntity
import com.example.domain.Formatters
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyDataState
import com.example.ui.components.FintechCard
import com.example.ui.components.MonoNominalText
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeContainer

@Composable
fun LaporanKeuanganScreen(
  transaksiList: List<TransaksiKeuanganEntity>,
  totalPendapatan: Long,
  onOpenPengajuan: () -> Unit,
  onOpenPengajuanDetail: (Long) -> Unit,
  onDeleteTransaksi: (TransaksiKeuanganEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedJenis by remember { mutableStateOf<JenisTransaksi?>(null) }
  var deletingTransaksi by remember { mutableStateOf<TransaksiKeuanganEntity?>(null) }

  val filteredList = remember(transaksiList, selectedJenis) {
    if (selectedJenis == null) transaksiList
    else transaksiList.filter { it.jenisEnum == selectedJenis }
  }
  val filteredTotal = remember(filteredList) { filteredList.sumOf { it.nominal } }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 860.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Brush.linearGradient(listOf(NavyPrimary, NavySecondary)))
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "TOTAL PENDAPATAN KESELURUHAN",
                  style = MaterialTheme.typography.labelSmall,
                  color = OrangeAccent,
                  fontWeight = FontWeight.Bold,
                )
                MonoNominalText(
                  text = Formatters.formatRupiah(totalPendapatan),
                  color = Color.White,
                  style = MaterialTheme.typography.headlineMedium,
                  modifier = Modifier.testTag("laporan_total_pendapatan"),
                )
              }
              Surface(
                shape = CircleShape,
                color = OrangeAccent.copy(alpha = 0.2f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AccountBalanceWallet,
                  contentDescription = null,
                  tint = OrangeAccent,
                  modifier = Modifier
                    .padding(10.dp)
                    .size(24.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Total Transaksi Tercatat: ${transaksiList.size}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f),
              )
              if (selectedJenis != null) {
                MonoNominalText(
                  text = "Filter: ${Formatters.formatRupiah(filteredTotal)}",
                  style = MaterialTheme.typography.labelLarge,
                  color = OrangeAccent,
                )
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedJenis == null,
            onClick = { selectedJenis = null },
            label = { Text("Semua (${transaksiList.size})") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = Color.White,
            ),
            modifier = Modifier.testTag("filter_laporan_semua"),
          )
          JenisTransaksi.entries.forEach { jenis ->
            val count = transaksiList.count { it.jenisEnum == jenis }
            FilterChip(
              selected = selectedJenis == jenis,
              onClick = { selectedJenis = if (selectedJenis == jenis) null else jenis },
              label = { Text("${jenis.label} ($count)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = Color.White,
              ),
              modifier = Modifier.testTag("filter_laporan_${jenis.name.lowercase()}"),
            )
          }
        }
      }

      item {
        Text(
          text = "Rekap Daftar Transaksi",
          style = MaterialTheme.typography.titleMedium,
        )
      }

      if (filteredList.isEmpty()) {
        item {
          EmptyDataState(
            icon = Icons.Rounded.ReceiptLong,
            title = if (transaksiList.isEmpty()) "Belum Ada Transaksi Masuk" else "Tidak Ada Transaksi di Filter Ini",
            description = if (transaksiList.isEmpty()) {
              "Catat pembayaran DP atau angsuran melalui detail pengajuan kredit yang disetujui."
            } else {
              "Pilih filter Semua untuk melihat seluruh transaksi."
            },
            primaryActionLabel = "Lihat Pengajuan Kredit",
            onPrimaryAction = onOpenPengajuan,
          )
        }
      } else {
        items(filteredList, key = { it.id }) { tx ->
          TransaksiLaporanCard(
            tx = tx,
            onClick = { onOpenPengajuanDetail(tx.pengajuanId) },
            onDelete = { deletingTransaksi = tx },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }

  deletingTransaksi?.let { target ->
    ConfirmDeleteDialog(
      title = "Hapus Transaksi?",
      message = "Yakin ingin menghapus transaksi ${target.jenisEnum.label} (${Formatters.formatRupiah(target.nominal)})?",
      onConfirm = {
        onDeleteTransaksi(target)
        deletingTransaksi = null
      },
      onDismiss = { deletingTransaksi = null },
    )
  }
}

@Composable
private fun TransaksiLaporanCard(
  tx: TransaksiKeuanganEntity,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val isDp = tx.jenisEnum == JenisTransaksi.DP_AWAL
  FintechCard(
    onClick = onClick,
    modifier = Modifier.testTag("laporan_transaksi_${tx.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        modifier = Modifier.size(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isDp) OrangeContainer else EmeraldContainer,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Payments,
            contentDescription = null,
            tint = if (isDp) OrangeAccent else EmeraldSuccess,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = if (isDp) "TDP / Uang Muka" else "Angsuran ke-${tx.angsuranKe}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "${tx.namaKreditor} • ${tx.namaMotor}",
          style = MaterialTheme.typography.bodySmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${tx.nomorPengajuan} • ${Formatters.formatTanggalWaktu(tx.tanggalTransaksi)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        MonoNominalText(
          text = "+${Formatters.formatRupiah(tx.nominal)}",
          style = MaterialTheme.typography.titleSmall,
          color = EmeraldSuccess,
        )
      }

      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_transaksi_${tx.id}"),
      ) {
        Icon(
          Icons.Rounded.DeleteOutline,
          contentDescription = "Hapus Transaksi",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
