package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.BerandaScreen
import com.example.ui.screens.KalkulatorScreen
import com.example.ui.screens.KreditorScreen
import com.example.ui.screens.LaporanKeuanganScreen
import com.example.ui.screens.MotorScreen
import com.example.ui.screens.PengajuanDetailScreen
import com.example.ui.screens.PengajuanScreen
import com.example.ui.screens.PetugasScreen

object AppRoutes {
  const val BERANDA = "beranda"
  const val PETUGAS = "petugas"
  const val MOTOR = "motor"
  const val KREDITOR = "kreditor"
  const val PENGAJUAN = "pengajuan"
  const val PENGAJUAN_DETAIL = "pengajuan_detail/{id}"
  const val KALKULATOR = "kalkulator"
  const val LAPORAN = "laporan"
  const val ABOUT = "about"

  fun pengajuanDetail(id: Long): String = "pengajuan_detail/$id"
}

private data class TopLevelDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topLevelDestinations = listOf(
  TopLevelDestination(
    route = AppRoutes.BERANDA,
    label = "Beranda",
    selectedIcon = Icons.Rounded.Home,
    unselectedIcon = Icons.Outlined.Home,
    testTag = "nav_beranda",
  ),
  TopLevelDestination(
    route = AppRoutes.PENGAJUAN,
    label = "Pengajuan",
    selectedIcon = Icons.Rounded.Assignment,
    unselectedIcon = Icons.Outlined.Assignment,
    testTag = "nav_pengajuan",
  ),
  TopLevelDestination(
    route = AppRoutes.KALKULATOR,
    label = "Kalkulator",
    selectedIcon = Icons.Rounded.Calculate,
    unselectedIcon = Icons.Outlined.Calculate,
    testTag = "nav_kalkulator",
  ),
  TopLevelDestination(
    route = AppRoutes.LAPORAN,
    label = "Laporan",
    selectedIcon = Icons.Rounded.ReceiptLong,
    unselectedIcon = Icons.Outlined.ReceiptLong,
    testTag = "nav_laporan",
  ),
  TopLevelDestination(
    route = AppRoutes.ABOUT,
    label = "About",
    selectedIcon = Icons.Rounded.Info,
    unselectedIcon = Icons.Outlined.Info,
    testTag = "nav_about",
  ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KreditMotorApp(viewModel: KreditViewModel) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val currentRoute = currentDestination?.route

  val petugasList by viewModel.petugasList.collectAsStateWithLifecycle()
  val motorList by viewModel.motorList.collectAsStateWithLifecycle()
  val kreditorList by viewModel.kreditorList.collectAsStateWithLifecycle()
  val pengajuanList by viewModel.pengajuanList.collectAsStateWithLifecycle()
  val transaksiList by viewModel.transaksiList.collectAsStateWithLifecycle()
  val totalPendapatan by viewModel.totalPendapatan.collectAsStateWithLifecycle()
  val kalkulatorState by viewModel.kalkulatorState.collectAsStateWithLifecycle()
  val pendingPrefill by viewModel.pendingPengajuanPrefill.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.snackbarMessages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  val isTopLevelRoute = topLevelDestinations.any { it.route == currentRoute }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail && isTopLevelRoute) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxHeight(),
        ) {
          topLevelDestinations.forEach { dest ->
            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
            NavigationRailItem(
              selected = selected,
              onClick = { navigateTopLevel(dest.route) },
              icon = {
                Icon(
                  imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                  contentDescription = dest.label,
                )
              },
              label = { Text(dest.label) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
              ),
              modifier = Modifier.testTag(dest.testTag),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          if (isTopLevelRoute && currentRoute != AppRoutes.BERANDA) {
            val title = when (currentRoute) {
              AppRoutes.PENGAJUAN -> "Data Pengajuan Kredit"
              AppRoutes.KALKULATOR -> "Kalkulator Angsuran"
              AppRoutes.LAPORAN -> "Laporan Keuangan"
              AppRoutes.ABOUT -> "About"
              else -> "Kredit Motor"
            }
            CenterAlignedTopAppBar(
              title = { Text(title, style = MaterialTheme.typography.titleLarge) },
              colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
              ),
            )
          }
        },
        bottomBar = {
          if (!useNavRail && isTopLevelRoute) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 4.dp,
            ) {
              topLevelDestinations.forEach { dest ->
                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTopLevel(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  },
                  label = { Text(dest.label) },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                  ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          NavHost(
            navController = navController,
            startDestination = AppRoutes.BERANDA,
          ) {
            composable(AppRoutes.BERANDA) {
              BerandaScreen(
                petugasCount = petugasList.size,
                motorCount = motorList.size,
                kreditorCount = kreditorList.size,
                pengajuanList = pengajuanList,
                totalPendapatan = totalPendapatan,
                onNavigatePetugas = { navController.navigate(AppRoutes.PETUGAS) },
                onNavigateMotor = { navController.navigate(AppRoutes.MOTOR) },
                onNavigateKreditor = { navController.navigate(AppRoutes.KREDITOR) },
                onNavigatePengajuan = { navigateTopLevel(AppRoutes.PENGAJUAN) },
                onNavigateKalkulator = { navigateTopLevel(AppRoutes.KALKULATOR) },
                onNavigateLaporan = { navigateTopLevel(AppRoutes.LAPORAN) },
                onNavigateAbout = { navigateTopLevel(AppRoutes.ABOUT) },
                onOpenPengajuanDetail = { id ->
                  navController.navigate(AppRoutes.pengajuanDetail(id))
                },
                onMuatDataContoh = { viewModel.muatDataContoh() },
                modifier = Modifier.padding(top = 8.dp),
              )
            }

            composable(AppRoutes.PETUGAS) {
              PetugasScreen(
                petugasList = petugasList,
                onSavePetugas = viewModel::savePetugas,
                onDeletePetugas = viewModel::deletePetugas,
                onMuatDataContoh = viewModel::muatDataContoh,
                onBack = { navController.popBackStack() },
              )
            }

            composable(AppRoutes.MOTOR) {
              MotorScreen(
                motorList = motorList,
                onSaveMotor = viewModel::saveMotor,
                onDeleteMotor = viewModel::deleteMotor,
                onMuatDataContoh = viewModel::muatDataContoh,
                onBack = { navController.popBackStack() },
              )
            }

            composable(AppRoutes.KREDITOR) {
              KreditorScreen(
                kreditorList = kreditorList,
                onSaveKreditor = viewModel::saveKreditor,
                onDeleteKreditor = viewModel::deleteKreditor,
                onMuatDataContoh = viewModel::muatDataContoh,
                onBack = { navController.popBackStack() },
              )
            }

            composable(AppRoutes.PENGAJUAN) {
              PengajuanScreen(
                pengajuanList = pengajuanList,
                kreditorList = kreditorList,
                motorList = motorList,
                petugasList = petugasList,
                prefill = pendingPrefill,
                onConsumePrefill = { viewModel.consumePengajuanPrefill() },
                onSavePengajuan = { entity ->
                  viewModel.savePengajuan(entity)
                },
                onOpenDetail = { id ->
                  navController.navigate(AppRoutes.pengajuanDetail(id))
                },
                onMuatDataContoh = viewModel::muatDataContoh,
              )
            }

            composable(
              route = AppRoutes.PENGAJUAN_DETAIL,
              arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { backStackEntry ->
              val id = backStackEntry.arguments?.getLong("id") ?: 0L
              val detail by viewModel.observePengajuanDetail(id)
                .collectAsStateWithLifecycle(initialValue = null)

              PengajuanDetailScreen(
                detail = detail,
                onUpdateStatus = viewModel::updateStatusPengajuan,
                onCatatPembayaran = viewModel::catatPembayaran,
                onDeletePengajuan = { entity ->
                  viewModel.deletePengajuan(entity) {
                    navController.popBackStack()
                  }
                },
                onBack = { navController.popBackStack() },
              )
            }

            composable(AppRoutes.KALKULATOR) {
              KalkulatorScreen(
                state = kalkulatorState,
                motorList = motorList,
                onPilihMotor = viewModel::pilihMotorDiKalkulator,
                onUpdateInputs = viewModel::updateKalkulatorInputs,
                onAjukanDariSimulasi = {
                  viewModel.siapkanPengajuanDariKalkulator()
                  navigateTopLevel(AppRoutes.PENGAJUAN)
                },
              )
            }

            composable(AppRoutes.LAPORAN) {
              LaporanKeuanganScreen(
                transaksiList = transaksiList,
                totalPendapatan = totalPendapatan,
                onOpenPengajuan = { navigateTopLevel(AppRoutes.PENGAJUAN) },
                onOpenPengajuanDetail = { pengajuanId ->
                  navController.navigate(AppRoutes.pengajuanDetail(pengajuanId))
                },
                onDeleteTransaksi = viewModel::deleteTransaksi,
              )
            }

            composable(AppRoutes.ABOUT) {
              AboutScreen()
            }
          }
        }
      }
    }
  }
}
