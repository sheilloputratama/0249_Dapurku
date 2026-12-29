package com.dapurku.app.repositori

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Memantau koneksi jaringan perangkat untuk ketentuan luring SRS 4.4:
// saat luring tampilkan data terakhir yang berhasil dimuat dan nonaktifkan
// aksi simpan dengan pesan yang jelas.
object PemantauKoneksi {
    private val _online = MutableStateFlow(true)
    val online: StateFlow<Boolean> = _online

    @Volatile
    private var sudahMulai = false

    fun mulai(context: Context) {
        if (sudahMulai) return
        sudahMulai = true
        val cm = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return
        _online.value = statusSekarang(cm)
        try {
            val permintaan = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(permintaan, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _online.value = statusSekarang(cm)
                }

                override fun onLost(network: Network) {
                    _online.value = statusSekarang(cm)
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    _online.value = statusSekarang(cm)
                }
            })
        } catch (e: Exception) {
            // Bila perangkat tidak mengizinkan callback, anggap online agar
            // kegagalan tetap ditangani oleh lapisan jaringan biasa.
            _online.value = true
        }
    }

    private fun statusSekarang(cm: ConnectivityManager): Boolean {
        return try {
            val jaringan = cm.activeNetwork ?: return false
            val kapabilitas = cm.getNetworkCapabilities(jaringan) ?: return false
            kapabilitas.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            true
        }
    }
}
