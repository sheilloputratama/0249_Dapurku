package com.dapurku.app.repositori

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Enkripsi token sesi memakai Android Keystore (AES-256-GCM) sebelum
// ditulis ke DataStore (SRS 5.3: token disimpan di penyimpanan terenkripsi).
object KriptoSesi {
    private const val ALIAS_KUNCI = "dapurku_sesi_key"
    private const val PENYEDIA = "AndroidKeyStore"
    private const val TRANSFORMASI = "AES/GCM/NoPadding"
    private const val PANJANG_IV = 12
    private const val PANJANG_TAG_BIT = 128
    private const val AWALAN = "enc:"

    private fun ambilKunci(): SecretKey {
        val keyStore = KeyStore.getInstance(PENYEDIA).apply { load(null) }
        val kunci = keyStore.getKey(ALIAS_KUNCI, null) as? SecretKey
        if (kunci != null) return kunci

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PENYEDIA)
        val spesifikasi = KeyGenParameterSpec.Builder(
            ALIAS_KUNCI,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spesifikasi)
        return generator.generateKey()
    }

    fun enkripsi(teks: String): String {
        val cipher = Cipher.getInstance(TRANSFORMASI)
        cipher.init(Cipher.ENCRYPT_MODE, ambilKunci())
        val iv = cipher.iv
        val isi = cipher.doFinal(teks.toByteArray(Charsets.UTF_8))
        val gabung = ByteArray(iv.size + isi.size)
        System.arraycopy(iv, 0, gabung, 0, iv.size)
        System.arraycopy(isi, 0, gabung, iv.size, isi.size)
        return AWALAN + Base64.encodeToString(gabung, Base64.NO_WRAP)
    }

    fun dekripsi(disimpan: String): String? {
        if (!disimpan.startsWith(AWALAN)) {
            // Data lama sebelum enkripsi diaktifkan; tetap bisa dibaca lalu
            // dienkripsi ulang oleh SesiManager.
            return disimpan
        }
        return try {
            val gabung = Base64.decode(disimpan.removePrefix(AWALAN), Base64.NO_WRAP)
            if (gabung.size <= PANJANG_IV) return null
            val iv = gabung.copyOfRange(0, PANJANG_IV)
            val isi = gabung.copyOfRange(PANJANG_IV, gabung.size)
            val cipher = Cipher.getInstance(TRANSFORMASI)
            cipher.init(Cipher.DECRYPT_MODE, ambilKunci(), GCMParameterSpec(PANJANG_TAG_BIT, iv))
            String(cipher.doFinal(isi), Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }
    }

    fun sudahTerenkripsi(disimpan: String?): Boolean =
        disimpan?.startsWith(AWALAN) == true
}
