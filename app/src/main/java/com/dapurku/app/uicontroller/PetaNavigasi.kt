package com.dapurku.app.uicontroller

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.dapurku.app.uicontroller.route.DestinasiBahan
import com.dapurku.app.uicontroller.route.DestinasiBelanja
import com.dapurku.app.uicontroller.route.DestinasiBeranda
import com.dapurku.app.uicontroller.route.DestinasiDetailDaftar
import com.dapurku.app.uicontroller.route.DestinasiDetailRiwayat
import com.dapurku.app.uicontroller.route.DestinasiFormBahan
import com.dapurku.app.uicontroller.route.DestinasiFormDaftar
import com.dapurku.app.uicontroller.route.DestinasiFormItem
import com.dapurku.app.uicontroller.route.DestinasiFormRiwayat
import com.dapurku.app.uicontroller.route.DestinasiKategori
import com.dapurku.app.uicontroller.route.DestinasiLogin
import com.dapurku.app.uicontroller.route.DestinasiPratinjauOtomatis
import com.dapurku.app.uicontroller.route.DestinasiProfil
import com.dapurku.app.uicontroller.route.DestinasiRegister
import com.dapurku.app.uicontroller.route.DestinasiRiwayat
import com.dapurku.app.uicontroller.route.DestinasiSplash
import com.dapurku.app.uicontroller.view.HalamanBahan
import com.dapurku.app.uicontroller.view.HalamanBelanja
import com.dapurku.app.uicontroller.view.HalamanBeranda
import com.dapurku.app.uicontroller.view.HalamanDetailDaftar
import com.dapurku.app.uicontroller.view.HalamanDetailRiwayat
import com.dapurku.app.uicontroller.view.HalamanFormBahan
import com.dapurku.app.uicontroller.view.HalamanFormDaftar
import com.dapurku.app.uicontroller.view.HalamanFormItem
import com.dapurku.app.uicontroller.view.HalamanFormRiwayat
import com.dapurku.app.uicontroller.view.HalamanKategori
import com.dapurku.app.uicontroller.view.HalamanLogin
import com.dapurku.app.uicontroller.view.HalamanPratinjauOtomatis
import com.dapurku.app.uicontroller.view.HalamanProfil
import com.dapurku.app.uicontroller.view.HalamanRegister
import com.dapurku.app.uicontroller.view.HalamanRiwayat
import com.dapurku.app.uicontroller.view.HalamanSplash

private const val GRAF_AUTH = "graf_auth"
private const val GRAF_UTAMA = "graf_utama"

private data class DestinasiBottomBar(
    val route: String,
    val titleRes: Int,
    val ikon: ImageVector
)

private val daftarDestinasiBottomBar = listOf(
    DestinasiBottomBar(DestinasiBeranda.route, DestinasiBeranda.titleRes, Icons.Filled.Home),
    DestinasiBottomBar(DestinasiBahan.route, DestinasiBahan.titleRes, Icons.Filled.Kitchen),
    DestinasiBottomBar(DestinasiBelanja.route, DestinasiBelanja.titleRes, Icons.Filled.ShoppingCart),
    DestinasiBottomBar(DestinasiRiwayat.route, DestinasiRiwayat.titleRes, Icons.Filled.History),
    DestinasiBottomBar(DestinasiProfil.route, DestinasiProfil.titleRes, Icons.Filled.Person)
)

private fun NavHostController.pindahKeUtama(route: String) {
    navigate(route) {
        popUpTo(DestinasiBeranda.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun DapurkuApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val routeSekarang = backStackEntry?.destination?.route
    val tampilBottomBar = daftarDestinasiBottomBar.any { it.route == routeSekarang }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (tampilBottomBar) {
                NavigationBar {
                    daftarDestinasiBottomBar.forEach { tujuan ->
                        NavigationBarItem(
                            selected = routeSekarang == tujuan.route,
                            onClick = { navController.pindahKeUtama(tujuan.route) },
                            icon = {
                                Icon(
                                    imageVector = tujuan.ikon,
                                    contentDescription = stringResource(tujuan.titleRes)
                                )
                            },
                            label = { Text(stringResource(tujuan.titleRes)) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        // Responsif (SRS 4.1): pada lebar kelas menengah ke atas (>= 600dp,
        // ambang WindowWidthSizeClass.Medium) lebar konten dibatasi 720dp
        // dan ditengahkan, agar form dan daftar tetap terbaca di tablet
        // atau lanskap lebar. Pada ponsel compact lebar tetap penuh.
        BoxWithConstraints(
            modifier = Modifier
                .padding(bottom = paddingValues.calculateBottomPadding())
                .fillMaxSize()
        ) {
            val lebarTerbatas = maxWidth >= 600.dp
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                HostNavigasi(
                    navController = navController,
                    modifier = if (lebarTerbatas) {
                        Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxHeight()
                    } else {
                        Modifier.fillMaxSize()
                    }
                )
            }
        }
    }
}

// Dua graf navigasi sesuai SRS 4.1: graf autentikasi (Splash, Login,
// Register) terpisah dari graf utama (bottom bar 5 item + layar turunannya).
@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = GRAF_AUTH,
        modifier = modifier
    ) {
        navigation(route = GRAF_AUTH, startDestination = DestinasiSplash.route) {
            composable(DestinasiSplash.route) {
                HalamanSplash(
                    onSudahLogin = {
                        navController.navigate(GRAF_UTAMA) {
                            popUpTo(GRAF_AUTH) { inclusive = true }
                        }
                    },
                    onBelumLogin = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(DestinasiSplash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(DestinasiLogin.route) {
                HalamanLogin(
                    onBerhasilLogin = {
                        navController.navigate(GRAF_UTAMA) {
                            popUpTo(GRAF_AUTH) { inclusive = true }
                        }
                    },
                    onKeRegister = {
                        navController.navigate(DestinasiRegister.route)
                    }
                )
            }
            composable(DestinasiRegister.route) {
                HalamanRegister(
                    onBerhasilRegister = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(DestinasiRegister.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onKembali = { navController.popBackStack() }
                )
            }
        }
        navigation(route = GRAF_UTAMA, startDestination = DestinasiBeranda.route) {
            composable(DestinasiBeranda.route) {
                HalamanBeranda(
                    onLogout = {
                        navController.navigate(GRAF_AUTH) {
                            popUpTo(GRAF_UTAMA) { inclusive = true }
                        }
                    },
                    onKeBahan = { navController.pindahKeUtama(DestinasiBahan.route) }
                )
            }
            composable(DestinasiBahan.route) {
                HalamanBahan(
                    onKeKategori = { navController.navigate(DestinasiKategori.route) },
                    onTambahBahan = {
                        navController.navigate("${DestinasiFormBahan.route}/${DestinasiFormBahan.ID_BARU}")
                    },
                    onUbahBahan = { id ->
                        navController.navigate("${DestinasiFormBahan.route}/$id")
                    }
                )
            }
            composable(DestinasiBelanja.route) {
                HalamanBelanja(
                    onKeDetailDaftar = { id ->
                        navController.navigate("${DestinasiDetailDaftar.route}/$id")
                    },
                    onTambahDaftar = {
                        navController.navigate("${DestinasiFormDaftar.route}/${DestinasiFormDaftar.ID_BARU}")
                    },
                    onBuatOtomatis = {
                        navController.navigate(DestinasiPratinjauOtomatis.route)
                    }
                )
            }
            composable(DestinasiRiwayat.route) {
                HalamanRiwayat(
                    onKeDetailRiwayat = { id ->
                        navController.navigate("${DestinasiDetailRiwayat.route}/$id")
                    },
                    onBuatManual = {
                        navController.navigate("${DestinasiFormRiwayat.route}/${DestinasiFormRiwayat.ID_MANUAL}")
                    }
                )
            }
            composable(DestinasiProfil.route) {
                HalamanProfil(
                    onLogout = {
                        navController.navigate(GRAF_AUTH) {
                            popUpTo(GRAF_UTAMA) { inclusive = true }
                        }
                    }
                )
            }
            composable(DestinasiKategori.route) {
                HalamanKategori(
                    onKembali = { navController.popBackStack() }
                )
            }
            composable(
                DestinasiFormBahan.routeWithArgs,
                arguments = listOf(navArgument(DestinasiFormBahan.itemIdArg) {
                    type = NavType.IntType
                })
            ) { backStackEntry ->
                val bahanId = backStackEntry.arguments
                    ?.getInt(DestinasiFormBahan.itemIdArg)
                    ?: DestinasiFormBahan.ID_BARU
                HalamanFormBahan(
                    bahanId = bahanId,
                    onKembali = { navController.popBackStack() },
                    onKeKategori = { navController.navigate(DestinasiKategori.route) }
                )
            }
            composable(
                DestinasiFormDaftar.routeWithArgs,
                arguments = listOf(navArgument(DestinasiFormDaftar.itemIdArg) {
                    type = NavType.IntType
                })
            ) { backStackEntry ->
                val daftarId = backStackEntry.arguments
                    ?.getInt(DestinasiFormDaftar.itemIdArg)
                    ?: DestinasiFormDaftar.ID_BARU
                HalamanFormDaftar(
                    daftarId = daftarId,
                    onKembali = { navController.popBackStack() },
                    onBerhasilBuat = { baruId ->
                        navController.navigate("${DestinasiDetailDaftar.route}/$baruId") {
                            popUpTo(DestinasiFormDaftar.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(
                DestinasiDetailDaftar.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDetailDaftar.itemIdArg) {
                    type = NavType.IntType
                })
            ) { backStackEntry ->
                val daftarId = backStackEntry.arguments
                    ?.getInt(DestinasiDetailDaftar.itemIdArg)
                    ?: DestinasiFormDaftar.ID_BARU
                HalamanDetailDaftar(
                    daftarId = daftarId,
                    onKembali = { navController.popBackStack() },
                    onUbahDaftar = { id ->
                        navController.navigate("${DestinasiFormDaftar.route}/$id")
                    },
                    onTambahItem = { idDaftar ->
                        navController.navigate(
                            "${DestinasiFormItem.route}/$idDaftar/${DestinasiFormItem.ID_BARU}"
                        )
                    },
                    onUbahItem = { itemId ->
                        navController.navigate(
                            "${DestinasiFormItem.route}/$daftarId/$itemId"
                        )
                    },
                    onBuatRiwayat = { idDaftar ->
                        navController.navigate("${DestinasiFormRiwayat.route}/$idDaftar")
                    }
                )
            }
            composable(DestinasiPratinjauOtomatis.route) {
                HalamanPratinjauOtomatis(
                    onKembali = { navController.popBackStack() },
                    onBerhasilBuat = { baruId ->
                        navController.navigate("${DestinasiDetailDaftar.route}/$baruId") {
                            popUpTo(DestinasiPratinjauOtomatis.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onSelesaiTanpaDaftarBaru = { navController.popBackStack() }
                )
            }
            composable(
                DestinasiFormItem.routeWithArgs,
                arguments = listOf(
                    navArgument(DestinasiFormItem.daftarIdArg) { type = NavType.IntType },
                    navArgument(DestinasiFormItem.itemIdArg) { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val daftarId = backStackEntry.arguments
                    ?.getInt(DestinasiFormItem.daftarIdArg)
                    ?: DestinasiFormDaftar.ID_BARU
                val itemId = backStackEntry.arguments
                    ?.getInt(DestinasiFormItem.itemIdArg)
                    ?: DestinasiFormItem.ID_BARU
                HalamanFormItem(
                    daftarId = daftarId,
                    itemId = itemId,
                    onKembali = { navController.popBackStack() }
                )
            }
            composable(
                DestinasiDetailRiwayat.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDetailRiwayat.itemIdArg) {
                    type = NavType.IntType
                })
            ) { backStackEntry ->
                val riwayatId = backStackEntry.arguments
                    ?.getInt(DestinasiDetailRiwayat.itemIdArg)
                    ?: -1
                HalamanDetailRiwayat(
                    riwayatId = riwayatId,
                    onKembali = { navController.popBackStack() }
                )
            }
            composable(
                DestinasiFormRiwayat.routeWithArgs,
                arguments = listOf(navArgument(DestinasiFormRiwayat.daftarIdArg) {
                    type = NavType.IntType
                })
            ) { backStackEntry ->
                val daftarId = backStackEntry.arguments
                    ?.getInt(DestinasiFormRiwayat.daftarIdArg)
                    ?: DestinasiFormRiwayat.ID_MANUAL
                HalamanFormRiwayat(
                    daftarId = daftarId,
                    onKembali = { navController.popBackStack() },
                    onBerhasil = { baruId ->
                        navController.navigate("${DestinasiDetailRiwayat.route}/$baruId") {
                            popUpTo(DestinasiFormRiwayat.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
