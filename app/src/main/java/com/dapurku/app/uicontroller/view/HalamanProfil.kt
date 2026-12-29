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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.dapurku.app.uicontroller.viewmodel.AuthViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel

// Layar 15 SRS: data akun dan peran, panduan penggunaan singkat,
// dan logout.
@Composable
fun HalamanProfil(
    onLogout: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDialogKeluar by remember { mutableStateOf(false) }
    val user = viewModel.user

    LaunchedEffect(Unit) {
        viewModel.muatProfil()
    }

    Scaffold(topBar = { DapurkuTopBar(judul = "Profil") }) { padding ->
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
            if (user == null) {
                CircularProgressIndicator(modifier = Modifier.size(36.dp))
                Text("Memuat profil...")
                viewModel.pesanError?.let { pesan ->
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { viewModel.muatProfil() }) {
                        Text("Coba Lagi")
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = user.nama,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(text = user.email)
                        Text(
                            text = "Peran: ${user.role}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Panduan Singkat",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "• Tambah bahan beserta jumlah, satuan, dan stok minimum di tab Bahan. " +
                            "Status Aman, Menipis, dan Habis dihitung otomatis.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "• Bahan berstatus Menipis atau Habis muncul di Beranda dan bisa " +
                            "langsung dibuatkan daftar belanja otomatis dari tab Belanja.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "• Saat berbelanja, centang item yang sudah dibeli. Anda akan " +
                            "ditawari memperbarui stok bahan terkait.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "• Tandai daftar selesai, lalu buat riwayat belanja dan lampirkan " +
                            "bukti transaksi agar pengeluaran bulanan tercatat.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Button(
                onClick = { tampilDialogKeluar = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Keluar")
            }
            Text(
                text = "Dapurku v1.0 — Project Akhir PAM 2026",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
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
                        viewModel.logout { onLogout() }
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
