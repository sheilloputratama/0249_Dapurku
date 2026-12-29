package com.dapurku.app.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class ItemDto(
    val id: Int,
    @SerialName("daftar_id")
    val daftarId: Int,
    @SerialName("bahan_id")
    val bahanId: Int? = null,
    @SerialName("nama_item")
    val namaItem: String,
    val jumlah: Double,
    val satuan: String,
    @SerialName("harga_estimasi")
    val hargaEstimasi: Double? = null,
    @SerialName("is_checked")
    val isChecked: Boolean = false,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: JsonObject? = null,
    val subtotal: Double? = null,
    // Hanya ada di respons PATCH check (D.7), bukan di semua respons item.
    @SerialName("saran_penyesuaian_stok")
    val saranPenyesuaianStok: SaranStokDto? = null,
    @SerialName("stok_diterapkan")
    val stokDiterapkan: Boolean? = null
)

@Serializable
data class SaranStokDto(
    @SerialName("bahan_id")
    val bahanId: Int,
    val delta: Double
)

@Serializable
data class DaftarDto(
    val id: Int,
    @SerialName("dibuat_oleh")
    val dibuatOleh: Int,
    val nama: String,
    @SerialName("tanggal_rencana")
    val tanggalRencana: String? = null,
    val status: String,
    val sumber: String,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: JsonObject? = null,
    @SerialName("jumlah_item")
    val jumlahItem: Int = 0,
    @SerialName("item_tercentang")
    val itemTercentang: Int = 0,
    @SerialName("total_estimasi")
    val totalEstimasi: Double = 0.0,
    val items: List<ItemDto>? = null,
    @SerialName("bisa_dibuat_riwayat")
    val bisaDibuatRiwayat: Boolean? = null
)

@Serializable
data class ItemUsulanDto(
    @SerialName("bahan_id")
    val bahanId: Int,
    @SerialName("nama_item")
    val namaItem: String,
    val jumlah: Double,
    val satuan: String,
    val alasan: String,
    @SerialName("sudah_ada")
    val sudahAda: Boolean = false,
    @SerialName("item_id_terdaftar")
    val itemIdTerdaftar: Int? = null,
    @SerialName("daftar_id_terdaftar")
    val daftarIdTerdaftar: Int? = null
)

@Serializable
data class DaftarOtomatisData(
    val sumber: String,
    @SerialName("total_item")
    val totalItem: Int,
    val items: List<ItemUsulanDto> = emptyList()
)

@Serializable
data class DaftarRequest(
    val nama: String,
    @SerialName("tanggal_rencana")
    val tanggalRencana: String? = null,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: Map<String, String>? = null
)

@Serializable
data class DaftarOtomatisRequest(
    val nama: String,
    @SerialName("tanggal_rencana")
    val tanggalRencana: String? = null,
    val mode: String,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: Map<String, String>? = null
)

@Serializable
data class StatusDaftarRequest(
    val status: String
)

@Serializable
data class ItemRequest(
    @SerialName("daftar_id")
    val daftarId: Int,
    @SerialName("bahan_id")
    val bahanId: Int? = null,
    @SerialName("nama_item")
    val namaItem: String,
    val jumlah: Double,
    val satuan: String,
    @SerialName("harga_estimasi")
    val hargaEstimasi: Double? = null,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: Map<String, String>? = null
)

@Serializable
data class CheckItemRequest(
    @SerialName("is_checked")
    val isChecked: Boolean
)

@Serializable
data class ItemTerupdateDto(
    @SerialName("bahan_id")
    val bahanId: Int,
    @SerialName("nama_item")
    val namaItem: String,
    @SerialName("item_id")
    val itemId: Int,
    @SerialName("jumlah_baru")
    val jumlahBaru: Double
)

// Bentuk data GET /daftar-belanja/{id}/item di backend.
@Serializable
data class ItemListData(
    val items: List<ItemDto> = emptyList(),
    @SerialName("total_estimasi")
    val totalEstimasi: Double = 0.0,
    @SerialName("item_tercentang")
    val itemTercentang: Int = 0,
    @SerialName("jumlah_item")
    val jumlahItem: Int = 0
)
