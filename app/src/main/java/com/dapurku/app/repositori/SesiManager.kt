package com.dapurku.app.repositori

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStoreSesi by preferencesDataStore(name = "sesi_dapurku")

// Penyimpanan token sesi di DataStore (SRS 4.3: bukan Room Database).
// Nilai token dienkripsi AES-GCM lewat Android Keystore sebelum ditulis
// (SRS 5.3). Cache di memori dibutuhkan AuthInterceptor/Authenticator
// yang sinkron.
class SesiManager(context: Context) {
    private val appContext = context.applicationContext

    @Volatile
    var accessTokenCache: String? = null
        private set

    @Volatile
    var refreshTokenCache: String? = null
        private set

    private val kunciAccess = stringPreferencesKey("access_token")
    private val kunciRefresh = stringPreferencesKey("refresh_token")

    suspend fun muatSesi() {
        val prefs = appContext.dataStoreSesi.data.first()
        val tersimpanAccess = prefs[kunciAccess]
        val tersimpanRefresh = prefs[kunciRefresh]
        val access = tersimpanAccess?.let { KriptoSesi.dekripsi(it) }
        val refresh = tersimpanRefresh?.let { KriptoSesi.dekripsi(it) }
        accessTokenCache = access
        refreshTokenCache = refresh

        // Migrasi nilai lama yang masih tersimpan apa adanya menjadi terenkripsi.
        val accessPerluEnkripsi = tersimpanAccess != null && access != null &&
            !KriptoSesi.sudahTerenkripsi(tersimpanAccess)
        val refreshPerluEnkripsi = tersimpanRefresh != null && refresh != null &&
            !KriptoSesi.sudahTerenkripsi(tersimpanRefresh)
        if (accessPerluEnkripsi || refreshPerluEnkripsi) {
            appContext.dataStoreSesi.edit { prefsEdit ->
                if (accessPerluEnkripsi) {
                    prefsEdit[kunciAccess] = try {
                        KriptoSesi.enkripsi(access!!)
                    } catch (e: Exception) {
                        tersimpanAccess!!
                    }
                }
                if (refreshPerluEnkripsi) {
                    prefsEdit[kunciRefresh] = try {
                        KriptoSesi.enkripsi(refresh!!)
                    } catch (e: Exception) {
                        tersimpanRefresh!!
                    }
                }
            }
        }
    }

    suspend fun simpanSesi(accessToken: String, refreshToken: String?) {
        val accessTerenkripsi = KriptoSesi.enkripsi(accessToken)
        val refreshTerenkripsi = refreshToken?.let { KriptoSesi.enkripsi(it) }
        appContext.dataStoreSesi.edit { prefs ->
            prefs[kunciAccess] = accessTerenkripsi
            if (refreshTerenkripsi != null) {
                prefs[kunciRefresh] = refreshTerenkripsi
            }
        }
        accessTokenCache = accessToken
        if (refreshToken != null) {
            refreshTokenCache = refreshToken
        }
    }

    suspend fun hapusSesi() {
        appContext.dataStoreSesi.edit { it.clear() }
        accessTokenCache = null
        refreshTokenCache = null
    }

    fun sudahLogin(): Boolean = !refreshTokenCache.isNullOrEmpty()
}
