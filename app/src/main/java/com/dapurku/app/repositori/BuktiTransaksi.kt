package com.dapurku.app.repositori

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

// Penyimpanan lokal bukti transaksi di direktori khusus aplikasi
// (SRS 4.2, 5.3, 6) dan dibagikan lewat FileProvider.
object BuktiTransaksi {
    private const val NAMA_DIREKTORI = "bukti_transaksi"

    fun direktori(context: Context): File {
        val dir = File(context.filesDir, NAMA_DIREKTORI)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun ekstensiDariMime(mime: String?): String {
        return when (mime?.lowercase()) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "application/pdf" -> "pdf"
            else -> "jpg"
        }
    }

    fun simpanDariUri(
        context: Context,
        uri: Uri,
        riwayatId: Int,
        mime: String?
    ): File {
        val ext = ekstensiDariMime(mime)
        val tujuan = File(
            direktori(context),
            "bukti_${riwayatId}_${System.currentTimeMillis()}.$ext"
        )
        val masukan = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Berkas bukti tidak dapat dibaca")
        masukan.use { input ->
            tujuan.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        // Hapus salinan lokal lama setelah berkas baru berhasil disimpan.
        hapusLokalKecuali(context, riwayatId, tujuan)
        return tujuan
    }

    fun cariLokal(context: Context, riwayatId: Int): File? {
        return direktori(context).listFiles()
            ?.filter { it.isFile && it.name.startsWith("bukti_${riwayatId}_") }
            ?.maxByOrNull { it.lastModified() }
    }

    fun hapusLokal(context: Context, riwayatId: Int) {
        hapusLokalKecuali(context, riwayatId, null)
    }

    private fun hapusLokalKecuali(context: Context, riwayatId: Int, kecuali: File?) {
        direktori(context).listFiles()
            ?.filter {
                it.isFile && it.name.startsWith("bukti_${riwayatId}_") &&
                    it.absolutePath != kecuali?.absolutePath
            }
            ?.forEach { runCatching { it.delete() } }
    }

    fun uriFileProvider(context: Context, berkas: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            berkas
        )
    }
}
