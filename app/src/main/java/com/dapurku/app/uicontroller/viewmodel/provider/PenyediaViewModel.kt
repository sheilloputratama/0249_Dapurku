package com.dapurku.app.uicontroller.viewmodel.provider

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dapurku.app.repositori.AplikasiDapurku
import com.dapurku.app.uicontroller.viewmodel.AuthViewModel
import com.dapurku.app.uicontroller.viewmodel.BelanjaViewModel
import com.dapurku.app.uicontroller.viewmodel.BerandaViewModel
import com.dapurku.app.uicontroller.viewmodel.BahanViewModel
import com.dapurku.app.uicontroller.viewmodel.KategoriViewModel
import com.dapurku.app.uicontroller.viewmodel.RiwayatViewModel

fun CreationExtras.aplikasiDapurku(): AplikasiDapurku = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                as AplikasiDapurku
        )

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                aplikasiDapurku().container.repositoryAuth
            )
        }
        initializer {
            KategoriViewModel(
                aplikasiDapurku().container.repositoryKategori
            )
        }
        initializer {
            BahanViewModel(
                aplikasiDapurku().container.repositoryBahan,
                aplikasiDapurku().container.repositoryKategori
            )
        }
        initializer {
            BerandaViewModel(
                aplikasiDapurku().container.repositoryDashboard
            )
        }
        initializer {
            BelanjaViewModel(
                aplikasiDapurku().container.repositoryBelanja,
                aplikasiDapurku().container.repositoryBahan
            )
        }
        initializer {
            RiwayatViewModel(
                aplikasiDapurku().container.repositoryRiwayat
            )
        }
    }
}
