package com.dapurku.app.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.dapurku.app.repositori.PemantauKoneksi
import com.dapurku.app.ui.theme.HijauKontainer
import com.dapurku.app.ui.theme.HijauTua
import com.dapurku.app.ui.theme.MerahKontainer
import com.dapurku.app.ui.theme.OranyeKontainer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DapurkuTopBar(
    judul: String,
    onKembali: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(judul) },
        navigationIcon = {
            if (onKembali != null) {
                IconButton(onClick = onKembali) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
            }
        },
        actions = actions
    )
}

@Composable
fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean = false,
    errorText: String? = null,
    modifier: Modifier = Modifier
) {
    var terlihat by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        supportingText = {
            if (isError && errorText != null) {
                Text(errorText)
            }
        },
        visualTransformation = if (terlihat) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(onClick = { terlihat = !terlihat }) {
                Icon(
                    imageVector = if (terlihat) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (terlihat) {
                        "Sembunyikan password"
                    } else {
                        "Tampilkan password"
                    }
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = modifier.fillMaxWidth()
    )
}

// Lencana status stok (SRS BR-01): Aman hijau, Menipis oranye, Habis merah.
@Composable
fun StatusStokBadge(status: String, modifier: Modifier = Modifier) {
    val (label, container, konten) = when (status.lowercase()) {
        "aman" -> Triple("Aman", HijauKontainer, HijauTua)
        "menipis" -> Triple("Menipis", OranyeKontainer, Color(0xFFE65100))
        else -> Triple("Habis", MerahKontainer, Color(0xFFB71C1C))
    }
    Box(
        modifier = modifier
            .background(container, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = konten,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// 2.0 -> "2", 1.5 -> "1,5" mengikuti locale Indonesia.
fun formatAngka(nilai: Double): String {
    return if (nilai == nilai.toLong().toDouble()) {
        nilai.toLong().toString()
    } else {
        NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 2
        }.format(nilai)
    }
}

fun formatRupiah(nilai: Double): String {
    val format = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"))
    return "Rp" + format.format(nilai.toLong())
}

// Tanggal dari API berformat ISO (YYYY-MM-DD), ditampilkan ke pengguna
// sebagai DD/MM/YYYY sesuai SRS bagian 6 (lokalisasi).
fun formatTanggalIso(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return try {
        LocalDate.parse(iso).format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.forLanguageTag("id-ID"))
        )
    } catch (e: Exception) {
        iso
    }
}

// Status koneksi perangkat untuk perilaku luring (SRS 4.4).
@Composable
fun rememberOnline(): Boolean {
    val online by PemantauKoneksi.online.collectAsState()
    return online
}

// Banner peringatan saat perangkat luring: data terakhir tetap tampil,
// aksi simpan dinonaktifkan dengan pesan yang jelas.
@Composable
fun BannerLuring(modifier: Modifier = Modifier) {
    if (rememberOnline()) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.errorContainer,
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = "Anda sedang luring. Menampilkan data terakhir yang berhasil dimuat; " +
                "aksi simpan dinonaktifkan sampai koneksi kembali.",
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

// Editor pasangan kunci-nilai atribut dinamis (maks 10, sesuai keputusan ISS-02).
@Composable
fun AtributDinamisEditor(
    atribut: List<Pair<String, String>>,
    onTambah: () -> Unit,
    onHapus: (Int) -> Unit,
    onUbahKunci: (Int, String) -> Unit,
    onUbahNilai: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Atribut tambahan (opsional)",
            style = MaterialTheme.typography.labelLarge
        )
        atribut.forEachIndexed { indeks, (kunci, nilai) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = kunci,
                    onValueChange = { onUbahKunci(indeks, it) },
                    label = { Text("Kunci") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = nilai,
                    onValueChange = { onUbahNilai(indeks, it) },
                    label = { Text("Nilai") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onHapus(indeks) }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus atribut"
                    )
                }
            }
        }
        if (atribut.size < 10) {
            TextButton(onClick = onTambah) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("Tambah atribut")
            }
        } else {
            Text(
                text = "Maksimal 10 atribut dinamis",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun JsonObject?.kePasangan(): List<Pair<String, String>> {
    return this?.entries?.map { (kunci, nilai) ->
        kunci to ((nilai as? JsonPrimitive)?.content ?: nilai.toString())
    } ?: emptyList()
}

fun List<Pair<String, String>>.kePeta(): Map<String, String> {
    return filterNot { it.first.isBlank() && it.second.isBlank() }
        .associate { it.first.trim() to it.second }
}

// Lencana status daftar belanja (SRS 3.3): draft abu, aktif oranye, selesai hijau.
@Composable
fun StatusDaftarBadge(status: String, modifier: Modifier = Modifier) {
    val (label, container, konten) = when (status.lowercase()) {
        "aktif" -> Triple("Aktif", OranyeKontainer, Color(0xFFE65100))
        "selesai" -> Triple("Selesai", HijauKontainer, HijauTua)
        else -> Triple("Draft", Color(0xFFE0E0E0), Color(0xFF424242))
    }
    Box(
        modifier = modifier
            .background(container, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = konten,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Nama tidak boleh mengandung angka (0-9).
fun adaAngka(teks: String): Boolean = teks.any { it in '0'..'9' }

private fun LocalDate.keMillisUtc(): Long =
    this.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun millisUtcKeLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()

// Field tanggal dengan pemilih tanggal (date picker). Batas tanggal
// dapat dibatasi lewat minDate/maxDate, misalnya tanggal belanja
// maksimal hari ini dan tanggal rencana minimal hari ini.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanggalField(
    label: String,
    tanggal: LocalDate?,
    onPilih: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    onKosongkan: (() -> Unit)? = null,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    errorText: String? = null
) {
    var tampilPemilih by remember { mutableStateOf(false) }
    val formatTampil = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.forLanguageTag("id-ID"))

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = tanggal?.format(formatTampil) ?: "",
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            singleLine = true,
            isError = isError,
            supportingText = {
                when {
                    isError && errorText != null -> Text(errorText)
                    supportingText != null -> Text(supportingText)
                }
            },
            trailingIcon = {
                Row {
                    if (onKosongkan != null && tanggal != null) {
                        IconButton(onClick = onKosongkan) {
                            Icon(Icons.Filled.Close, contentDescription = "Hapus tanggal")
                        }
                    }
                    IconButton(onClick = { tampilPemilih = true }) {
                        Icon(Icons.Filled.DateRange, contentDescription = "Pilih tanggal")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { tampilPemilih = true }
        )
    }

    if (tampilPemilih) {
        val selectable = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val dipilih = millisUtcKeLocalDate(utcTimeMillis)
                if (minDate != null && dipilih.isBefore(minDate)) return false
                if (maxDate != null && dipilih.isAfter(maxDate)) return false
                return true
            }

            override fun isSelectableYear(year: Int): Boolean {
                if (minDate != null && year < minDate.year) return false
                if (maxDate != null && year > maxDate.year) return false
                return true
            }
        }
        val statePemilih = rememberDatePickerState(
            initialSelectedDateMillis = tanggal?.keMillisUtc(),
            selectableDates = selectable
        )
        DatePickerDialog(
            onDismissRequest = { tampilPemilih = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = statePemilih.selectedDateMillis
                        if (millis != null) {
                            onPilih(millisUtcKeLocalDate(millis))
                        }
                        tampilPemilih = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilPemilih = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = statePemilih, showModeToggle = false)
        }
    }
}
