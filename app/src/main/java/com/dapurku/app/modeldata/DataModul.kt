package com.dapurku.app.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class KategoriRingkasan(
    val id: Int,
    val nama: String
)

@Serializable
data class KategoriDto(
    val id: Int,
    val nama: String,
    val deskripsi: String? = null,
    val warna: String? = null,
    val ikon: String? = null,
    val urutan: Int = 0,
    @SerialName("jumlah_bahan")
    val jumlahBahan: Int = 0,
    @SerialName("atribut_tambahan")
    val atributTambahan: JsonObject? = null
)

@Serializable
data class BahanDto(
    val id: Int,
    @SerialName("kategori_id")
    val kategoriId: Int,
    val nama: String,
    val jumlah: Double,
    val satuan: String,
    @SerialName("stok_minimum")
    val stokMinimum: Double,
    @SerialName("status_stok")
    val statusStok: String,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: JsonObject? = null,
    val kategori: KategoriRingkasan? = null
)

@Serializable
data class DashboardSummary(
    @SerialName("total_bahan")
    val totalBahan: Int,
    @SerialName("bahan_aman")
    val bahanAman: Int,
    @SerialName("bahan_menipis")
    val bahanMenipis: Int,
    @SerialName("bahan_habis")
    val bahanHabis: Int,
    @SerialName("daftar_aktif")
    val daftarAktif: Int,
    @SerialName("item_belum_dibeli")
    val itemBelumDibeli: Int,
    @SerialName("pengeluaran_bulan_ini")
    val pengeluaranBulanIni: Double
)

@Serializable
data class KategoriRequest(
    val nama: String,
    val deskripsi: String? = null,
    val warna: String? = null,
    val ikon: String? = null,
    val urutan: Int = 0,
    @SerialName("atribut_tambahan")
    val atributTambahan: Map<String, String>? = null
)

@Serializable
data class BahanRequest(
    @SerialName("kategori_id")
    val kategoriId: Int,
    val nama: String,
    val jumlah: Double,
    val satuan: String,
    @SerialName("stok_minimum")
    val stokMinimum: Double,
    val catatan: String? = null,
    @SerialName("atribut_tambahan")
    val atributTambahan: Map<String, String>? = null
)

@Serializable
data class StokRequest(
    val delta: Double
)
