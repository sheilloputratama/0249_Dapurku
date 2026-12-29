package com.dapurku.app.uicontroller.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dapurku.app.BuildConfig
import com.dapurku.app.modeldata.RiwayatRequest
import com.dapurku.app.uicontroller.viewmodel.RiwayatViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel
import java.io.File
import java.time.LocalDate

// Layar 14 SRS: detail riwayat beserta item yang dibeli, bukti transaksi,
// ubah dan hapus riwayat.
@Composable
fun HalamanDetailRiwayat(
    riwayatId: Int,
    onKembali: () -> Unit,
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDialogUbah by remember { mutableStateOf(false) }
    var tampilDialogHapus by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val detail = viewModel.detail

    val pemilihBukti = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val ext = when (mime) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                "application/pdf" -> "pdf"
                else -> "jpg"
            }
            val berkas = File(context.cacheDir, "bukti_${System.currentTimeMillis()}.$ext")
            try {
                context.contentResolver.openInputStream(uri)?.use { masukan ->
                    berkas.outputStream().use { keluaran ->
                        masukan.copyTo(keluaran)
                    }
                }
                viewModel.uploadBukti(riwayatId, berkas) {}
            } catch (e: Exception) {
                // Kegagalan baca berkas dilaporkan lewat pesan error ViewModel
                // pada pemanggilan berikutnya; abaikan di sini.
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.bersihkanPesan()
        viewModel.muatDetail(riwayatId)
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
                judul = "Detail Riwayat",
                onKembali = onKembali,
                actions = {
                    if (detail != null) {
                        IconButton(onClick = { tampilDialogUbah = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Ubah riwayat")
                        }
                        IconButton(onClick = { tampilDialogHapus = true }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Hapus riwayat",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (viewModel.loading && detail == null) {
                item { CircularProgressIndicator(modifier = Modifier.padding(24.dp)) }
            }
            detail?.let { d ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = formatRupiah(d.totalBiaya),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(text = d.tanggalBelanja)
                            Text(
                                text = d.toko ?: "Tanpa nama toko",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            d.daftarId?.let { idDaftar ->
                                Text(
                                    text = "Dari daftar belanja #$idDaftar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!d.catatan.isNullOrBlank()) {
                                Text(text = d.catatan)
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = "Bukti Transaksi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                item {
                    val path = d.buktiPath
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (path.isNullOrBlank()) {
                            Text(
                                text = "Belum ada bukti transaksi.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (path.lowercase().endsWith(".pdf")) {
                            Text(text = "Bukti PDF: ${path.substringAfterLast("/")}")
                        } else {
                            val url = BuildConfig.BASE_URL.removeSuffix("v1/") + path
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(url)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Bukti transaksi",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 320.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        OutlinedButton(
                            onClick = { pemilihBukti.launch("*/*") },
                            enabled = !viewModel.menyimpan,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.UploadFile, contentDescription = null)
                            Text(
                                if (path.isNullOrBlank()) {
                                    "  Pilih Bukti Transaksi"
                                } else {
                                    "  Ganti Bukti Transaksi"
                                }
                            )
                        }
                    }
                }
                item {
                    Text(
                        text = "Item yang Dibeli",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                val items = d.items.orEmpty()
                if (items.isEmpty()) {
                    item {
                        Text(
                            text = "Tidak ada rincian item untuk riwayat ini.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(items, key = { it.id }) { item ->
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
                            }
                            if (item.subtotal != null) {
                                Text(
                                    text = formatRupiah(item.subtotal),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (tampilDialogUbah && detail != null) {
        FormUbahRiwayatDialog(
            awal = detail,
            menyimpan = viewModel.menyimpan,
            onBatal = { tampilDialogUbah = false },
            onSimpan = { request ->
                viewModel.ubah(riwayatId, request) { tampilDialogUbah = false }
            }
        )
    }

    if (tampilDialogHapus) {
        AlertDialog(
            onDismissRequest = { tampilDialogHapus = false },
            title = { Text("Hapus Riwayat?") },
            text = {
                Text("Riwayat belanja ini beserta bukti transaksinya akan dihapus permanen.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilDialogHapus = false
                        viewModel.hapus(riwayatId) { onKembali() }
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

@Composable
private fun FormUbahRiwayatDialog(
    awal: com.dapurku.app.modeldata.RiwayatDto,
    menyimpan: Boolean,
    onBatal: () -> Unit,
    onSimpan: (RiwayatRequest) -> Unit
) {
    var tanggal by remember {
        mutableStateOf(
            runCatching { LocalDate.parse(awal.tanggalBelanja) }.getOrNull() ?: LocalDate.now()
        )
    }
    var totalText by remember {
        mutableStateOf(
            if (awal.totalBiaya == awal.totalBiaya.toLong().toDouble()) {
                awal.totalBiaya.toLong().toString()
            } else {
                awal.totalBiaya.toString()
            }
        )
    }
    var toko by remember { mutableStateOf(awal.toko.orEmpty()) }
    var catatan by remember { mutableStateOf(awal.catatan.orEmpty()) }
    var pesanValidasi by remember { mutableStateOf<String?>(null) }
    var totalError by remember { mutableStateOf<String?>(null) }
    var tokoError by remember { mutableStateOf<String?>(null) }
    val atribut = remember {
        mutableStateListOf<Pair<String, String>>().apply {
            addAll(awal.atributTambahan.kePasangan())
        }
    }

    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text("Ubah Riwayat") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                    singleLine = true,
                    isError = totalError != null,
                    supportingText = { totalError?.let { pesan -> Text(pesan) } },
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
                    supportingText = { tokoError?.let { pesan -> Text(pesan) } },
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
            }
        },
        confirmButton = {
            TextButton(
                enabled = !menyimpan,
                onClick = {
                    val total = totalText.trim().replace(",", ".").toDoubleOrNull()
                    tokoError = if (adaAngka(toko)) {
                        "Nama toko tidak boleh mengandung angka"
                    } else {
                        null
                    }
                    totalError = if (total == null || total < 0) {
                        "Total biaya tidak boleh negatif"
                    } else {
                        null
                    }
                    pesanValidasi = if (atribut.any { it.first.isBlank() && it.second.isNotBlank() }) {
                        "Kunci atribut dinamis tidak boleh kosong"
                    } else {
                        null
                    }
                    if (tokoError == null && totalError == null && pesanValidasi == null) {
                        onSimpan(
                            RiwayatRequest(
                                tanggalBelanja = tanggal.toString(),
                                totalBiaya = total,
                                toko = toko.ifBlank { null },
                                catatan = catatan.ifBlank { null },
                                atributTambahan = atribut.kePeta()
                            )
                        )
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !menyimpan) {
                Text("Batal")
            }
        }
    )
}
