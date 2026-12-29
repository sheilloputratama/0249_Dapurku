package com.dapurku.app.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dapurku.app.modeldata.ItemDto
import com.dapurku.app.modeldata.SaranStokDto
import com.dapurku.app.uicontroller.viewmodel.BelanjaViewModel
import com.dapurku.app.uicontroller.viewmodel.provider.PenyediaViewModel
import kotlinx.coroutines.delay

// Layar 10 SRS: detail daftar + item belanja, checklist, subtotal dan
// total estimasi, perubahan status Draft -> Aktif -> Selesai, serta
// tawaran konversi ke Riwayat Belanja saat selesai.
@Composable
fun HalamanDetailDaftar(
    daftarId: Int,
    onKembali: () -> Unit,
    onUbahDaftar: (Int) -> Unit,
    onTambahItem: (Int) -> Unit,
    onUbahItem: (Int) -> Unit,
    onBuatRiwayat: (Int) -> Unit,
    viewModel: BelanjaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var queryItem by remember { mutableStateOf("") }
    var statusTarget by remember { mutableStateOf<String?>(null) }
    var tampilHapusDaftar by remember { mutableStateOf(false) }
    var itemDihapus by remember { mutableStateOf<ItemDto?>(null) }
    var itemSaran by remember { mutableStateOf<Pair<ItemDto, SaranStokDto>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val detail = viewModel.detail
    val sudahSelesai = detail?.status == "selesai"
    val online = rememberOnline()

    LaunchedEffect(Unit) {
        viewModel.bersihkanPesan()
        viewModel.muatDetail(daftarId)
    }
    LaunchedEffect(queryItem) {
        delay(300)
        viewModel.cariItem(queryItem)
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

    fun tanganiCentang(item: ItemDto, checked: Boolean) {
        if (checked) {
            viewModel.centangItem(item.id, checked = true, terapkanStok = false) { hasil ->
                val saran = hasil.saranPenyesuaianStok
                if (saran != null) {
                    itemSaran = item to saran
                }
            }
        } else {
            viewModel.centangItem(item.id, checked = false, terapkanStok = false) {}
        }
    }

    Scaffold(
        topBar = {
            DapurkuTopBar(
                judul = detail?.nama ?: "Detail Daftar",
                onKembali = onKembali,
                actions = {
                    if (detail != null && !sudahSelesai) {
                        IconButton(onClick = { onUbahDaftar(daftarId) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Ubah daftar")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (detail != null && !sudahSelesai) {
                FloatingActionButton(onClick = { onTambahItem(daftarId) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah item")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!online) {
                item { BannerLuring() }
            }
            if (viewModel.loading && detail == null) {
                item {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                }
            } else if (detail == null && viewModel.errorMuat != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = viewModel.errorMuat!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = { viewModel.muatDetail(daftarId) }) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }
            detail?.let { d ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusDaftarBadge(status = d.status)
                                Text(
                                    text = "${if (d.sumber == "otomatis") "Otomatis" else "Manual"} • ${d.tanggalRencana?.let { formatTanggalIso(it) } ?: "Tanpa tanggal"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${d.itemTercentang} dari ${d.jumlahItem} item tercentang",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LinearProgressIndicator(
                                progress = {
                                    if (d.jumlahItem > 0) {
                                        d.itemTercentang.toFloat() / d.jumlahItem.toFloat()
                                    } else {
                                        0f
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "Estimasi total: ${formatRupiah(d.totalEstimasi)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!d.catatan.isNullOrBlank()) {
                                Text(
                                    text = d.catatan,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                item {
                    when (d.status) {
                        "draft" -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = { statusTarget = "aktif" },
                                    enabled = !viewModel.menyimpan && online,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Aktifkan")
                                }
                                OutlinedButton(
                                    onClick = { tampilHapusDaftar = true },
                                    enabled = !viewModel.menyimpan && online,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Hapus")
                                }
                            }
                        }

                        "aktif" -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { statusTarget = "selesai" },
                                    enabled = !viewModel.menyimpan && online,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Tandai Selesai")
                                }
                                // BR-12: daftar Aktif dapat dikembalikan ke Draft
                                // agar dapat dihapus atau diubah.
                                OutlinedButton(
                                    onClick = { statusTarget = "draft" },
                                    enabled = !viewModel.menyimpan && online,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Kembalikan ke Draft")
                                }
                            }
                        }

                        "selesai" -> {
                            Button(
                                onClick = { onBuatRiwayat(d.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Buat Riwayat Belanja")
                            }
                            Text(
                                text = "Daftar ini sudah selesai dan tidak dapat diubah lagi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = queryItem,
                        onValueChange = { queryItem = it },
                        label = { Text("Cari item di daftar ini") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Cari item") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (viewModel.itemTerkait.isEmpty()) {
                    item {
                        Text(
                            text = "Belum ada item dalam daftar ini.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            val daftarItem = detail?.let { viewModel.itemTerkait } ?: emptyList()
            items(daftarItem, key = { it.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isChecked,
                            onCheckedChange = { berubah -> tanganiCentang(item, berubah) },
                            enabled = !sudahSelesai && !viewModel.menyimpan && online
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.namaItem,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (item.isChecked) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
                                ),
                                fontWeight = FontWeight.SemiBold
                            )
                            val hargaTeks = if (item.hargaEstimasi != null) {
                                " • ${formatRupiah(item.hargaEstimasi)} × ${formatAngka(item.jumlah)} = ${formatRupiah(item.subtotal ?: 0.0)}"
                            } else {
                                ""
                            }
                            Text(
                                text = "${if (item.bahanId != null) "Terhubung ke bahan • " else ""}${formatAngka(item.jumlah)} ${item.satuan}$hargaTeks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.stokDiterapkan == true) {
                                Text(
                                    text = "Stok bahan sudah diperbarui",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (!sudahSelesai) {
                            IconButton(onClick = { onUbahItem(item.id) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Ubah item")
                            }
                            IconButton(
                                onClick = { itemDihapus = item },
                                enabled = online && !viewModel.menyimpan
                            ) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Hapus item",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    // Dialog penawaran penyesuaian stok (REQ-3.4.7 / BR-07).
    itemSaran?.let { (item, saran) ->
        AlertDialog(
            onDismissRequest = { itemSaran = null },
            title = { Text("Terapkan Penyesuaian Stok?") },
            text = {
                Text(
                    "Item “${item.namaItem}” terhubung ke bahan. " +
                        "Tambahkan stok bahan sebanyak ${formatAngka(saran.delta)} ${item.satuan}?"
                )
            },
            confirmButton = {
                TextButton(
                    enabled = online,
                    onClick = {
                        itemSaran = null
                        viewModel.centangItem(item.id, checked = true, terapkanStok = true) {}
                    }
                ) {
                    Text("Ya, Terapkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemSaran = null }) {
                    Text("Tidak")
                }
            }
        )
    }

    statusTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { statusTarget = null },
            title = {
                Text(
                    when (target) {
                        "aktif" -> "Aktifkan Daftar?"
                        "draft" -> "Kembalikan ke Draft?"
                        else -> "Tandai Selesai?"
                    }
                )
            },
            text = {
                Text(
                    when (target) {
                        "aktif" -> "Daftar mulai dipakai untuk berbelanja."
                        "draft" -> "Daftar dikembalikan ke Draft sehingga dapat diubah atau dihapus."
                        else -> "Daftar ditandai selesai. Anda dapat membuat catatan riwayat belanja darinya."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = online,
                    onClick = {
                        statusTarget = null
                        viewModel.ubahStatus(daftarId, target) {}
                    }
                ) {
                    Text("Ya")
                }
            },
            dismissButton = {
                TextButton(onClick = { statusTarget = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (tampilHapusDaftar) {
        AlertDialog(
            onDismissRequest = { tampilHapusDaftar = false },
            title = { Text("Hapus Daftar?") },
            text = {
                Text("Daftar beserta seluruh itemnya akan dihapus. Riwayat yang sudah tercatat tidak ikut terhapus.")
            },
            confirmButton = {
                TextButton(
                    enabled = online,
                    onClick = {
                        tampilHapusDaftar = false
                        viewModel.hapusDaftar(daftarId) { onKembali() }
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilHapusDaftar = false }) {
                    Text("Batal")
                }
            }
        )
    }

    itemDihapus?.let { item ->
        AlertDialog(
            onDismissRequest = { itemDihapus = null },
            title = { Text("Hapus Item?") },
            text = { Text("Hapus item “${item.namaItem}” dari daftar ini?") },
            confirmButton = {
                TextButton(
                    enabled = online,
                    onClick = {
                        itemDihapus = null
                        viewModel.hapusItem(item.id) {}
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemDihapus = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
