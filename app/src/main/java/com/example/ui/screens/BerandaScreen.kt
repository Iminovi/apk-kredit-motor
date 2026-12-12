package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.entity.PengajuanWithRelations
import com.example.data.entity.StatusPengajuan
import com.example.domain.Formatters
import com.example.ui.components.FintechCard
import com.example.ui.components.MonoNominalText
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeContainer

data class MenuDashboardItem(
  val title: String,
  val subtitle: String,
  val badgeText: String,
  val icon: ImageVector,
  val iconTint: Color,
  val iconBg: Color,
  val testTag: String,
  val onClick: () -> Unit,
)

@Composable
fun BerandaScreen(
  petugasCount: Int,
  motorCount: Int,
  kreditorCount: Int,
  pengajuanList: List<PengajuanWithRelations>,
  totalPendapatan: Long,
  onNavigatePetugas: () -> Unit,
  onNavigateMotor: () -> Unit,
  onNavigateKreditor: () -> Unit,
  onNavigatePengajuan: () -> Unit,
  onNavigateKalkulator: () -> Unit,
  onNavigateLaporan: () -> Unit,
  onNavigateAbout: () -> Unit,
  onOpenPengajuanDetail: (Long) -> Unit,
  onMuatDataContoh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pengajuanAktifCount = pengajuanList.count {
    it.statusEnum == StatusPengajuan.MENUNGGU || it.statusEnum == StatusPengajuan.DISETUJUI
  }
  val isDatabaseEmpty = petugasCount == 0 && motorCount == 0 && kreditorCount == 0 && pengajuanList.isEmpty()

  val menuItems = listOf(
    MenuDashboardItem(
      title = "Data Petugas",
      subtitle = "Surveyor & admin kredit",
      badgeText = "$petugasCount Petugas",
      icon = Icons.Rounded.Badge,
      iconTint = NavyPrimary,
      iconBg = NavyContainer,
      testTag = "menu_data_petugas",
      onClick = onNavigatePetugas,
    ),
    MenuDashboardItem(
      title = "Data Motor",
      subtitle = "Katalog unit & harga OTR",
      badgeText = "$motorCount Unit",
      icon = Icons.Rounded.TwoWheeler,
      iconTint = OrangeAccent,
      iconBg = OrangeContainer,
      testTag = "menu_data_motor",
      onClick = onNavigateMotor,
    ),
    MenuDashboardItem(
      title = "Data Kreditor",
      subtitle = "Profil & penghasilan",
      badgeText = "$kreditorCount Kreditor",
      icon = Icons.Rounded.People,
      iconTint = NavyPrimary,
      iconBg = NavyContainer,
      testTag = "menu_data_kreditor",
      onClick = onNavigateKreditor,
    ),
    MenuDashboardItem(
      title = "Pengajuan Kredit",
      subtitle = "Proses & cicilan aktif",
      badgeText = "${pengajuanList.size} Berkas",
      icon = Icons.Rounded.Assignment,
      iconTint = OrangeAccent,
      iconBg = OrangeContainer,
      testTag = "menu_data_pengajuan",
      onClick = onNavigatePengajuan,
    ),
    MenuDashboardItem(
      title = "Kalkulator Angsuran",
      subtitle = "Bunga flat, admin & asuransi",
      badgeText = "Simulasi",
      icon = Icons.Rounded.Calculate,
      iconTint = EmeraldSuccess,
      iconBg = EmeraldContainer,
      testTag = "menu_kalkulator",
      onClick = onNavigateKalkulator,
    ),
    MenuDashboardItem(
      title = "Laporan Keuangan",
      subtitle = "Rekap transaksi & kas",
      badgeText = "Keuangan",
      icon = Icons.Rounded.ReceiptLong,
      iconTint = EmeraldSuccess,
      iconBg = EmeraldContainer,
      testTag = "menu_laporan",
      onClick = onNavigateLaporan,
    ),
  )

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 920.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        HeroFintechCard(
          totalPendapatan = totalPendapatan,
          pengajuanAktifCount = pengajuanAktifCount,
          motorCount = motorCount,
          kreditorCount = kreditorCount,
          onOpenKalkulator = onNavigateKalkulator,
          onOpenLaporan = onNavigateLaporan,
        )
      }

      if (isDatabaseEmpty) {
        item {
          FintechCard(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary,
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Dataset,
                    contentDescription = null,
                    tint = Color.White,
                  )
                }
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Database Masih Kosong",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "Isi data awal contoh atau mulai tambah data dari menu di bawah.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Button(
                onClick = onMuatDataContoh,
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("muat_data_contoh_button"),
              ) {
                Text("Muat Contoh")
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Menu Utama",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "Kelola operasional kredit & simulasi angsuran",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val columns = if (maxWidth >= 600.dp) 3 else 2
          val rows = menuItems.chunked(columns)
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                rowItems.forEach { item ->
                  MenuGridCard(
                    item = item,
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(columns - rowItems.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }

      item {
        FintechCard(
          onClick = onNavigateAbout,
          modifier = Modifier.testTag("menu_about"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(NavyContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "About",
                tint = NavyPrimary,
                modifier = Modifier.size(24.dp),
              )
            }
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "About",
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = "Produksi Sekolah Tinggi Elektronika dan Komputer (STEKOM) Semarang",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = "Buka menu About",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Pengajuan Kredit Terbaru",
            style = MaterialTheme.typography.titleMedium,
          )
          TextButton(
            onClick = onNavigatePengajuan,
            modifier = Modifier.testTag("lihat_semua_pengajuan"),
          ) {
            Text("Lihat Semua")
          }
        }
      }

      if (pengajuanList.isEmpty()) {
        item {
          FintechCard {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Belum ada pengajuan kredit",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "Lengkapi Data Petugas, Motor, dan Kreditor lalu buat pengajuan.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              OutlinedButton(
                onClick = onNavigatePengajuan,
                modifier = Modifier.testTag("buat_pengajuan_beranda_button"),
              ) {
                Text("Buka")
              }
            }
          }
        }
      } else {
        items(pengajuanList.take(3), key = { it.pengajuan.id }) { item ->
          PengajuanRingkasCard(
            item = item,
            onClick = { onOpenPengajuanDetail(item.pengajuan.id) },
          )
        }
      }

      item {
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun HeroFintechCard(
  totalPendapatan: Long,
  pengajuanAktifCount: Int,
  motorCount: Int,
  kreditorCount: Int,
  onOpenKalkulator: () -> Unit,
  onOpenLaporan: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(NavyPrimary),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_fintech),
        contentDescription = "Ilustrasi kredit motor modern",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .matchParentSize(),
      )
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                NavyPrimary.copy(alpha = 0.96f),
                NavyPrimary.copy(alpha = 0.85f),
                NavyPrimary.copy(alpha = 0.45f),
              ),
            )
          ),
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "KREDIT MOTOR FINTECH",
              style = MaterialTheme.typography.labelSmall,
              color = OrangeAccent,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Total Pendapatan Kas",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.86f),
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
                .size(22.dp),
            )
          }
        }

        MonoNominalText(
          text = Formatters.formatRupiah(totalPendapatan),
          color = Color.White,
          style = MaterialTheme.typography.headlineMedium,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HeroKpiChip(label = "Aktif", value = "$pengajuanAktifCount")
          HeroKpiChip(label = "Motor", value = "$motorCount")
          HeroKpiChip(label = "Kreditor", value = "$kreditorCount")
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onOpenKalkulator,
            colors = ButtonDefaults.buttonColors(
              containerColor = OrangeAccent,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("hero_kalkulator_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Calculate,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Simulasi", maxLines = 1)
          }
          OutlinedButton(
            onClick = onOpenLaporan,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("hero_laporan_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ReceiptLong,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Laporan", maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun HeroKpiChip(label: String, value: String) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color.White.copy(alpha = 0.14f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.8f),
      )
    }
  }
}

@Composable
private fun MenuGridCard(
  item: MenuDashboardItem,
  modifier: Modifier = Modifier,
) {
  FintechCard(
    modifier = modifier.testTag(item.testTag),
    onClick = item.onClick,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(item.iconBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = item.iconTint,
            modifier = Modifier.size(24.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = item.badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = item.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun PengajuanRingkasCard(
  item: PengajuanWithRelations,
  onClick: () -> Unit,
) {
  FintechCard(
    onClick = onClick,
    modifier = Modifier.testTag("pengajuan_card_${item.pengajuan.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = item.pengajuan.nomorPengajuan,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          StatusBadge(status = item.statusEnum)
        }
        Text(
          text = item.kreditor?.nama ?: "Kreditor",
          style = MaterialTheme.typography.titleSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${item.motor?.let { "${it.merk} ${it.tipe}" } ?: "Unit Motor"} • ${item.pengajuan.tenorBulan} bln",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        MonoNominalText(
          text = Formatters.formatRupiah(item.pengajuan.angsuranPerBulan),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
        Text(
          text = "/bulan",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = "Lihat detail",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
