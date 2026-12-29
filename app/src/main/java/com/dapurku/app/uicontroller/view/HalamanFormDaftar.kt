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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dapurku.app.modeldata.DaftarRequest
import com.dapurku.app.uicontroller.viewmodel.BelanjaViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel
import java.time.LocalDate

// Layar 09 SRS: tambah/ubah daftar belanja manual (daftarId -1 = baru).
@Composable
fun HalamanFormDaftar(
    daftarId: Int,
    onKembali: () -> Unit,
    onBerhasilBuat: (Int) -> Unit,
    viewModel: BelanjaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val modeBaru = daftarId <= 0
    var nama by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }
    var catatan by remember { mutableStateOf("") }
    var pesanValidasi by remember { mutableStateOf<String?>(null) }
    var namaError by remember { mutableStateOf<String?>(null) }
    var tanggalError by remember { mutableStateOf<String?>(null) }
    var sudahDiisi by remember { mutableStateOf(false) }
    val atribut = remember { mutableStateListOf<Pair<String, String>>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val online = rememberOnline()

    LaunchedEffect(Unit) {
        viewModel.bersihkanPesan()
        if (!modeBaru) {
            viewModel.muatDetail(daftarId)
        }
    }
    LaunchedEffect(viewModel.detail) {
        val d = viewModel.detail
        if (d != null && d.id == daftarId && !sudahDiisi) {
            nama = d.nama
            tanggal = d.tanggalRencana?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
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
                judul = if (modeBaru) "Daftar Belanja Baru" else "Ubah Daftar Belanja",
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
                    Button(onClick = { viewModel.muatDetail(daftarId) }) {
                        Text("Coba Lagi")
                    }
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
            OutlinedTextField(
                value = nama,
                onValueChange = {
                    nama = it
                    namaError = null
                },
                label = { Text("Nama daftar") },
                singleLine = true,
                isError = namaError != null,
                supportingText = { namaError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            TanggalField(
                label = "Tanggal rencana",
                tanggal = tanggal,
                onPilih = {
                    tanggal = it
                    tanggalError = null
                },
                minDate = LocalDate.now(),
                supportingText = "Tanggal rencana minimal hari ini",
                isError = tanggalError != null,
                errorText = tanggalError,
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
                    namaError = when {
                        nama.isBlank() -> "Nama daftar wajib diisi"
                        adaAngka(nama) -> "Nama daftar tidak boleh mengandung angka"
                        else -> null
                    }
                    tanggalError = if (tanggal != null && tanggal!!.isBefore(LocalDate.now())) {
                        "Tanggal rencana tidak boleh sebelum hari ini"
                    } else {
                        null
                    }
                    pesanValidasi = if (atribut.any { it.first.isBlank() && it.second.isNotBlank() }) {
                        "Kunci atribut dinamis tidak boleh kosong"
                    } else {
                        null
                    }
                    if (namaError == null && tanggalError == null && pesanValidasi == null) {
                        val request = DaftarRequest(
                            nama = nama.trim(),
                            tanggalRencana = tanggal?.toString(),
                            catatan = catatan.ifBlank { null },
                            atributTambahan = atribut.kePeta()
                        )
                        if (modeBaru) {
                            viewModel.tambahDaftar(request) { baru -> onBerhasilBuat(baru.id) }
                        } else {
                            viewModel.ubahDaftar(daftarId, request) { onKembali() }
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
                Text(if (modeBaru) "Simpan Daftar" else "Simpan Perubahan")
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
