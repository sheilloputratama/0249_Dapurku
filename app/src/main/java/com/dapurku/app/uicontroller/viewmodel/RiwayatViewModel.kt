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

    // Pesan kegagalan pemuatan terakhir untuk tombol "Coba lagi" (SRS 4.1).
    var errorMuat: String? by mutableStateOf(null)
        private set

    private var queryTerakhir: String = ""
    private var totalMinTerakhir: Double? = null
    private var totalMaxTerakhir: Double? = null
    private var dariTerakhir: String? = null
    private var sampaiTerakhir: String? = null
    private var tokoTerakhir: String? = null

    private fun pesanJaringan(): String =
        "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."

    private fun muatUlangTerakhir() {
        muat(
            q = queryTerakhir,
            totalMin = totalMinTerakhir,
            totalMax = totalMaxTerakhir,
            from = dariTerakhir,
            to = sampaiTerakhir,
            toko = tokoTerakhir
        )
    }

    fun muat(
        q: String = "",
        totalMin: Double? = null,
        totalMax: Double? = null,
        from: String? = null,
        to: String? = null,
        toko: String? = null
    ) {
        queryTerakhir = q
        totalMinTerakhir = totalMin
        totalMaxTerakhir = totalMax
        dariTerakhir = from
        sampaiTerakhir = to
        tokoTerakhir = toko
        viewModelScope.launch {
            loading = true
            errorMuat = null
            try {
                daftar = repositoryRiwayat.daftarRiwayat(
                    q = q,
                    totalMin = totalMin,
                    totalMax = totalMax,
                    from = from,
                    to = to,
                    toko = toko
                )
                ringkasan = repositoryRiwayat.ringkasan()
            } catch (e: ServerException) {
                pesanError = e.message
                errorMuat = e.message ?: "Gagal memuat riwayat belanja"
            } catch (e: IOException) {
                pesanError = pesanJaringan()
                errorMuat = pesanError
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat riwayat belanja"
                errorMuat = pesanError
            } finally {
                loading = false
            }
        }
    }

    fun muatDetail(id: Int) {
        viewModelScope.launch {
            loading = true
            errorMuat = null
            try {
                detail = repositoryRiwayat.detailRiwayat(id)
            } catch (e: ServerException) {
                pesanError = e.message
                errorMuat = e.message ?: "Gagal memuat detail riwayat"
            } catch (e: IOException) {
                pesanError = pesanJaringan()
                errorMuat = pesanError
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat detail riwayat"
                errorMuat = pesanError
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
                muatUlangTerakhir()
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
                muatUlangTerakhir()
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
                muatUlangTerakhir()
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
                muatUlangTerakhir()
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
