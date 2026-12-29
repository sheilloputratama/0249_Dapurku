package com.dapurku.app.repositori

import android.app.Application
import android.content.Context
import com.dapurku.app.BuildConfig
import com.dapurku.app.apiservice.AuthInterceptor
import com.dapurku.app.apiservice.RefreshApiDapurku
import com.dapurku.app.apiservice.RetryInterceptor
import com.dapurku.app.apiservice.ServiceApiDapurku
import com.dapurku.app.apiservice.TokenAuthenticator
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sesiManager: SesiManager
    val serviceApiDapurku: ServiceApiDapurku
    val repositoryAuth: RepositoryAuth
    val repositoryKategori: RepositoryKategori
    val repositoryBahan: RepositoryBahan
    val repositoryDashboard: RepositoryDashboard
    val repositoryBelanja: RepositoryBelanja
    val repositoryRiwayat: RepositoryRiwayat
}

private val json = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
    isLenient = true
    encodeDefaults = true
}

// Perakitan jaringan mengikuti pola ContainerApp pertemuan12, dengan
// AuthInterceptor + TokenAuthenticator tambahan untuk sesi JWT Dapurku.
class DefaultContainerApp(context: Context) : ContainerApp {

    override val sesiManager: SesiManager by lazy { SesiManager(context) }

    // Debug log sengaja BASIC, bukan BODY: header Authorization tidak
    // boleh tertulis ke log (SRS 5.3).
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // Client polos khusus refresh token di dalam Authenticator.
    private val refreshApi: RefreshApiDapurku by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(loggingInterceptor)
                    .build()
            )
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RefreshApiDapurku::class.java)
    }

    // SRS 4.4: timeout koneksi 30 detik dan retry maksimal dua kali untuk
    // kegagalan sementara pada permintaan GET.
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .addInterceptor(loggingInterceptor)
        .addInterceptor(RetryInterceptor(maksRetry = 2))
        .addInterceptor(AuthInterceptor(sesiManager))
        .authenticator(TokenAuthenticator(sesiManager, refreshApi))
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()

    override val serviceApiDapurku: ServiceApiDapurku by lazy {
        retrofit.create(ServiceApiDapurku::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiDapurku, sesiManager)
    }

    override val repositoryKategori: RepositoryKategori by lazy {
        JaringanRepositoryKategori(serviceApiDapurku)
    }

    override val repositoryBahan: RepositoryBahan by lazy {
        JaringanRepositoryBahan(serviceApiDapurku)
    }

    override val repositoryDashboard: RepositoryDashboard by lazy {
        JaringanRepositoryDashboard(serviceApiDapurku)
    }

    override val repositoryBelanja: RepositoryBelanja by lazy {
        JaringanRepositoryBelanja(serviceApiDapurku)
    }

    override val repositoryRiwayat: RepositoryRiwayat by lazy {
        JaringanRepositoryRiwayat(serviceApiDapurku)
    }
}

class AplikasiDapurku : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
        // Pantau koneksi perangkat untuk perilaku luring SRS 4.4.
        PemantauKoneksi.mulai(this)
    }
}
