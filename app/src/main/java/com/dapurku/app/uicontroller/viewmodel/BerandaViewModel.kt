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

    fun muat() {
        viewModelScope.launch {
            status = StatusUiBeranda.Loading
            status = try {
                StatusUiBeranda.Success(
                    ringkasan = repositoryDashboard.ringkasan(),
                    bahanMenipis = repositoryDashboard.bahanMenipis()
                )
            } catch (e: ServerException) {
                StatusUiBeranda.Error(e.message ?: "Gagal memuat beranda")
            } catch (e: IOException) {
                StatusUiBeranda.Error(
                    "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
                )
            } catch (e: Exception) {
                StatusUiBeranda.Error(e.message ?: "Gagal memuat beranda")
            }
        }
    }
}
