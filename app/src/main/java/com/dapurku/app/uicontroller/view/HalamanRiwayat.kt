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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dapurku.app.uicontroller.viewmodel.RiwayatViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate

// Layar 13 SRS: daftar riwayat belanja, ringkasan pengeluaran bulanan,
// pencarian, dan filter rentang nominal.
@Composable
fun HalamanRiwayat(
    onKeDetailRiwayat: (Int) -> Unit,
    onBuatManual: () -> Unit,
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var query by remember { mutableStateOf("") }
    var toko by remember { mutableStateOf("") }
    var totalMinText by remember { mutableStateOf("") }
    var totalMaxText by remember { mutableStateOf("") }
    var dariTanggal by remember { mutableStateOf<LocalDate?>(null) }
    var sampaiTanggal by remember { mutableStateOf<LocalDate?>(null) }
    val rentangTanggalSalah = dariTanggal != null && sampaiTanggal != null &&
        dariTanggal!!.isAfter(sampaiTanggal)
    val snackbarHostState = remember { SnackbarHostState() }
    val online = rememberOnline()

    fun muatSekarang() {
        viewModel.muat(
            q = query,
            totalMin = totalMinText.trim().replace(",", ".").toDoubleOrNull(),
            totalMax = totalMaxText.trim().replace(",", ".").toDoubleOrNull(),
            from = dariTanggal?.toString(),
            to = sampaiTanggal?.toString(),
            toko = toko
        )
    }

    LaunchedEffect(query, toko, totalMinText, totalMaxText, dariTanggal, sampaiTanggal) {
        if (rentangTanggalSalah) return@LaunchedEffect
        delay(300)
        muatSekarang()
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
                judul = "Riwayat",
                actions = {
                    IconButton(onClick = { muatSekarang() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onBuatManual) {
                Icon(Icons.Filled.Add, contentDescription = "Catat riwayat manual")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }
            item { BannerLuring() }
            viewModel.ringkasan?.let { ringkasan ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Pengeluaran Bulan Ini",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatRupiah(ringkasan.bulanIni),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${ringkasan.jumlahBelanjaBulanIni} transaksi • rata-rata ${formatRupiah(ringkasan.rataRataPerBelanja)}/belanja",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            ringkasan.tren.forEach { tren ->
                                Text(
                                    text = "${tren.bulan}: ${formatRupiah(tren.total)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Cari catatan riwayat") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Cari riwayat") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = toko,
                    onValueChange = { toko = it },
                    label = { Text("Filter toko") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Filter toko") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = totalMinText,
                        onValueChange = { totalMinText = it },
                        label = { Text("Total min. (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = totalMaxText,
                        onValueChange = { totalMaxText = it },
                        label = { Text("Total maks. (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TanggalField(
                        label = "Dari tanggal",
                        tanggal = dariTanggal,
                        onPilih = { dariTanggal = it },
                        onKosongkan = { dariTanggal = null },
                        maxDate = LocalDate.now(),
                        modifier = Modifier.weight(1f)
                    )
                    TanggalField(
                        label = "Sampai tanggal",
                        tanggal = sampaiTanggal,
                        onPilih = { sampaiTanggal = it },
                        onKosongkan = { sampaiTanggal = null },
                        maxDate = LocalDate.now(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (rentangTanggalSalah) {
                item {
                    Text(
                        text = "Tanggal Dari tidak boleh setelah tanggal Sampai",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            when {
                viewModel.loading && viewModel.daftar.isEmpty() -> {
                    item { CircularProgressIndicator(modifier = Modifier.padding(24.dp)) }
                }

                !viewModel.loading && viewModel.daftar.isEmpty() -> {
                    item {
                        val pesanGagal = viewModel.errorMuat
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (pesanGagal != null) {
                                Text(
                                    text = pesanGagal,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Button(onClick = { muatSekarang() }) {
                                    Text("Coba Lagi")
                                }
                            } else {
                                Text(
                                    text = "Belum ada riwayat belanja. Selesaikan daftar belanja lalu buat riwayatnya, atau catat secara manual lewat tombol +.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
            items(viewModel.daftar, key = { it.id }) { riwayat ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onKeDetailRiwayat(riwayat.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = riwayat.toko ?: "Tanpa nama toko",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = formatTanggalIso(riwayat.tanggalBelanja),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatRupiah(riwayat.totalBiaya),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (!riwayat.catatan.isNullOrBlank()) {
                            Text(
                                text = riwayat.catatan,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
