package com.dapurku.app.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.dapurku.app.modeldata.RiwayatRequest
import com.dapurku.app.uicontroller.viewmodel.RiwayatViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel
import java.time.LocalDate

// Form riwayat: dari daftar selesai (daftarId > 0, total boleh kosong
// untuk dihitung otomatis dari item tercentang) atau manual (daftarId -1).
@Composable
fun HalamanFormRiwayat(
    daftarId: Int,
    onKembali: () -> Unit,
    onBerhasil: (Int) -> Unit,
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val dariDaftar = daftarId > 0
    var tanggal by remember { mutableStateOf(LocalDate.now()) }
    var totalText by remember { mutableStateOf("") }
    var toko by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var pesanValidasi by remember { mutableStateOf<String?>(null) }
    var totalError by remember { mutableStateOf<String?>(null) }
    var tokoError by remember { mutableStateOf<String?>(null) }
    val atribut = remember { mutableStateListOf<Pair<String, String>>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val online = rememberOnline()

    LaunchedEffect(Unit) {
        viewModel.bersihkanPesan()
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
                judul = if (dariDaftar) "Buat Riwayat Belanja" else "Catat Riwayat Manual",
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
            TanggalField(
                label = "Tanggal belanja",
                tanggal = tanggal,
                onPilih = { tanggal = it },
                maxDate = LocalDate.now(),
                supportingText = "Tanggal belanja maksimal hari ini",
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = totalText,
                onValueChange = {
                    totalText = it
                    totalError = null
                },
                label = { Text("Total biaya (Rp)") },
                isError = totalError != null,
                supportingText = {
                    if (totalError != null) {
                        Text(totalError!!)
                    } else {
                        Text(
                            if (dariDaftar) {
                                "Boleh dikosongkan: total dihitung dari item tercentang pada daftar."
                            } else {
                                "Wajib diisi untuk riwayat manual."
                            }
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = toko,
                onValueChange = {
                    toko = it
                    tokoError = null
                },
                label = { Text("Toko (opsional)") },
                singleLine = true,
                isError = tokoError != null,
                supportingText = { tokoError?.let { Text(it) } },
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
                    val total = totalText.trim().replace(",", ".").toDoubleOrNull()
                    tokoError = if (adaAngka(toko)) {
                        "Nama toko tidak boleh mengandung angka"
                    } else {
                        null
                    }
                    totalError = when {
                        !dariDaftar && totalText.isBlank() ->
                            "Total biaya wajib diisi untuk riwayat manual"

                        totalText.isNotBlank() && (total == null || total < 0) ->
                            "Total biaya tidak boleh negatif"

                        else -> null
                    }
                    pesanValidasi = if (atribut.any { it.first.isBlank() && it.second.isNotBlank() }) {
                        "Kunci atribut dinamis tidak boleh kosong"
                    } else {
                        null
                    }
                    if (tokoError == null && totalError == null && pesanValidasi == null) {
                        viewModel.tambah(
                            RiwayatRequest(
                                daftarId = if (dariDaftar) daftarId else null,
                                tanggalBelanja = tanggal.toString(),
                                totalBiaya = total,
                                toko = toko.ifBlank { null },
                                catatan = catatan.ifBlank { null },
                                atributTambahan = atribut.kePeta()
                            )
                        ) { baru -> onBerhasil(baru.id) }
                    }
                },
                enabled = !viewModel.menyimpan && online,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (viewModel.menyimpan) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                }
                Text("Simpan Riwayat")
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
