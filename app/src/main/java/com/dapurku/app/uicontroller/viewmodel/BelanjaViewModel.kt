package com.dapurku.app.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dapurku.app.modeldata.BahanDto
import com.dapurku.app.modeldata.DaftarDto
import com.dapurku.app.modeldata.DaftarOtomatisData
import com.dapurku.app.modeldata.DaftarOtomatisRequest
import com.dapurku.app.modeldata.DaftarRequest
import com.dapurku.app.modeldata.ItemDto
import com.dapurku.app.modeldata.ItemRequest
import com.dapurku.app.repositori.HasilSimpanOtomatis
import com.dapurku.app.repositori.RepositoryBahan
import com.dapurku.app.repositori.RepositoryBelanja
import com.dapurku.app.repositori.ServerException
import kotlinx.coroutines.launch
import java.io.IOException

class BelanjaViewModel(
    private val repositoryBelanja: RepositoryBelanja,
    private val repositoryBahan: RepositoryBahan
) : ViewModel() {

    var daftar: List<DaftarDto> by mutableStateOf(emptyList())
        private set

    var detail: DaftarDto? by mutableStateOf(null)
        private set

    var itemTerkait: List<ItemDto> by mutableStateOf(emptyList())
        private set

    var itemDetail: ItemDto? by mutableStateOf(null)
        private set

    var bahanPilihan: List<BahanDto> by mutableStateOf(emptyList())
        private set

    var pratinjau: DaftarOtomatisData? by mutableStateOf(null)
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

    private var queryDaftarTerakhir: String = ""
    private var statusDaftarTerakhir: String? = null
    private var dariTerakhir: String? = null
    private var sampaiTerakhir: String? = null
    private var detailIdTerakhir: Int = -1

    private fun pesanJaringan(): String =
        "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."

    fun muatDaftar(
        q: String = "",
        status: String? = null,
        from: String? = null,
        to: String? = null
    ) {
        queryDaftarTerakhir = q
        statusDaftarTerakhir = status
        dariTerakhir = from
        sampaiTerakhir = to
        viewModelScope.launch {
            loading = true
            errorMuat = null
            try {
                daftar = repositoryBelanja.daftarBelanja(
                    q = q,
                    status = status,
                    from = from,
                    to = to
                )
            } catch (e: ServerException) {
                pesanError = e.message
                errorMuat = e.message ?: "Gagal memuat daftar belanja"
            } catch (e: IOException) {
                pesanError = pesanJaringan()
                errorMuat = pesanError
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat daftar belanja"
                errorMuat = pesanError
            } finally {
                loading = false
            }
        }
    }

    fun muatDetail(id: Int) {
        detailIdTerakhir = id
        viewModelScope.launch {
            loading = true
            errorMuat = null
            try {
                val d = repositoryBelanja.detailDaftar(id)
                detail = d
                itemTerkait = d.items.orEmpty()
            } catch (e: ServerException) {
                pesanError = e.message
                errorMuat = e.message ?: "Gagal memuat detail daftar"
            } catch (e: IOException) {
                pesanError = pesanJaringan()
                errorMuat = pesanError
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat detail daftar"
                errorMuat = pesanError
            } finally {
                loading = false
            }
        }
    }

    fun cariItem(q: String) {
        val id = detailIdTerakhir
        if (id <= 0) return
        viewModelScope.launch {
            try {
                itemTerkait = repositoryBelanja.daftarItem(id, q).items
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal mencari item"
            }
        }
    }

    fun muatBahanPilihan() {
        viewModelScope.launch {
            try {
                bahanPilihan = repositoryBahan.daftarBahan()
            } catch (e: Exception) {
                // Pilihan bahan untuk form item; error utama tampil di daftar.
            }
        }
    }

    fun muatItem(id: Int) {
        viewModelScope.launch {
            errorMuat = null
            try {
                itemDetail = repositoryBelanja.detailItem(id)
            } catch (e: ServerException) {
                pesanError = e.message
                errorMuat = e.message ?: "Gagal memuat item"
            } catch (e: IOException) {
                pesanError = pesanJaringan()
                errorMuat = pesanError
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal memuat item"
                errorMuat = pesanError
            }
        }
    }

    fun tambahDaftar(request: DaftarRequest, onSelesai: (DaftarDto) -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                val baru = repositoryBelanja.tambahDaftar(request)
                pesanSukses = "Daftar belanja berhasil dibuat"
                muatDaftar(queryDaftarTerakhir, statusDaftarTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai(baru)
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Daftar belanja gagal disimpan"
            } finally {
                menyimpan = false
            }
        }
    }

    fun ubahDaftar(id: Int, request: DaftarRequest, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                detail = repositoryBelanja.ubahDaftar(id, request)
                pesanSukses = "Daftar belanja berhasil diubah"
                muatDaftar(queryDaftarTerakhir, statusDaftarTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Daftar belanja gagal diubah"
            } finally {
                menyimpan = false
            }
        }
    }

    fun ubahStatus(id: Int, status: String, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                detail = repositoryBelanja.ubahStatusDaftar(id, status)
                pesanSukses = "Status daftar berhasil diubah"
                muatDaftar(queryDaftarTerakhir, statusDaftarTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Status daftar gagal diubah"
            } finally {
                menyimpan = false
            }
        }
    }

    fun hapusDaftar(id: Int, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                repositoryBelanja.hapusDaftar(id)
                pesanSukses = "Daftar belanja berhasil dihapus"
                muatDaftar(queryDaftarTerakhir, statusDaftarTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Daftar belanja gagal dihapus"
            } finally {
                menyimpan = false
            }
        }
    }

    fun pratinjauOtomatis(nama: String, tanggalRencana: String?) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        errorMuat = null
        viewModelScope.launch {
            try {
                pratinjau = repositoryBelanja.pratinjauOtomatis(
                    DaftarOtomatisRequest(
                        nama = nama,
                        tanggalRencana = tanggalRencana,
                        mode = "pratinjau"
                    )
                )
            } catch (e: ServerException) {
                pesanError = e.message
                errorMuat = e.message ?: "Gagal membuat pratinjau otomatis"
            } catch (e: IOException) {
                pesanError = pesanJaringan()
                errorMuat = pesanError
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal membuat pratinjau otomatis"
                errorMuat = pesanError
            } finally {
                menyimpan = false
            }
        }
    }

    fun simpanOtomatis(
        nama: String,
        tanggalRencana: String?,
        onSelesai: (HasilSimpanOtomatis) -> Unit
    ) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                val hasil = repositoryBelanja.simpanOtomatis(
                    DaftarOtomatisRequest(
                        nama = nama,
                        tanggalRencana = tanggalRencana,
                        mode = "simpan"
                    )
                )
                pesanSukses = if (hasil.daftarBaru != null) {
                    "Daftar otomatis berhasil disimpan"
                } else {
                    "Jumlah item daftar yang sudah ada berhasil diperbarui"
                }
                muatDaftar(queryDaftarTerakhir, statusDaftarTerakhir, dariTerakhir, sampaiTerakhir)
                onSelesai(hasil)
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Daftar otomatis gagal disimpan"
            } finally {
                menyimpan = false
            }
        }
    }

    fun tambahItem(request: ItemRequest, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                repositoryBelanja.tambahItem(request)
                pesanSukses = "Item berhasil ditambahkan"
                if (detailIdTerakhir > 0) muatDetail(detailIdTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Item gagal disimpan"
            } finally {
                menyimpan = false
            }
        }
    }

    fun ubahItem(id: Int, request: ItemRequest, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                itemDetail = repositoryBelanja.ubahItem(id, request)
                pesanSukses = "Item berhasil diubah"
                if (detailIdTerakhir > 0) muatDetail(detailIdTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Item gagal diubah"
            } finally {
                menyimpan = false
            }
        }
    }

    // Centang item. Bila hasil memuat saranPenyesuaianStok, layar detail
    // menawarkan konfirmasi lalu memanggil fungsi ini lagi dengan
    // terapkanStok = true (REQ-3.4.7).
    fun centangItem(
        id: Int,
        checked: Boolean,
        terapkanStok: Boolean,
        onSelesai: (ItemDto) -> Unit
    ) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                val hasil = repositoryBelanja.centangItem(id, checked, terapkanStok)
                if (detailIdTerakhir > 0) muatDetail(detailIdTerakhir)
                onSelesai(hasil)
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Status item gagal diubah"
            } finally {
                menyimpan = false
            }
        }
    }

    fun hapusItem(id: Int, onSelesai: () -> Unit) {
        if (menyimpan) return
        menyimpan = true
        pesanError = null
        viewModelScope.launch {
            try {
                repositoryBelanja.hapusItem(id)
                pesanSukses = "Item berhasil dihapus"
                if (detailIdTerakhir > 0) muatDetail(detailIdTerakhir)
                onSelesai()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = pesanJaringan()
            } catch (e: Exception) {
                pesanError = e.message ?: "Item gagal dihapus"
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
