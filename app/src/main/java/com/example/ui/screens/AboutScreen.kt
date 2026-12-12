package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.DetailInfoRow
import com.example.ui.components.FintechCard
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.OrangeAccent

@Composable
fun AboutScreen(
  modifier: Modifier = Modifier,
) {
  val fiturList = listOf(
    "Data Petugas (Surveyor & Admin Kredit)",
    "Data Motor (Katalog Unit, Harga OTR & Stok)",
    "Data Kreditor (Profil, NIK & Penghasilan)",
    "Data Pengajuan Kredit & Pencatatan Pembayaran",
    "Kalkulator Angsuran Bunga Flat, Admin & Asuransi",
    "Laporan Keuangan (Rekap Transaksi & Total Pendapatan)",
  )

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 840.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("about_hero_card"),
          shape = RoundedCornerShape(24.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Brush.linearGradient(listOf(NavyPrimary, NavySecondary)))
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_app_foreground_art),
              contentDescription = stringResource(R.string.app_name),
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(20.dp)),
            )

            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )

            Surface(
              shape = RoundedCornerShape(50),
              color = OrangeAccent.copy(alpha = 0.2f),
            ) {
              Text(
                text = "Versi ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelMedium,
                color = OrangeAccent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
              )
            }

            HorizontalDivider(
              modifier = Modifier.padding(vertical = 4.dp),
              color = Color.White.copy(alpha = 0.16f),
            )

            Surface(
              shape = CircleShape,
              color = Color.White.copy(alpha = 0.14f),
            ) {
              Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = OrangeAccent,
                modifier = Modifier
                  .padding(10.dp)
                  .size(26.dp),
              )
            }

            Text(
              text = stringResource(R.string.about_production_label),
              style = MaterialTheme.typography.labelMedium,
              color = OrangeAccent,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = stringResource(R.string.about_production_institution),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              textAlign = TextAlign.Center,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.testTag("about_institution_name"),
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
              text = "Informasi Aplikasi",
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(6.dp))
            DetailInfoRow("Nama Aplikasi", stringResource(R.string.app_name))
            DetailInfoRow("Produksi", stringResource(R.string.about_production_short))
            DetailInfoRow("Kota", "Semarang")
            DetailInfoRow("Versi", BuildConfig.VERSION_NAME)
            DetailInfoRow("Penyimpanan Data", "Offline Lokal (Room SQLite)")
            DetailInfoRow("Perhitungan Kredit", "Bunga Flat + Admin & Asuransi")
          }
        }
      }

      item {
        FintechCard {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Modul & Fitur Utama",
              style = MaterialTheme.typography.titleMedium,
            )
            fiturList.forEach { fitur ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircleOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = fitur,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}
