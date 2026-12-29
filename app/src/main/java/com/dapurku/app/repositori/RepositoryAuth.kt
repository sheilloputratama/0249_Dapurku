package com.dapurku.app.repositori

import com.dapurku.app.apiservice.ServiceApiDapurku
import com.dapurku.app.modeldata.LoginData
import com.dapurku.app.modeldata.LoginRequest
import com.dapurku.app.modeldata.LogoutRequest
import com.dapurku.app.modeldata.RegisterRequest
import com.dapurku.app.modeldata.UserData

interface RepositoryAuth {
    suspend fun muatSesi(): Boolean
    suspend fun login(email: String, password: String): LoginData
    suspend fun register(
        nama: String,
        email: String,
        password: String,
        confirmPassword: String?
    ): UserData

    suspend fun profilSaya(): UserData
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiDapurku,
    private val sesi: SesiManager
) : RepositoryAuth {

    override suspend fun muatSesi(): Boolean {
        sesi.muatSesi()
        return sesi.sudahLogin()
    }

    override suspend fun login(email: String, password: String): LoginData {
        val data = ServerResponse.tangani(serviceApi.login(LoginRequest(email, password)))
        sesi.simpanSesi(data.accessToken, data.refreshToken)
        return data
    }

    override suspend fun register(
        nama: String,
        email: String,
        password: String,
        confirmPassword: String?
    ): UserData {
        return ServerResponse.tangani(
            serviceApi.register(
                RegisterRequest(
                    nama = nama,
                    email = email,
                    password = password,
                    confirmPassword = confirmPassword
                )
            )
        )
    }

    override suspend fun profilSaya(): UserData {
        return ServerResponse.tangani(serviceApi.me())
    }

    override suspend fun logout() {
        try {
            serviceApi.logout(LogoutRequest(sesi.refreshTokenCache))
        } catch (e: Exception) {
            // Gagal jaringan saat logout tidak boleh menghalangi
            // pembersihan sesi lokal (REQ-3.0.5).
        } finally {
            sesi.hapusSesi()
        }
    }

}
