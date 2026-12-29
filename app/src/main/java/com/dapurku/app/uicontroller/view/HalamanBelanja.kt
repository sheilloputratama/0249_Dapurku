package com.dapurku.app.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dapurku.app.uicontroller.viewmodel.BelanjaViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate

// Layar 08 SRS: daftar belanja dengan pencarian, filter status,
// tombol buat otomatis, dan kartu progres tiap daftar.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBelanja(
    onKeDetailDaftar: (Int) -> Unit,
    onTambahDaftar: () -> Unit,
    onBuatOtomatis: () -> Unit,
    viewModel: BelanjaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var query by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var dariTanggal by remember { mutableStateOf<LocalDate?>(null) }
    var sampaiTanggal by remember { mutableStateOf<LocalDate?>(null) }
    val rentangTanggalSalah = dariTanggal != null && sampaiTanggal != null &&
        dariTanggal!!.isAfter(sampaiTanggal)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(query, status, dariTanggal, sampaiTanggal) {
        if (rentangTanggalSalah) return@LaunchedEffect
        delay(300)
        viewModel.muatDaftar(
            q = query,
            status = status,
            from = dariTanggal?.toString(),
            to = sampaiTanggal?.toString()
        )
    }
    LaunchedEffect(viewModel.pesanSukses) {
        val pesan = viewModel.pesanSukses
        if (pesan != null) {
            snackbarHostState.showSnackbar(pesan)
            viewModel.bersihkanPesan()
        }
    }
    LaunchedEffect(viewModel.pesanError) {
        val pesan = viewModel.pesanError
        if (pesan != null) {
            snackbarHostState.showSnackbar(pesan)
            viewModel.bersihkanPesan()
        }
    }

    Scaffold(
        topBar = {
            DapurkuTopBar(
                judul = "Belanja",
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.muatDaftar(
                                query, status,
                                dariTanggal?.toString(),
                                sampaiTanggal?.toString()
                            )
                        }
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambahDaftar) {
                Icon(Icons.Filled.Add, contentDescription = "Buat daftar baru")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            BannerLuring()
            if (!rememberOnline()) Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBuatOtomatis,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Text("  Buat Daftar Otomatis")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari daftar belanja") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Cari daftar belanja") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                items(
                    listOf(
                        null to "Semua",
                        "draft" to "Draft",
                        "aktif" to "Aktif",
                        "selesai" to "Selesai"
                    )
                ) { (nilai, label) ->
                    FilterChip(
                        selected = status == nilai,
                        onClick = { status = nilai },
                        label = { Text(label) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TanggalField(
                    label = "Dari tanggal",
                    tanggal = dariTanggal,
                    onPilih = { dariTanggal = it },
                    onKosongkan = { dariTanggal = null },
                    modifier = Modifier.weight(1f)
                )
                TanggalField(
                    label = "Sampai tanggal",
                    tanggal = sampaiTanggal,
                    onPilih = { sampaiTanggal = it },
                    onKosongkan = { sampaiTanggal = null },
                    modifier = Modifier.weight(1f)
                )
            }
            if (rentangTanggalSalah) {
                Text(
                    text = "Tanggal Dari tidak boleh setelah tanggal Sampai",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            when {
                viewModel.loading && viewModel.daftar.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                }

                !viewModel.loading && viewModel.daftar.isEmpty() -> {
                    val pesanGagal = viewModel.errorMuat
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (pesanGagal != null) {
                            Text(
                                text = pesanGagal,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = {
                                viewModel.muatDaftar(
                                    query, status,
                                    dariTanggal?.toString(),
                                    sampaiTanggal?.toString()
                                )
                            }) {
                                Text("Coba Lagi")
                            }
                        } else {
                            Text(
                                text = "Belum ada daftar belanja. Buat daftar manual atau otomatis dari bahan yang menipis.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(viewModel.daftar, key = { it.id }) { daftar ->
                            androidx.compose.material3.Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onKeDetailDaftar(daftar.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = daftar.nama,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = daftar.tanggalRencana?.let { formatTanggalIso(it) }
                                                ?: "Tanpa tanggal rencana",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${if (daftar.sumber == "otomatis") "Otomatis" else "Manual"} • ${daftar.itemTercentang}/${daftar.jumlahItem} tercentang • ${formatRupiah(daftar.totalEstimasi)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusDaftarBadge(status = daftar.status)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
