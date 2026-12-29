package com.dapurku.app.repositori

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStoreSesi by preferencesDataStore(name = "sesi_dapurku")

// Penyimpanan token sesi di DataStore (SRS 4.3: bukan Room Database).
// Cache di memori dibutuhkan AuthInterceptor/Authenticator yang sinkron.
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
        accessTokenCache = prefs[kunciAccess]
        refreshTokenCache = prefs[kunciRefresh]
    }

    suspend fun simpanSesi(accessToken: String, refreshToken: String?) {
        appContext.dataStoreSesi.edit { prefs ->
            prefs[kunciAccess] = accessToken
            if (refreshToken != null) {
                prefs[kunciRefresh] = refreshToken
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
