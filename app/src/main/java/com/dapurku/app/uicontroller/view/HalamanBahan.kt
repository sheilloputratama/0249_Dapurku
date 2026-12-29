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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.dapurku.app.uicontroller.viewmodel.BahanViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel
import kotlinx.coroutines.delay

// Layar 05 SRS: daftar bahan dengan pencarian, filter status/kategori,
// dan penanda visual status stok otomatis.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBahan(
    onKeKategori: () -> Unit,
    onTambahBahan: () -> Unit,
    onUbahBahan: (Int) -> Unit,
    viewModel: BahanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var query by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var kategoriId by remember { mutableStateOf<Int?>(null) }
    var urut by remember { mutableStateOf("nama") }
    var urutanDesc by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.muatKategori()
    }
    LaunchedEffect(query, status, kategoriId, urut, urutanDesc) {
        delay(300)
        viewModel.muat(
            q = query,
            status = status,
            kategoriId = kategoriId,
            sort = urut,
            order = if (urutanDesc) "desc" else "asc"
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
                judul = "Bahan",
                actions = {
                    IconButton(onClick = onKeKategori) {
                        Icon(Icons.Filled.Category, contentDescription = "Kategori Bahan")
                    }
                    IconButton(
                        onClick = {
                            viewModel.muat(
                                query, status, kategoriId, urut,
                                if (urutanDesc) "desc" else "asc"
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
            FloatingActionButton(onClick = onTambahBahan) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah bahan")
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
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari bahan") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Cari bahan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    listOf(
                        null to "Semua",
                        "aman" to "Aman",
                        "menipis" to "Menipis",
                        "habis" to "Habis"
                    )
                ) { (nilai, label) ->
                    FilterChip(
                        selected = status == nilai,
                        onClick = { status = nilai },
                        label = { Text(label) }
                    )
                }
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = kategoriId == null,
                        onClick = { kategoriId = null },
                        label = { Text("Semua Kategori") }
                    )
                }
                items(viewModel.daftarKategori, key = { it.id }) { kategori ->
                    FilterChip(
                        selected = kategoriId == kategori.id,
                        onClick = { kategoriId = kategori.id },
                        label = { Text(kategori.nama) }
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Urutkan:",
                    style = MaterialTheme.typography.labelLarge
                )
                FilterChip(
                    selected = urut == "nama",
                    onClick = { urut = "nama" },
                    label = { Text("Nama") }
                )
                FilterChip(
                    selected = urut == "jumlah",
                    onClick = { urut = "jumlah" },
                    label = { Text("Jumlah") }
                )
                TextButton(onClick = { urutanDesc = !urutanDesc }) {
                    Text(
                        if (urut == "nama") {
                            if (urutanDesc) "Z-A" else "A-Z"
                        } else {
                            if (urutanDesc) "Terbesar" else "Terkecil"
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            when {
                viewModel.loading && viewModel.daftar.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                }

                !viewModel.loading && viewModel.daftar.isEmpty() -> {
                    val pesanGagal = viewModel.errorMuat
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (pesanGagal != null) {
                            Text(
                                text = pesanGagal,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = {
                                viewModel.muat(
                                    q = query,
                                    status = status,
                                    kategoriId = kategoriId,
                                    sort = urut,
                                    order = if (urutanDesc) "desc" else "asc"
                                )
                            }) {
                                Text("Coba Lagi")
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Category,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Belum ada bahan, tambahkan bahan pertama Anda",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = onTambahBahan) {
                                Text("Tambah Bahan")
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(viewModel.daftar, key = { it.id }) { bahan ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUbahBahan(bahan.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bahan.nama,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${bahan.kategori?.nama ?: "-"} • ${formatAngka(bahan.jumlah)} ${bahan.satuan} • min. ${formatAngka(bahan.stokMinimum)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusStokBadge(status = bahan.statusStok)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
