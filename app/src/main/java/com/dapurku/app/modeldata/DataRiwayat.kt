package com.dapurku.app.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class RiwayatItemDto(
    val id: Int,
    @SerialName("nama_item")
    val namaItem: String,
    val jumlah: Double,
    val satuan: String,
    @SerialName("harga_estimasi")
    val hargaEstimasi: Double? = null,
    val subtotal: Double? = null
)

@Serializable
data class RiwayatDto(
    val id: Int,
    @SerialName("daftar_id")
    val daftarId: Int? = null,
    @SerialName("tanggal_belanja")
    val tanggalBelanja: String,
    @SerialName("total_biaya")
    val totalBiaya: Double,
    val toko: String? = null,
    @SerialName("bukti_path")
    val buktiPath: String? = null,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: JsonObject? = null,
    val items: List<RiwayatItemDto>? = null
)

@Serializable
data class TrenRiwayatDto(
    val bulan: String,
    val total: Double
)

@Serializable
data class RiwayatRingkasanDto(
    @SerialName("bulan_ini")
    val bulanIni: Double,
    @SerialName("jumlah_belanja_bulan_ini")
    val jumlahBelanjaBulanIni: Int,
    @SerialName("rata_rata_per_belanja")
    val rataRataPerBelanja: Double,
    val tren: List<TrenRiwayatDto> = emptyList()
)

@Serializable
data class RiwayatRequest(
    @SerialName("daftar_id")
    val daftarId: Int? = null,
    @SerialName("tanggal_belanja")
    val tanggalBelanja: String? = null,
    @SerialName("total_biaya")
    val totalBiaya: Double? = null,
    val toko: String? = null,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: Map<String, String>? = null
)
