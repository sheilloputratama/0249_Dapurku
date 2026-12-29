package com.dapurku.app.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dapurku.app.modeldata.BahanDto
import com.dapurku.app.modeldata.DashboardSummary
import com.dapurku.app.repositori.RepositoryDashboard
import com.dapurku.app.repositori.ServerException
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiBeranda {
    object Loading : StatusUiBeranda
    data class Success(
        val ringkasan: DashboardSummary,
        val bahanMenipis: List<BahanDto>
    ) : StatusUiBeranda

    data class Error(val pesan: String) : StatusUiBeranda
}

class BerandaViewModel(private val repositoryDashboard: RepositoryDashboard) : ViewModel() {

    var status: StatusUiBeranda by mutableStateOf(StatusUiBeranda.Loading)
        private set

    // Pesan kegagalan muat terakhir; saat data lama masih ada, data lama
    // tetap ditampilkan bersama pesan ini (SRS 4.4: data terakhir tetap tampil).
    var pesanGagalMuat: String? by mutableStateOf(null)
        private set

    private var dataTerakhir: StatusUiBeranda.Success? = null

    fun muat() {
        viewModelScope.launch {
            if (dataTerakhir == null) {
                status = StatusUiBeranda.Loading
            }
            pesanGagalMuat = null
            try {
                val baru = StatusUiBeranda.Success(
                    ringkasan = repositoryDashboard.ringkasan(),
                    bahanMenipis = repositoryDashboard.bahanMenipis()
                )
                dataTerakhir = baru
                status = baru
            } catch (e: ServerException) {
                tanganiGagal(e.message ?: "Gagal memuat beranda")
            } catch (e: IOException) {
                tanganiGagal("Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator.")
            } catch (e: Exception) {
                tanganiGagal(e.message ?: "Gagal memuat beranda")
            }
        }
    }

    private fun tanganiGagal(pesan: String) {
        val lama = dataTerakhir
        if (lama != null) {
            status = lama
            pesanGagalMuat = pesan
        } else {
            status = StatusUiBeranda.Error(pesan)
        }
    }
}
