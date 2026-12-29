package com.dapurku.app.uicontroller.view

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import com.dapurku.app.modeldata.DashboardSummary
import com.dapurku.app.uicontroller.viewmodel.AuthViewModel
import com.dapurku.app.uicontroller.viewmodel.BerandaViewModel
import com.dapurku.app.uicontroller.viewmodel.StatusUiBeranda
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel

// Layar 04 SRS: ringkasan stok, bahan menipis/habis, daftar aktif,
// dan pengeluaran bulan ini, ditambah kartu profil + logout.
@Composable
fun HalamanBeranda(
    onLogout: () -> Unit,
    onKeBahan: () -> Unit = {},
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory),
    berandaViewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDialogKeluar by remember { mutableStateOf(false) }
    val user = authViewModel.user

    LaunchedEffect(Unit) {
        authViewModel.muatProfil()
        berandaViewModel.muat()
    }

    Scaffold(topBar = { DapurkuTopBar(judul = "Beranda") }) { padding ->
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
            berandaViewModel.pesanGagalMuat?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = { berandaViewModel.muat() }) {
                    Text("Coba Lagi")
                }
            }
            if (user != null) {
                Text(
                    text = "Halo, ${user.nama}!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            } else if (authViewModel.pesanError != null) {
                Text(
                    text = authViewModel.pesanError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = { authViewModel.muatProfil() }) {
                    Text("Muat Ulang Profil")
                }
            }
            when (val status = berandaViewModel.status) {
                is StatusUiBeranda.Loading -> {
                    CircularProgressIndicator()
                    Text("Memuat ringkasan...")
                }

                is StatusUiBeranda.Error -> {
                    Text(
                        text = status.pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { berandaViewModel.muat() }) {
                        Text("Coba Lagi")
                    }
                }

                is StatusUiBeranda.Success -> {
                    RingkasanIsi(status.ringkasan, onKeBahan)
                    Text(
                        text = "Perlu Perhatian",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (status.bahanMenipis.isEmpty()) {
                        Text(
                            text = "Semua stok aman.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        status.bahanMenipis.forEach { bahan ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onKeBahan() }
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
                                            text = "${formatAngka(bahan.jumlah)} ${bahan.satuan} • stok minimum ${formatAngka(bahan.stokMinimum)}",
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
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { tampilDialogKeluar = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Keluar")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (tampilDialogKeluar) {
        AlertDialog(
            onDismissRequest = { tampilDialogKeluar = false },
            title = { Text("Keluar dari Dapurku?") },
            text = { Text("Anda akan keluar. Sesi di perangkat ini akan dihapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilDialogKeluar = false
                        authViewModel.logout { onLogout() }
                    }
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogKeluar = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun RingkasanIsi(ringkasan: DashboardSummary, onKeBahan: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        KartuAngka(
            judul = "Total Bahan",
            nilai = ringkasan.totalBahan.toString(),
            modifier = Modifier.weight(1f),
            onKlik = onKeBahan
        )
        KartuAngka(
            judul = "Daftar Aktif",
            nilai = ringkasan.daftarAktif.toString(),
            modifier = Modifier.weight(1f)
        )
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Pengeluaran Bulan Ini",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatRupiah(ringkasan.pengeluaranBulanIni),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        KartuAngka(
            judul = "Aman",
            nilai = ringkasan.bahanAman.toString(),
            modifier = Modifier.weight(1f),
            onKlik = onKeBahan
        )
        KartuAngka(
            judul = "Menipis",
            nilai = ringkasan.bahanMenipis.toString(),
            modifier = Modifier.weight(1f),
            onKlik = onKeBahan
        )
        KartuAngka(
            judul = "Habis",
            nilai = ringkasan.bahanHabis.toString(),
            modifier = Modifier.weight(1f),
            onKlik = onKeBahan
        )
    }
}

@Composable
private fun KartuAngka(
    judul: String,
    nilai: String,
    modifier: Modifier = Modifier,
    onKlik: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.then(
            if (onKlik != null) Modifier.clickable { onKlik() } else Modifier
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = nilai,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = judul,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
