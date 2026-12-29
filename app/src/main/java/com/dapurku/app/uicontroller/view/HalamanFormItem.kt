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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dapurku.app.modeldata.ItemRequest
import com.dapurku.app.uicontroller.viewmodel.BelanjaViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel

private fun parseItemAngka(teks: String): Double? {
    return teks.trim().replace(",", ".").toDoubleOrNull()
}

// Layar 11 SRS: tambah/ubah item belanja (itemId = -1 untuk baru),
// bisa dari bahan terdaftar atau item bebas.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanFormItem(
    daftarId: Int,
    itemId: Int,
    onKembali: () -> Unit,
    viewModel: BelanjaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val modeBaru = itemId <= 0
    var dariBahan by remember { mutableStateOf(true) }
    var bahanIdPilihan by remember { mutableStateOf<Int?>(null) }
    var namaItem by remember { mutableStateOf("") }
    var jumlahText by remember { mutableStateOf("") }
    var satuan by remember { mutableStateOf("") }
    var hargaText by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var pesanValidasi by remember { mutableStateOf<String?>(null) }
    var bahanError by remember { mutableStateOf<String?>(null) }
    var namaError by remember { mutableStateOf<String?>(null) }
    var jumlahError by remember { mutableStateOf<String?>(null) }
    var satuanError by remember { mutableStateOf<String?>(null) }
    var hargaError by remember { mutableStateOf<String?>(null) }
    var sudahDiisi by remember { mutableStateOf(false) }
    val atribut = remember { mutableStateListOf<Pair<String, String>>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val online = rememberOnline()

    LaunchedEffect(Unit) {
        viewModel.bersihkanPesan()
        viewModel.muatBahanPilihan()
        if (!modeBaru) {
            viewModel.muatItem(itemId)
        }
    }
    LaunchedEffect(viewModel.itemDetail) {
        val d = viewModel.itemDetail
        if (d != null && d.id == itemId && !sudahDiisi) {
            namaItem = d.namaItem
            bahanIdPilihan = d.bahanId
            dariBahan = d.bahanId != null
            jumlahText = if (d.jumlah == d.jumlah.toLong().toDouble()) {
                d.jumlah.toLong().toString()
            } else {
                d.jumlah.toString()
            }
            satuan = d.satuan
            hargaText = d.hargaEstimasi?.let {
                if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString()
            }.orEmpty()
            catatan = d.catatan.orEmpty()
            atribut.clear()
            atribut.addAll(d.atributTambahan.kePasangan())
            sudahDiisi = true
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
                judul = if (modeBaru) "Tambah Item" else "Ubah Item",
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
            if (!modeBaru && viewModel.itemDetail == null) {
                val pesanGagal = viewModel.errorMuat
                if (pesanGagal != null) {
                    Text(
                        text = pesanGagal,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { viewModel.muatItem(itemId) }) {
                        Text("Coba Lagi")
                    }
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
            Text(text = "Sumber item", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = dariBahan,
                    onClick = { dariBahan = true },
                    label = { Text("Dari bahan") }
                )
                FilterChip(
                    selected = !dariBahan,
                    onClick = {
                        dariBahan = false
                        bahanError = null
                    },
                    label = { Text("Item bebas") }
                )
            }
            if (dariBahan) {
                if (viewModel.bahanPilihan.isEmpty()) {
                    Text(
                        text = "Belum ada bahan terdaftar. Tambahkan bahan dulu di tab Bahan, atau pilih Item bebas.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(viewModel.bahanPilihan, key = { it.id }) { bahan ->
                            FilterChip(
                                selected = bahanIdPilihan == bahan.id,
                                onClick = {
                                    bahanIdPilihan = bahan.id
                                    bahanError = null
                                    namaItem = bahan.nama
                                    namaError = null
                                    satuan = bahan.satuan
                                    satuanError = null
                                },
                                label = { Text(bahan.nama) }
                            )
                        }
                    }
                }
            }
            bahanError?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            OutlinedTextField(
                value = namaItem,
                onValueChange = {
                    namaItem = it
                    namaError = null
                },
                label = { Text("Nama item") },
                singleLine = true,
                isError = namaError != null,
                supportingText = { namaError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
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
                    supportingText = { jumlahError?.let { pesan -> Text(pesan) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = satuan,
                    onValueChange = {
                        satuan = it
                        satuanError = null
                    },
                    label = { Text("Satuan") },
                    singleLine = true,
                    isError = satuanError != null,
                    supportingText = { satuanError?.let { pesan -> Text(pesan) } },
                    modifier = Modifier.weight(1f)
                )
            }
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
                value = hargaText,
                onValueChange = {
                    hargaText = it
                    hargaError = null
                },
                label = { Text("Harga estimasi (opsional)") },
                isError = hargaError != null,
                supportingText = {
                    if (hargaError != null) {
                        Text(hargaError!!)
                    } else {
                        Text("Harga per satuan dalam Rupiah, contoh 5000")
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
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
                    val jumlah = parseItemAngka(jumlahText)
                    val harga = if (hargaText.isBlank()) null else parseItemAngka(hargaText)
                    bahanError = if (dariBahan && bahanIdPilihan == null) {
                        "Pilih bahan terlebih dahulu, atau pilih Item bebas"
                    } else {
                        null
                    }
                    namaError = when {
                        namaItem.isBlank() -> "Nama item wajib diisi"
                        adaAngka(namaItem) -> "Nama item tidak boleh mengandung angka"
                        else -> null
                    }
                    jumlahError = if (jumlah == null || jumlah <= 0) {
                        "Jumlah harus lebih besar dari 0"
                    } else {
                        null
                    }
                    satuanError = if (satuan.isBlank()) "Satuan wajib diisi" else null
                    hargaError = if (hargaText.isNotBlank() && (harga == null || harga < 0)) {
                        "Harga estimasi tidak boleh negatif"
                    } else {
                        null
                    }
                    pesanValidasi = if (atribut.any { it.first.isBlank() && it.second.isNotBlank() }) {
                        "Kunci atribut dinamis tidak boleh kosong"
                    } else {
                        null
                    }
                    if (bahanError == null && namaError == null && jumlahError == null &&
                        satuanError == null && hargaError == null && pesanValidasi == null
                    ) {
                        val request = ItemRequest(
                            daftarId = daftarId,
                            bahanId = if (dariBahan) bahanIdPilihan else null,
                            namaItem = namaItem.trim(),
                            jumlah = jumlah!!,
                            satuan = satuan.trim(),
                            hargaEstimasi = harga,
                            catatan = catatan.ifBlank { null },
                            atributTambahan = atribut.kePeta()
                        )
                        if (modeBaru) {
                            viewModel.tambahItem(request) { onKembali() }
                        } else {
                            viewModel.ubahItem(itemId, request) { onKembali() }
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
                Text(if (modeBaru) "Simpan Item" else "Simpan Perubahan")
            }
            if (!online) {
                Text(
                    text = "Aksi simpan dinonaktifkan karena perangkat sedang luring.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
