package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.data.entity.MotorEntity
import com.example.domain.Formatters
import com.example.ui.KalkulatorUiState
import com.example.ui.components.DetailInfoRow
import com.example.ui.components.FintechCard
import com.example.ui.components.MonoNominalText
import com.example.ui.components.NumericOutlinedField
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.OrangeAccent

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KalkulatorScreen(
  state: KalkulatorUiState,
  motorList: List<MotorEntity>,
  onPilihMotor: (MotorEntity?) -> Unit,
  onUpdateInputs: (
    hargaOtrText: String?,
    dpText: String?,
    tenorBulan: Int?,
    bungaFlatText: String?,
    biayaAdminText: String?,
    biayaAsuransiText: String?,
  ) -> Unit,
  onAjukanDariSimulasi: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var motorDropdownExpanded by remember { mutableStateOf(false) }
  val selectedMotor = motorList.find { it.id == state.selectedMotorId }
  val sim = state.simulasi
  val tenorOptions = listOf(12, 18, 24, 30, 36)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 840.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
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
              .background(
                Brush.linearGradient(
                  colors = listOf(NavyPrimary, NavySecondary),
                )
              )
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
                  text = "ANGSURAN PER BULAN (BUNGA FLAT)",
                  style = MaterialTheme.typography.labelSmall,
                  color = OrangeAccent,
                  fontWeight = FontWeight.Bold,
                )
                MonoNominalText(
                  text = Formatters.formatRupiah(sim.angsuranPerBulan),
                  color = Color.White,
                  style = MaterialTheme.typography.headlineMedium,
                  modifier = Modifier.testTag("kalkulator_hasil_angsuran"),
                )
              }
              Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                tint = OrangeAccent,
              )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = "Total Bayar Pertama (TDP)",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.78f),
                )
                MonoNominalText(
                  text = Formatters.formatRupiah(sim.totalBayarPertama),
                  color = OrangeAccent,
                  style = MaterialTheme.typography.titleMedium,
                  modifier = Modifier.testTag("kalkulator_hasil_tdp"),
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "Tenor Pilihan",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.78f),
                )
                Text(
                  text = "${sim.tenorBulan} Bulan",
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
              }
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Parameter Simulasi Kredit",
              style = MaterialTheme.typography.titleMedium,
            )

            if (motorList.isNotEmpty()) {
              ExposedDropdownMenuBox(
                expanded = motorDropdownExpanded,
                onExpandedChange = { motorDropdownExpanded = !motorDropdownExpanded },
              ) {
                OutlinedTextField(
                  value = selectedMotor?.let { "${it.merk} ${it.tipe} (${Formatters.formatRupiah(it.hargaOtr)})" }
                    ?: "Input Harga Manual (Opsional pilih unit)",
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("Pilih Motor dari Katalog") },
                  trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = motorDropdownExpanded)
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("kalkulator_pilih_motor"),
                )
                ExposedDropdownMenu(
                  expanded = motorDropdownExpanded,
                  onDismissRequest = { motorDropdownExpanded = false },
                ) {
                  DropdownMenuItem(
                    text = { Text("Input Manual") },
                    onClick = {
                      onPilihMotor(null)
                      motorDropdownExpanded = false
                    },
                  )
                  motorList.forEach { motor ->
                    DropdownMenuItem(
                      text = {
                        Text("${motor.merk} ${motor.tipe} — ${Formatters.formatRupiah(motor.hargaOtr)}")
                      },
                      onClick = {
                        onPilihMotor(motor)
                        motorDropdownExpanded = false
                      },
                    )
                  }
                }
              }
            }

            NumericOutlinedField(
              value = state.hargaOtrText,
              onValueChange = { onUpdateInputs(it, null, null, null, null, null) },
              label = "Harga Motor (OTR)",
              supportingText = Formatters.formatRupiah(sim.hargaOtr),
              testTag = "kalkulator_input_otr",
            )

            NumericOutlinedField(
              value = state.dpText,
              onValueChange = { onUpdateInputs(null, it, null, null, null, null) },
              label = "Uang Muka (DP)",
              supportingText = "${Formatters.formatRupiah(sim.dp)} (${String.format("%.1f", sim.persentaseDp)}% dari OTR)",
              isError = sim.hargaOtr > 0 && sim.dp >= sim.hargaOtr,
              testTag = "kalkulator_input_dp",
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(15, 20, 25, 30).forEach { pct ->
                OutlinedButton(
                  onClick = {
                    val harga = state.hargaOtrText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    val dpBaru = (harga * pct) / 100L
                    onUpdateInputs(null, dpBaru.toString(), null, null, null, null)
                  },
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Text("DP $pct%", style = MaterialTheme.typography.labelSmall)
                }
              }
            }

            Text(
              text = "Pilih Tenor (Bulan)",
              style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              tenorOptions.forEach { tenor ->
                val selected = state.tenorBulan == tenor
                FilterChip(
                  selected = selected,
                  onClick = { onUpdateInputs(null, null, tenor, null, null, null) },
                  label = { Text("$tenor Bln") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White,
                  ),
                  modifier = Modifier.testTag("kalkulator_tenor_$tenor"),
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              NumericOutlinedField(
                value = state.bungaFlatText,
                onValueChange = { onUpdateInputs(null, null, null, it, null, null) },
                label = "Bunga Flat / Thn",
                prefixText = null,
                suffixText = "%",
                isDecimal = true,
                modifier = Modifier.weight(1f),
                testTag = "kalkulator_input_bunga",
              )
              NumericOutlinedField(
                value = state.biayaAdminText,
                onValueChange = { onUpdateInputs(null, null, null, null, it, null) },
                label = "Biaya Admin",
                modifier = Modifier.weight(1f),
                testTag = "kalkulator_input_admin",
              )
            }

            NumericOutlinedField(
              value = state.biayaAsuransiText,
              onValueChange = { onUpdateInputs(null, null, null, null, null, it) },
              label = "Biaya Asuransi Kendaraan",
              supportingText = Formatters.formatRupiah(sim.biayaAsuransi),
              testTag = "kalkulator_input_asuransi",
            )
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
            Text(
              text = "Rincian Perhitungan",
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(6.dp))
            DetailInfoRow("Harga OTR", Formatters.formatRupiah(sim.hargaOtr), isMonospace = true)
            DetailInfoRow("Uang Muka (DP)", Formatters.formatRupiah(sim.dp), isMonospace = true)
            DetailInfoRow("Pokok Hutang", Formatters.formatRupiah(sim.pokokHutang), isMonospace = true)
            DetailInfoRow(
              "Total Bunga (${sim.bungaFlatPersenPerTahun}% x ${sim.tenorBulan} bln)",
              Formatters.formatRupiah(sim.totalBunga),
              isMonospace = true,
            )
            DetailInfoRow("Biaya Administrasi", Formatters.formatRupiah(sim.biayaAdmin), isMonospace = true)
            DetailInfoRow("Biaya Asuransi", Formatters.formatRupiah(sim.biayaAsuransi), isMonospace = true)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            DetailInfoRow(
              "Total Bayar Pertama (DP + Admin + Asuransi)",
              Formatters.formatRupiah(sim.totalBayarPertama),
              isMonospace = true,
              valueColor = MaterialTheme.colorScheme.primary,
            )
            DetailInfoRow(
              "Angsuran per Bulan (${sim.tenorBulan}x)",
              Formatters.formatRupiah(sim.angsuranPerBulan),
              isMonospace = true,
              valueColor = MaterialTheme.colorScheme.secondary,
            )
            DetailInfoRow(
              "Total Pembayaran Keseluruhan",
              Formatters.formatRupiah(sim.totalKeseluruhanDibayar),
              isMonospace = true,
            )
          }
        }
      }

      item {
        Button(
          onClick = onAjukanDariSimulasi,
          enabled = sim.hargaOtr > 0 && sim.pokokHutang > 0,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = Color.White,
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("ajukan_dari_kalkulator_button"),
        ) {
          Text("Ajukan Kredit dengan Simulasi Ini", style = MaterialTheme.typography.labelLarge)
          Spacer(modifier = Modifier.width(8.dp))
          Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}
