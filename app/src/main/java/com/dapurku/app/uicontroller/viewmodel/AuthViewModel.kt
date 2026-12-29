package com.dapurku.app.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dapurku.app.modeldata.UserData
import com.dapurku.app.repositori.ServerException
import com.dapurku.app.repositori.RepositoryAuth
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusSesi {
    object Memeriksa : StatusSesi
    object BelumLogin : StatusSesi
    data class SudahLogin(val user: UserData) : StatusSesi
}

class AuthViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusSesi: StatusSesi by mutableStateOf(StatusSesi.Memeriksa)
        private set

    var user: UserData? by mutableStateOf(null)
        private set

    var loading: Boolean by mutableStateOf(false)
        private set

    var pesanError: String? by mutableStateOf(null)
        private set

    // Dipakai Splash: muat token tersimpan, lalu verifikasi lewat /auth/me.
    // keputusan(true) bila sesi valid, keputusan(false) bila harus ke Login.
    fun periksaSesi(keputusan: (sudahLogin: Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                if (!repositoryAuth.muatSesi()) {
                    statusSesi = StatusSesi.BelumLogin
                    keputusan(false)
                    return@launch
                }
                val profil = repositoryAuth.profilSaya()
                user = profil
                statusSesi = StatusSesi.SudahLogin(profil)
                keputusan(true)
            } catch (e: Exception) {
                // Refresh token tidak valid / server tidak terjangkau:
                // pengguna diarahkan ke Login untuk masuk ulang.
                statusSesi = StatusSesi.BelumLogin
                keputusan(false)
            }
        }
    }

    fun login(email: String, password: String, berhasil: () -> Unit) {
        if (loading) return
        loading = true
        pesanError = null
        viewModelScope.launch {
            try {
                val data = repositoryAuth.login(email, password)
                user = data.user
                statusSesi = StatusSesi.SudahLogin(data.user)
                berhasil()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
            } catch (e: Exception) {
                pesanError = e.message ?: "Login gagal"
            } finally {
                loading = false
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        password: String,
        confirmPassword: String?,
        berhasil: () -> Unit
    ) {
        if (loading) return
        loading = true
        pesanError = null
        viewModelScope.launch {
            try {
                repositoryAuth.register(nama, email, password, confirmPassword)
                berhasil()
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: IOException) {
                pesanError = "Tidak dapat terhubung ke server. Periksa XAMPP dan jaringan emulator."
            } catch (e: Exception) {
                pesanError = e.message ?: "Registrasi gagal"
            } finally {
                loading = false
            }
        }
    }

    fun muatProfil() {
        if (user != null || loading) return
        viewModelScope.launch {
            try {
                val profil = repositoryAuth.profilSaya()
                user = profil
                statusSesi = StatusSesi.SudahLogin(profil)
            } catch (e: ServerException) {
                pesanError = e.message
            } catch (e: Exception) {
                pesanError = "Gagal memuat profil pengguna"
            }
        }
    }

    fun logout(selesai: () -> Unit) {
        if (loading) return
        loading = true
        pesanError = null
        viewModelScope.launch {
            try {
                repositoryAuth.logout()
            } finally {
                user = null
                statusSesi = StatusSesi.BelumLogin
                loading = false
                selesai()
            }
        }
    }

    fun bersihkanPesanError() {
        pesanError = null
    }
}
