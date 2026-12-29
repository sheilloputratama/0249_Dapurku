package com.dapurku.app.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dapurku.app.modeldata.RiwayatDto
import com.dapurku.app.modeldata.RiwayatRequest
import com.dapurku.app.modeldata.RiwayatRingkasanDto
import com.dapurku.app.repositori.RepositoryRiwayat
import com.dapurku.app.repositori.ServerException
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

class RiwayatViewModel(private val repositoryRiwayat: RepositoryRiwayat) : ViewModel() {

    var daftar: List<RiwayatDto> by mutableStateOf(emptyList())
        private set

    var ringkasan: RiwayatRingkasanDto? by mutableStateOf(null)
        private set

    var detail: RiwayatDto? by mutableStateOf(null)
        private set

    var loading: Boolean by mutableStateOf(false)
        private set

    var menyimpan: Boolean by mutableStateOf(false)
        private set

    var pesanError: String? by mutableStateOf(null)
        private set

    var pesanSukses: String? by mutableStateOf(null)
        private set

    private var queryTerakhir: String = ""
    private var totalMinTerakhir: Double? = null
    private var totalMaxTerakhir: Double? = null
    private var dariTerakhir: String? = null
    private var sampaiTerakhir: String? = null

    private fun pesanJaringan(): String =
        "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."

    fun muat(
        q: String = "",
        totalMin: Double? = null,
        totalMax: Double? = null,
        from: String? = null,
        to: String? = null
    ) {
        queryTerakhir = q
        totalMinTerakhir = totalMin
        totalMaxTerakhir = totalMax
        dariTerakhir = from
        sampaiTerakhir = to
        viewModelScope.launch {
            loading = true
            try {
                daftar = repositoryRiwayat.daftarRiwayat(q, totalMin, totalMax, from, to)
                ringkasan = repositoryRiwayat.ringkasan()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat riwayat belanja"
            } finally {
                loading = false
            }
        }
    }

    fun muatDetail(id: Int) {
        viewModelScope.launch {
            loading = true
            try {
                detail = repositoryRiwayat.detailRiwayat(id)
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat detail riwayat"
            } finally {
                loading = false
            }
        }
    }

    fun tambah(request: RiwayatRequest, onSelesai: (RiwayatDto) -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                val baru = repositoryRiwayat.tambahRiwayat(request)
                pesanSukses = "Riwayat belanja berhasil disimpan"
                muat(queryTerakhir, totalMinTerakhir, totalMaxTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai(baru)
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Riwayat gagal disimpan"
            } finally {
                menyimpan = false
            }
        }
    }

    fun ubah(id: Int, request: RiwayatRequest, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                detail = repositoryRiwayat.ubahRiwayat(id, request)
                pesanSukses = "Riwayat berhasil diubah"
                muat(queryTerakhir, totalMinTerakhir, totalMaxTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Riwayat gagal diubah"
            } finally {
                menyimpan = false
            }
        }
    }

    fun uploadBukti(id: Int, file: File, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                detail = repositoryRiwayat.uploadBukti(id, file)
                pesanSukses = "Bukti transaksi berhasil diunggah"
                muat(queryTerakhir, totalMinTerakhir, totalMaxTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Unggahan bukti gagal"
            } finally {
                menyimpan = false
            }
        }
    }

    fun hapus(id: Int, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                repositoryRiwayat.hapusRiwayat(id)
                pesanSukses = "Riwayat berhasil dihapus"
                muat(queryTerakhir, totalMinTerakhir, totalMaxTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Riwayat gagal dihapus"
            } finally {
                menyimpan = false
            }
        }
    }

    fun bersihkanPesan() {
        pesanError = null
        pesanSukses = null
    }
}
