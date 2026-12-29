package com.dapurku.app.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dapurku.app.modeldata.BahanDto
import com.dapurku.app.modeldata.BahanRequest
import com.dapurku.app.modeldata.KategoriDto
import com.dapurku.app.repositori.RepositoryBahan
import com.dapurku.app.repositori.RepositoryKategori
import com.dapurku.app.repositori.ServerException
import kotlinx.coroutines.launch
import java.io.IOException

class BahanViewModel(
    private val repositoryBahan: RepositoryBahan,
    private val repositoryKategori: RepositoryKategori
) : ViewModel() {

    var daftar: List<BahanDto> by mutableStateOf(emptyList())
        private set

    var daftarKategori: List<KategoriDto> by mutableStateOf(emptyList())
        private set

    var detail: BahanDto? by mutableStateOf(null)
        private set

    var loading: Boolean by mutableStateOf(false)
        private set

    var menyimpan: Boolean by mutableStateOf(false)
        private set

    var pesanError: String? by mutableStateOf(null)
        private set

    var pesanSukses: String? by mutableStateOf(null)
        private set

    // Pesan kegagalan pemuatan terakhir untuk menampilkan tombol "Coba lagi" (SRS 4.1).
    var errorMuat: String? by mutableStateOf(null)
        private set

    private var queryTerakhir: String = ""
    private var statusTerakhir: String? = null
    private var kategoriTerakhir: Int? = null
    private var sortTerakhir: String = "nama"
    private var orderTerakhir: String = "asc"

    fun muat(
        q: String = "",
        status: String? = null,
        kategoriId: Int? = null,
        sort: String = "nama",
        order: String = "asc"
    ) {
        queryTerakhir = q
        statusTerakhir = status
        kategoriTerakhir = kategoriId
        sortTerakhir = sort
        orderTerakhir = order
        viewModelScope.launch {
            loading = true
            errorMuat = null
            try {
                daftar = repositoryBahan.daftarBahan(
                    q = q,
                    kategoriId = kategoriId,
                    status = status,
                    sort = sort,
                    order = order
                )
            } catch (e: ServerException) {
                pesanError = e.message
                errorMuat = e.message ?: "Gagal memuat bahan"
            } catch (e: IOException) {
                pesanError = "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
                errorMuat = pesanError
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat bahan"
                errorMuat = pesanError
            } finally {
                loading = false
            }
        }
    }

    fun muatKategori() {
        viewModelScope.launch {
            try {
                daftarKategori = repositoryKategori.daftarKategori()
            } catch (e: Exception) {
                // Kategori untuk pilihan form; error ditampilkan saat daftar dimuat.
            }
        }
    }

    fun muatDetail(id: Int) {
        viewModelScope.launch {
            errorMuat = null
            try {
                detail = repositoryBahan.detailBahan(id)
            } catch (e: ServerException) {
                pesanError = e.message
                errorMuat = e.message ?: "Gagal memuat detail bahan"
            } catch (e: IOException) {
                pesanError = "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
                errorMuat = pesanError
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat detail bahan"
                errorMuat = pesanError
            }
        }
    }

    fun tambah(request: BahanRequest, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                repositoryBahan.tambahBahan(request)
                pesanSukses = "Bahan berhasil ditambahkan"
                muat(queryTerakhir, statusTerakhir, kategoriTerakhir, sortTerakhir, orderTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
            } catch (e: Exception) {
                pesanError = e.message ?: "Bahan gagal disimpan"
            } finally {
                menyimpan = false
            }
        }
    }

    fun ubah(id: Int, request: BahanRequest, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                detail = repositoryBahan.ubahBahan(id, request)
                pesanSukses = "Bahan berhasil diubah"
                muat(queryTerakhir, statusTerakhir, kategoriTerakhir, sortTerakhir, orderTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
            } catch (e: Exception) {
                pesanError = e.message ?: "Bahan gagal diubah"
            } finally {
                menyimpan = false
            }
        }
    }

    fun sesuaikanStok(id: Int, delta: Double, onSelesai: (BahanDto) -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                val terbaru = repositoryBahan.sesuaikanStok(id, delta)
                detail = terbaru
                pesanSukses = "Stok berhasil disesuaikan"
                muat(queryTerakhir, statusTerakhir, kategoriTerakhir, sortTerakhir, orderTerakhir)
                onSelesai(terbaru)
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
            } catch (e: Exception) {
                pesanError = e.message ?: "Penyesuaian stok gagal"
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
                repositoryBahan.hapusBahan(id)
                pesanSukses = "Bahan berhasil dihapus"
                muat(queryTerakhir, statusTerakhir, kategoriTerakhir, sortTerakhir, orderTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
            } catch (e: Exception) {
                pesanError = e.message ?: "Bahan gagal dihapus"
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
