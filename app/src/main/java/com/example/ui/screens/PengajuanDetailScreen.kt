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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entity.JenisTransaksi
import com.example.data.entity.PengajuanKreditEntity
import com.example.data.entity.PengajuanWithRelations
import com.example.data.entity.StatusPengajuan
import com.example.domain.Formatters
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DetailInfoRow
import com.example.ui.components.FintechCard
import com.example.ui.components.KreditTopBar
import com.example.ui.components.MonoNominalText
import com.example.ui.components.NumericOutlinedField
import com.example.ui.components.StatusBadge

@Composable
fun PengajuanDetailScreen(
  detail: PengajuanWithRelations?,
  onUpdateStatus: (Long, StatusPengajuan) -> Unit,
  onCatatPembayaran: (PengajuanWithRelations, JenisTransaksi, Long, String) -> Unit,
  onDeletePengajuan: (PengajuanKreditEntity) -> Unit,
  onBack: () -> Unit,
) {
  var showPaymentDialog by remember { mutableStateOf<JenisTransaksi?>(null) }
  var showDeleteDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      KreditTopBar(
        title = detail?.pengajuan?.nomorPengajuan ?: "Detail Pengajuan",
        onBack = onBack,
        actions = {
          if (detail != null) {
            IconButton(
              onClick = { showDeleteDialog = true },
              modifier = Modifier.testTag("delete_pengajuan_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Hapus Pengajuan",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    if (detail == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text("Data pengajuan tidak ditemukan.")
      }
      return@Scaffold
    }

    val p = detail.pengajuan
    val progress = (detail.jumlahAngsuranTerbayar.toFloat() / p.tenorBulan.coerceAtLeast(1).toFloat())
      .coerceIn(0f, 1f)

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 860.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          FintechCard {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = detail.kreditor?.nama ?: "Kreditor",
                    style = MaterialTheme.typography.titleLarge,
                  )
                  Text(
                    text = detail.motor?.let { "${it.merk} ${it.tipe} (${it.tahun})" } ?: "Unit Motor",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                StatusBadge(status = detail.statusEnum)
              }

              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(8.dp)),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Angsuran terbayar: ${detail.jumlahAngsuranTerbayar} / ${p.tenorBulan} bulan",
                  style = MaterialTheme.typography.labelMedium,
                )
                MonoNominalText(
                  text = "Masuk: ${Formatters.formatRupiah(detail.totalMasuk)}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.tertiary,
                )
              }
            }
          }
        }

        if (detail.statusEnum == StatusPengajuan.MENUNGGU) {
          item {
            FintechCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "Keputusan Persetujuan Kredit",
                  style = MaterialTheme.typography.titleSmall,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Button(
                    onClick = { onUpdateStatus(p.id, StatusPengajuan.DISETUJUI) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("approve_pengajuan_button"),
                  ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Setujui")
                  }
                  OutlinedButton(
                    onClick = { onUpdateStatus(p.id, StatusPengajuan.DITOLAK) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("reject_pengajuan_button"),
                  ) {
                    Icon(Icons.Rounded.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tolak")
                  }
                }
              }
            }
          }
        }

        if (detail.statusEnum == StatusPengajuan.DISETUJUI) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              if (!detail.sudahBayarDp) {
                OutlinedButton(
                  onClick = { showPaymentDialog = JenisTransaksi.DP_AWAL },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("bayar_dp_button"),
                ) {
                  Text("Catat Bayar TDP")
                }
              }
              Button(
                onClick = { showPaymentDialog = JenisTransaksi.ANGSURAN },
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.secondary,
                  contentColor = Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("bayar_angsuran_button"),
              ) {
                Icon(Icons.Rounded.Payments, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Bayar Angsuran ke-${detail.jumlahAngsuranTerbayar + 1}")
              }
            }
          }
        }

        item {
          FintechCard {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("Informasi Para Pihak", style = MaterialTheme.typography.titleMedium)
              Spacer(modifier = Modifier.height(6.dp))
              DetailInfoRow("Nomor Berkas", p.nomorPengajuan)
              DetailInfoRow("Tanggal Pengajuan", Formatters.formatTanggal(p.tanggalPengajuan))
              DetailInfoRow("Kreditor", detail.kreditor?.nama ?: "-")
              DetailInfoRow("NIK Kreditor", detail.kreditor?.nik ?: "-")
              DetailInfoRow("Unit Motor", detail.motor?.let { "${it.merk} ${it.tipe}" } ?: "-")
              DetailInfoRow("Petugas Survei", detail.petugas?.nama ?: "-")
              if (p.catatan.isNotBlank()) {
                DetailInfoRow("Catatan", p.catatan)
              }
            }
          }
        }

        item {
          FintechCard {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("Rincian Skema Pembiayaan", style = MaterialTheme.typography.titleMedium)
              Spacer(modifier = Modifier.height(6.dp))
              DetailInfoRow("Harga OTR", Formatters.formatRupiah(p.hargaOtr), isMonospace = true)
              DetailInfoRow("Uang Muka (DP)", Formatters.formatRupiah(p.dp), isMonospace = true)
              DetailInfoRow("Biaya Admin", Formatters.formatRupiah(p.biayaAdmin), isMonospace = true)
              DetailInfoRow("Biaya Asuransi", Formatters.formatRupiah(p.biayaAsuransi), isMonospace = true)
              DetailInfoRow(
                "Total Bayar Pertama (TDP)",
                Formatters.formatRupiah(p.totalBayarPertama),
                isMonospace = true,
                valueColor = MaterialTheme.colorScheme.primary,
              )
              HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
              DetailInfoRow("Pokok Hutang", Formatters.formatRupiah(p.pokokHutang), isMonospace = true)
              DetailInfoRow("Bunga Flat", "${p.bungaFlatPersen}% / tahun")
              DetailInfoRow("Total Bunga", Formatters.formatRupiah(p.totalBunga), isMonospace = true)
              DetailInfoRow("Tenor", "${p.tenorBulan} Bulan")
              DetailInfoRow(
                "Angsuran per Bulan",
                Formatters.formatRupiah(p.angsuranPerBulan),
                isMonospace = true,
                valueColor = MaterialTheme.colorScheme.secondary,
              )
            }
          }
        }

        item {
          Text(
            text = "Riwayat Pembayaran Kontrak (${detail.transaksiList.size})",
            style = MaterialTheme.typography.titleMedium,
          )
        }

        if (detail.transaksiList.isEmpty()) {
          item {
            FintechCard {
              Text(
                text = "Belum ada pembayaran tercatat untuk pengajuan ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        } else {
          items(detail.transaksiList.sortedByDescending { it.tanggalTransaksi }, key = { it.id }) { tx ->
            FintechCard {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = if (tx.jenisEnum == JenisTransaksi.ANGSURAN) {
                      "Angsuran ke-${tx.angsuranKe}"
                    } else {
                      tx.jenisEnum.label
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = Formatters.formatTanggalWaktu(tx.tanggalTransaksi),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (tx.keterangan.isNotBlank()) {
                    Text(
                      text = tx.keterangan,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                MonoNominalText(
                  text = Formatters.formatRupiah(tx.nominal),
                  color = MaterialTheme.colorScheme.tertiary,
                  style = MaterialTheme.typography.titleSmall,
                )
              }
            }
          }
        }
      }
    }
  }

  showPaymentDialog?.let { jenis ->
    val defaultNominal = if (jenis == JenisTransaksi.DP_AWAL) {
      detail?.pengajuan?.totalBayarPertama ?: 0L
    } else {
      detail?.pengajuan?.angsuranPerBulan ?: 0L
    }
    var nominalText by remember(jenis) { mutableStateOf(defaultNominal.toString()) }
    var keterangan by remember(jenis) {
      mutableStateOf(
        if (jenis == JenisTransaksi.DP_AWAL) "Pelunasan TDP"
        else "Angsuran ke-${(detail?.jumlahAngsuranTerbayar ?: 0) + 1}"
      )
    }

    AlertDialog(
      onDismissRequest = { showPaymentDialog = null },
      title = { Text("Catat ${jenis.label}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          NumericOutlinedField(
            value = nominalText,
            onValueChange = { nominalText = it },
            label = "Nominal Pembayaran",
            supportingText = Formatters.formatRupiah(nominalText.toLongOrNull() ?: 0L),
            testTag = "input_bayar_nominal",
          )
          OutlinedTextField(
            value = keterangan,
            onValueChange = { keterangan = it },
            label = { Text("Keterangan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            detail?.let { d ->
              onCatatPembayaran(d, jenis, nominalText.toLongOrNull() ?: 0L, keterangan.trim())
            }
            showPaymentDialog = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
          modifier = Modifier.testTag("confirm_bayar_button"),
        ) {
          Text("Simpan Pembayaran")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPaymentDialog = null }) { Text("Batal") }
      },
    )
  }

  if (showDeleteDialog && detail != null) {
    ConfirmDeleteDialog(
      title = "Hapus Pengajuan Kredit?",
      message = "Menghapus ${detail.pengajuan.nomorPengajuan} juga akan menghapus riwayat pembayaran terkait.",
      onConfirm = {
        onDeletePengajuan(detail.pengajuan)
        showDeleteDialog = false
      },
      onDismiss = { showDeleteDialog = false },
    )
  }
}
