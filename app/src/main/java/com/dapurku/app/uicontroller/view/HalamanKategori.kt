package com.dapurku.app.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dapurku.app.modeldata.KategoriDto
import com.dapurku.app.modeldata.KategoriRequest
import com.dapurku.app.uicontroller.viewmodel.KategoriViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel
import kotlinx.coroutines.delay

// Layar 07 SRS: CRUDS kategori bahan dengan pencarian (debounce 300 ms),
// form dialog tambah/ubah, dan konfirmasi hapus.
@Composable
fun HalamanKategori(
    onKembali: () -> Unit,
    viewModel: KategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var query by remember { mutableStateOf("") }
    var tampilForm by remember { mutableStateOf(false) }
    var kategoriDiubah by remember { mutableStateOf<KategoriDto?>(null) }
    var kategoriDihapus by remember { mutableStateOf<KategoriDto?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(query) {
        delay(300)
        viewModel.muat(query)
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
        topBar = { DapurkuTopBar(judul = "Kategori Bahan", onKembali = onKembali) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    kategoriDiubah = null
                    tampilForm = true
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah kategori")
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
                label = { Text("Cari kategori") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Cari kategori") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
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
                            .padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Category,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (pesanGagal != null) {
                            Text(
                                text = pesanGagal,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = { viewModel.muat(query) }) {
                                Text("Coba Lagi")
                            }
                        } else {
                            Text(
                                text = "Belum ada kategori. Tekan tombol + untuk membuat kategori pertama.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.daftar, key = { it.id }) { kategori ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(parseWarna(kategori.warna), CircleShape)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                text = kategori.nama,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!kategori.deskripsi.isNullOrBlank()) {
                                Text(
                                    text = kategori.deskripsi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${kategori.jumlahBahan} bahan • urutan ${kategori.urutan}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                kategoriDiubah = kategori
                                tampilForm = true
                            }
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Ubah kategori")
                        }
                        IconButton(onClick = { kategoriDihapus = kategori }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Hapus kategori",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    if (tampilForm) {
        FormKategoriDialog(
            awal = kategoriDiubah,
            menyimpan = viewModel.menyimpan,
            onBatal = { tampilForm = false },
            onSimpan = { request ->
                if (kategoriDiubah == null) {
                    viewModel.tambah(request) { tampilForm = false }
                } else {
                    viewModel.ubah(kategoriDiubah!!.id, request) { tampilForm = false }
                }
            }
        )
    }

    kategoriDihapus?.let { kategori ->
        AlertDialog(
            onDismissRequest = { kategoriDihapus = null },
            title = { Text("Hapus Kategori?") },
            text = {
                Text(
                    "Hapus kategori “${kategori.nama}”? Kategori yang masih memiliki bahan tidak dapat dihapus."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = rememberOnline(),
                    onClick = {
                        kategoriDihapus = null
                        viewModel.hapus(kategori.id) {}
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { kategoriDihapus = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun FormKategoriDialog(
    awal: KategoriDto?,
    menyimpan: Boolean,
    onBatal: () -> Unit,
    onSimpan: (KategoriRequest) -> Unit
) {
    var nama by remember { mutableStateOf(awal?.nama.orEmpty()) }
    var deskripsi by remember { mutableStateOf(awal?.deskripsi.orEmpty()) }
    var warna by remember { mutableStateOf(awal?.warna ?: "#4CAF50") }
    var ikon by remember { mutableStateOf(awal?.ikon.orEmpty()) }
    var urutanText by remember { mutableStateOf((awal?.urutan ?: 0).toString()) }
    var pesanValidasi by remember { mutableStateOf<String?>(null) }
    var namaError by remember { mutableStateOf<String?>(null) }
    var warnaError by remember { mutableStateOf<String?>(null) }
    var urutanError by remember { mutableStateOf<String?>(null) }
    val atribut = remember {
        mutableStateListOf<Pair<String, String>>().apply {
            addAll(awal?.atributTambahan.kePasangan().orEmpty())
        }
    }

    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(if (awal == null) "Tambah Kategori" else "Ubah Kategori") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        namaError = null
                    },
                    label = { Text("Nama (wajib, unik)") },
                    singleLine = true,
                    isError = namaError != null,
                    supportingText = { namaError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = warna,
                        onValueChange = {
                            warna = it
                            warnaError = null
                        },
                        label = { Text("Warna (#RRGGBB)") },
                        singleLine = true,
                        isError = warnaError != null,
                        supportingText = { warnaError?.let { pesan -> Text(pesan) } },
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(parseWarna(warna), CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    )
                }
                OutlinedTextField(
                    value = ikon,
                    onValueChange = { ikon = it },
                    label = { Text("Ikon") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = urutanText,
                    onValueChange = {
                        urutanText = it.filter { c -> c.isDigit() }
                        urutanError = null
                    },
                    label = { Text("Urutan tampilan") },
                    singleLine = true,
                    isError = urutanError != null,
                    supportingText = { urutanError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                AtributDinamisEditor(
                    atribut = atribut,
                    onTambah = { atribut.add("" to "") },
                    onHapus = { indeks -> atribut.removeAt(indeks) },
                    onUbahKunci = { indeks, nilai -> atribut[indeks] = nilai to atribut[indeks].second },
                    onUbahNilai = { indeks, nilai -> atribut[indeks] = atribut[indeks].first to nilai }
                )
                pesanValidasi?.let { pesan ->
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !menyimpan && rememberOnline(),
                onClick = {
                    val urutan = urutanText.toIntOrNull()
                    namaError = when {
                        nama.isBlank() -> "Nama kategori wajib diisi"
                        adaAngka(nama) -> "Nama kategori tidak boleh mengandung angka"
                        else -> null
                    }
                    warnaError = if (!Regex("^#[0-9A-Fa-f]{6}$").matches(warna.trim())) {
                        "Format warna harus seperti #4CAF50"
                    } else {
                        null
                    }
                    urutanError = if (urutan == null) {
                        "Urutan tampilan harus berupa angka"
                    } else {
                        null
                    }
                    pesanValidasi = if (atribut.any { it.first.isBlank() && it.second.isNotBlank() }) {
                        "Kunci atribut dinamis tidak boleh kosong"
                    } else {
                        null
                    }
                    if (namaError == null && warnaError == null && urutanError == null &&
                        pesanValidasi == null
                    ) {
                        onSimpan(
                            KategoriRequest(
                                nama = nama.trim(),
                                deskripsi = deskripsi.ifBlank { null },
                                warna = warna.trim(),
                                ikon = ikon.ifBlank { null },
                                urutan = urutan!!,
                                atributTambahan = atribut.kePeta()
                            )
                        )
                    }
                }
            ) {
                Text(if (awal == null) "Simpan" else "Ubah")
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !menyimpan) {
                Text("Batal")
            }
        }
    )
}

fun parseWarna(hex: String?): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex ?: "#4CAF50"))
    } catch (e: Exception) {
        Color.Gray
    }
}
