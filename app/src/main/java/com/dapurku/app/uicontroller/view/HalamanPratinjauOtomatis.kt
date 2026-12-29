package com.dapurku.app.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import java.time.LocalDate

// Layar 12 SRS: pratinjau usulan daftar otomatis dari bahan menipis/habis
// sebelum disimpan. Item yang sudah ada di daftar lain ditandai sudah_ada
// dan jumlahnya akan diperbarui, bukan dibuat duplikat (REQ-3.3.7).
@Composable
fun HalamanPratinjauOtomatis(
    onKembali: () -> Unit,
    onBerhasilBuat: (Int) -> Unit,
    onSelesaiTanpaDaftarBaru: () -> Unit,
    viewModel: BelanjaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var nama by remember { mutableStateOf("Belanja Mingguan") }
    var tanggal by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }
    var pesanValidasi by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val online = rememberOnline()

    LaunchedEffect(Unit) {
        viewModel.bersihkanPesan()
        viewModel.pratinjauOtomatis(nama, tanggal?.toString())
    }
    LaunchedEffect(viewModel.pesanError) {
        val pesan = viewModel.pesanError
        if (pesan != null) {
            snackbarHostState.showSnackbar(pesan)
            viewModel.bersihkanPesan()
        }
    }

    Scaffold(
        topBar = { DapurkuTopBar(judul = "Daftar Otomatis", onKembali = onKembali) },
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
            Text(
                text = "Usulan dari bahan berstatus Menipis atau Habis",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama daftar") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TanggalField(
                label = "Tanggal rencana",
                tanggal = tanggal,
                onPilih = { tanggal = it },
                minDate = LocalDate.now(),
                supportingText = "Tanggal rencana minimal hari ini",
                modifier = Modifier.fillMaxWidth()
            )
            pesanValidasi?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            OutlinedButton(
                onClick = {
                    if (adaAngka(nama)) {
                        pesanValidasi = "Nama daftar tidak boleh mengandung angka"
                    } else {
                        pesanValidasi = null
                        viewModel.pratinjauOtomatis(nama.trim(), tanggal?.toString())
                    }
                },
                enabled = !viewModel.menyimpan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Muat Ulang Pratinjau")
            }
            if (viewModel.menyimpan && viewModel.pratinjau == null) {
                CircularProgressIndicator()
            }
            if (!viewModel.menyimpan && viewModel.pratinjau == null && viewModel.errorMuat != null) {
                Text(
                    text = viewModel.errorMuat!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = { viewModel.pratinjauOtomatis(nama.trim(), tanggal?.toString()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Coba Lagi")
                }
            }
            viewModel.pratinjau?.let { pratinjau ->
                if (pratinjau.items.isEmpty()) {
                    Text(
                        text = "Tidak ada bahan berstatus menipis atau habis.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "${pratinjau.totalItem} item usulan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    pratinjau.items.forEach { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.namaItem,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${formatAngka(item.jumlah)} ${item.satuan}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (item.sudahAda) {
                                        Text(
                                            text = "Sudah ada di daftar #${item.daftarIdTerdaftar} — jumlahnya akan diperbarui",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                StatusStokBadge(status = item.alasan)
                            }
                        }
                    }
                }
            }
            Button(
                onClick = {
                    if (adaAngka(nama)) {
                        pesanValidasi = "Nama daftar tidak boleh mengandung angka"
                    } else {
                        pesanValidasi = null
                        viewModel.simpanOtomatis(nama.trim(), tanggal?.toString()) { hasil ->
                            val baru = hasil.daftarBaru
                            if (baru != null) {
                                onBerhasilBuat(baru.id)
                            } else {
                                onSelesaiTanpaDaftarBaru()
                            }
                        }
                    }
                },
                enabled = !viewModel.menyimpan && online &&
                    !viewModel.pratinjau?.items.isNullOrEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (viewModel.menyimpan) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                }
                Text("Simpan Daftar")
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
