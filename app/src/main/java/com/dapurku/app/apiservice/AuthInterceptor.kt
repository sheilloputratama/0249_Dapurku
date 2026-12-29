package com.dapurku.app.apiservice

import com.dapurku.app.modeldata.RefreshRequest
import com.dapurku.app.repositori.SesiManager
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import kotlinx.coroutines.runBlocking

// Menyisipkan header Authorization: Bearer <access_token> ke setiap
// permintaan keluar (SRS D.1/D.10), selama token ada di memori sesi.
class AuthInterceptor(private val sesi: SesiManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val builder = chain.request().newBuilder()
            .header("Accept", "application/json")
        val token = sesi.accessTokenCache
        if (!token.isNullOrEmpty()) {
            builder.header("Authorization", "Bearer $token")
        }
        return chain.proceed(builder.build())
    }
}

// Bila server membalas 401: tukar refresh token dengan access token baru
// sekali, lalu ulangi permintaan semula (REQ-3.0.4). Header
// X-Dapurku-Retry adalah penanda agar tidak terjadi perulangan abadi.
class TokenAuthenticator(
    private val sesi: SesiManager,
    private val refreshApi: RefreshApiDapurku
) : Authenticator {

    private val kunci = Any()

    override fun authenticate(route: okhttp3.Route?, response: Response): Request? {
        // Satu percobaan refresh per permintaan asli, cukup.
        if (responseCount(response) >= 2) return null
        if (response.request.header("X-Dapurku-Retry") != null) return null

        synchronized(kunci) {
            val refreshToken = sesi.refreshTokenCache ?: return null
            val hasil = try {
                refreshApi.refreshSync(RefreshRequest(refreshToken)).execute()
            } catch (e: Exception) {
                null
            }
            val accessBaru = hasil?.body()?.data?.accessToken
            if (hasil == null || !hasil.isSuccessful || accessBaru.isNullOrEmpty()) {
                runBlocking { sesi.hapusSesi() }
                return null
            }
            runBlocking { sesi.simpanSesi(accessBaru, refreshToken) }
            return response.request.newBuilder()
                .header("Authorization", "Bearer $accessBaru")
                .header("X-Dapurku-Retry", "1")
                .build()
        }
    }

    private fun responseCount(response: Response): Int {
        var prior: Response? = response
        var count = 0
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
