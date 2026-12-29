package com.dapurku.app.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dapurku.app.modeldata.BahanRequest
import com.dapurku.app.uicontroller.viewmodel.BahanViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel

// Angka untuk isian form selalu memakai titik desimal agar mudah di-parse.
private fun formatEditAngka(nilai: Double): String {
    return if (nilai == nilai.toLong().toDouble()) {
        nilai.toLong().toString()
    } else {
        nilai.toString()
    }
}

private fun parseAngka(teks: String): Double? {
    return teks.trim().replace(",", ".").toDoubleOrNull()
}

// Layar 06 SRS: tambah/ubah bahan (bahanId = -1 untuk tambah baru),
// termasuk penyesuaian stok cepat dan atribut dinamis pada mode ubah.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanFormBahan(
    bahanId: Int,
    onKembali: () -> Unit,
    onKeKategori: () -> Unit = {},
    viewModel: BahanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val modeBaru = bahanId <= 0
    var nama by remember { mutableStateOf("") }
    var kategoriId by remember { mutableStateOf<Int?>(null) }
    var jumlahText by remember { mutableStateOf("") }
    var satuan by remember { mutableStateOf("") }
    var stokMinText by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var deltaText by remember { mutableStateOf("") }
    var pesanValidasi by remember { mutableStateOf<String?>(null) }
    var namaError by remember { mutableStateOf<String?>(null) }
    var kategoriError by remember { mutableStateOf<String?>(null) }
    var jumlahError by remember { mutableStateOf<String?>(null) }
    var satuanError by remember { mutableStateOf<String?>(null) }
    var stokMinError by remember { mutableStateOf<String?>(null) }
    var tampilDialogHapus by remember { mutableStateOf(false) }
    var sudahDiisiDariDetail by remember { mutableStateOf(false) }
    val atribut = remember { mutableStateListOf<Pair<String, String>>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val online = rememberOnline()

    LaunchedEffect(Unit) {
        viewModel.bersihkanPesan()
        viewModel.muatKategori()
        if (!modeBaru) {
            viewModel.muatDetail(bahanId)
        }
    }
    LaunchedEffect(viewModel.daftarKategori) {
        if (modeBaru && kategoriId == null && viewModel.daftarKategori.isNotEmpty()) {
            kategoriId = viewModel.daftarKategori.first().id
        }
    }
    LaunchedEffect(viewModel.detail) {
        val d = viewModel.detail
        if (d != null && d.id == bahanId && !sudahDiisiDariDetail) {
            nama = d.nama
            kategoriId = d.kategoriId
            jumlahText = formatEditAngka(d.jumlah)
            satuan = d.satuan
            stokMinText = formatEditAngka(d.stokMinimum)
            catatan = d.catatan.orEmpty()
            atribut.clear()
            atribut.addAll(d.atributTambahan.kePasangan())
            sudahDiisiDariDetail = true
        }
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

    fun validasiDanRequest(): BahanRequest? {
        val jumlah = parseAngka(jumlahText)
        val stokMin = parseAngka(stokMinText)
        namaError = when {
            nama.isBlank() -> "Nama bahan wajib diisi"
            adaAngka(nama) -> "Nama bahan tidak boleh mengandung angka"
            else -> null
        }
        kategoriError = if (kategoriId == null) "Pilih kategori bahan terlebih dahulu" else null
        jumlahError = if (jumlah == null || jumlah < 0) {
            "Jumlah harus berupa angka nol atau lebih"
        } else {
            null
        }
        satuanError = if (satuan.isBlank()) "Satuan wajib diisi" else null
        stokMinError = if (stokMin == null || stokMin < 0) {
            "Stok minimum harus berupa angka nol atau lebih"
        } else {
            null
        }
        pesanValidasi = if (atribut.any { it.first.isBlank() && it.second.isNotBlank() }) {
            "Kunci atribut dinamis tidak boleh kosong"
        } else {
            null
        }
        if (namaError != null || kategoriError != null || jumlahError != null ||
            satuanError != null || stokMinError != null || pesanValidasi != null
        ) {
            return null
        }
        return BahanRequest(
            kategoriId = kategoriId!!,
            nama = nama.trim(),
            jumlah = jumlah!!,
            satuan = satuan.trim(),
            stokMinimum = stokMin!!,
            catatan = catatan.ifBlank { null },
            atributTambahan = atribut.kePeta()
        )
    }

    Scaffold(
        topBar = {
            DapurkuTopBar(
                judul = if (modeBaru) "Tambah Bahan" else "Ubah Bahan",
                onKembali = onKembali
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            BannerLuring()
            if (!modeBaru && viewModel.detail == null) {
                val pesanGagal = viewModel.errorMuat
                if (pesanGagal != null) {
                    Text(
                        text = pesanGagal,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { viewModel.muatDetail(bahanId) }) {
                        Text("Coba Lagi")
                    }
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
            viewModel.detail?.let { detail ->
                if (detail.id == bahanId) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusStokBadge(status = detail.statusStok)
                        Text(
                            text = detail.kategori?.nama.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            OutlinedTextField(
                value = nama,
                onValueChange = {
                    nama = it
                    namaError = null
                },
                label = { Text("Nama bahan") },
                singleLine = true,
                isError = namaError != null,
                supportingText = { namaError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Kategori",
                style = MaterialTheme.typography.labelLarge
            )
            if (viewModel.daftarKategori.isEmpty()) {
                Text(
                    text = "Belum ada kategori.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onKeKategori) {
                    Text("Buat Kategori")
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewModel.daftarKategori, key = { it.id }) { kategori ->
                        FilterChip(
                            selected = kategoriId == kategori.id,
                            onClick = {
                                kategoriId = kategori.id
                                kategoriError = null
                            },
                            label = { Text(kategori.nama) }
                        )
                    }
                }
            }
            kategoriError?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = jumlahText,
                    onValueChange = {
                        jumlahText = it
                        jumlahError = null
                    },
                    label = { Text("Jumlah") },
                    singleLine = true,
                    isError = jumlahError != null,
                    supportingText = { jumlahError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stokMinText,
                    onValueChange = {
                        stokMinText = it
                        stokMinError = null
                    },
                    label = { Text("Stok minimum") },
                    singleLine = true,
                    isError = stokMinError != null,
                    supportingText = { stokMinError?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = satuan,
                onValueChange = {
                    satuan = it
                    satuanError = null
                },
                label = { Text("Satuan") },
                singleLine = true,
                isError = satuanError != null,
                supportingText = { satuanError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("gram", "kg", "ml", "liter", "pcs", "bungkus", "ikat", "butir")) { pilihan ->
                    FilterChip(
                        selected = satuan == pilihan,
                        onClick = {
                            satuan = pilihan
                            satuanError = null
                        },
                        label = { Text(pilihan) }
                    )
                }
            }
            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Catatan (opsional)") },
                minLines = 2,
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
            Button(
                onClick = {
                    val request = validasiDanRequest()
                    if (request != null) {
                        if (modeBaru) {
                            viewModel.tambah(request) { onKembali() }
                        } else {
                            viewModel.ubah(bahanId, request) { onKembali() }
                        }
                    }
                },
                enabled = !viewModel.menyimpan && online,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (viewModel.menyimpan) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                }
                Text(if (modeBaru) "Simpan Bahan" else "Simpan Perubahan")
            }
            if (!online) {
                Text(
                    text = "Aksi simpan dinonaktifkan karena perangkat sedang luring.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (!modeBaru) {
                Text(
                    text = "Penyesuaian Stok Cepat",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = deltaText,
                        onValueChange = { deltaText = it },
                        label = { Text("Delta stok (+/-)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            val delta = parseAngka(deltaText)
                            if (delta == null || delta == 0.0) {
                                pesanValidasi = "Isi delta stok terlebih dahulu (contoh: -1 atau 2)"
                            } else {
                                pesanValidasi = null
                                viewModel.sesuaikanStok(bahanId, -kotlin.math.abs(delta)) { terbaru ->
                                    jumlahText = formatEditAngka(terbaru.jumlah)
                                    deltaText = ""
                                }
                            }
                        },
                        enabled = !viewModel.menyimpan && online
                    ) {
                        Text("Kurangi")
                    }
                    OutlinedButton(
                        onClick = {
                            val delta = parseAngka(deltaText)
                            if (delta == null || delta == 0.0) {
                                pesanValidasi = "Isi delta stok terlebih dahulu (contoh: -1 atau 2)"
                            } else {
                                pesanValidasi = null
                                viewModel.sesuaikanStok(bahanId, kotlin.math.abs(delta)) { terbaru ->
                                    jumlahText = formatEditAngka(terbaru.jumlah)
                                    deltaText = ""
                                }
                            }
                        },
                        enabled = !viewModel.menyimpan && online
                    ) {
                        Text("Tambah")
                    }
                }
                OutlinedButton(
                    onClick = { tampilDialogHapus = true },
                    enabled = online,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hapus Bahan",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (tampilDialogHapus) {
        AlertDialog(
            onDismissRequest = { tampilDialogHapus = false },
            title = { Text("Hapus Bahan?") },
            text = {
                Text("Bahan hanya dapat dihapus bila stoknya 0. Referensi bahan pada item belanja akan dilepas.")
            },
            confirmButton = {
                TextButton(
                    enabled = online,
                    onClick = {
                        tampilDialogHapus = false
                        viewModel.hapus(bahanId) { onKembali() }
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogHapus = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
