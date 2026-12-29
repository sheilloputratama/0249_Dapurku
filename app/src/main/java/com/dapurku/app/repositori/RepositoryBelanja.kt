package com.dapurku.app.repositori

import com.dapurku.app.apiservice.ServiceApiDapurku
import com.dapurku.app.modeldata.CheckItemRequest
import com.dapurku.app.modeldata.DaftarDto
import com.dapurku.app.modeldata.DaftarOtomatisData
import com.dapurku.app.modeldata.DaftarOtomatisRequest
import com.dapurku.app.modeldata.DaftarRequest
import com.dapurku.app.modeldata.ItemDto
import com.dapurku.app.modeldata.ItemListData
import com.dapurku.app.modeldata.ItemRequest
import com.dapurku.app.modeldata.ItemTerupdateDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import retrofit2.Response

data class HasilSimpanOtomatis(
    val daftarBaru: DaftarDto?,
    val itemsDiupdate: List<ItemTerupdateDto>
)

interface RepositoryBelanja {
    suspend fun daftarBelanja(
        q: String? = null,
        status: String? = null,
        from: String? = null,
        to: String? = null
    ): List<DaftarDto>
    suspend fun detailDaftar(id: Int): DaftarDto
    suspend fun tambahDaftar(request: DaftarRequest): DaftarDto
    suspend fun ubahDaftar(id: Int, request: DaftarRequest): DaftarDto
    suspend fun ubahStatusDaftar(id: Int, status: String): DaftarDto
    suspend fun hapusDaftar(id: Int)
    suspend fun pratinjauOtomatis(request: DaftarOtomatisRequest): DaftarOtomatisData
    suspend fun simpanOtomatis(request: DaftarOtomatisRequest): HasilSimpanOtomatis
    suspend fun daftarItem(daftarId: Int, q: String? = null): ItemListData
    suspend fun detailItem(id: Int): ItemDto
    suspend fun tambahItem(request: ItemRequest): ItemDto
    suspend fun ubahItem(id: Int, request: ItemRequest): ItemDto
    suspend fun centangItem(id: Int, checked: Boolean, terapkanStok: Boolean): ItemDto
    suspend fun hapusItem(id: Int)
}

class JaringanRepositoryBelanja(
    private val serviceApi: ServiceApiDapurku
) : RepositoryBelanja {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    override suspend fun daftarBelanja(
        q: String?,
        status: String?,
        from: String?,
        to: String?
    ): List<DaftarDto> {
        return ServerResponse.tangani(
            serviceApi.daftarBelanja(
                q = q?.ifBlank { null },
                status = status,
                from = from,
                to = to
            )
        )
    }

    override suspend fun detailDaftar(id: Int): DaftarDto {
        return ServerResponse.tangani(serviceApi.daftarBelanjaDetail(id))
    }

    override suspend fun tambahDaftar(request: DaftarRequest): DaftarDto {
        return ServerResponse.tangani(serviceApi.tambahDaftarBelanja(request))
    }

    override suspend fun ubahDaftar(id: Int, request: DaftarRequest): DaftarDto {
        return ServerResponse.tangani(serviceApi.ubahDaftarBelanja(id, request))
    }

    override suspend fun ubahStatusDaftar(id: Int, status: String): DaftarDto {
        return ServerResponse.tangani(
            serviceApi.ubahStatusDaftarBelanja(id, com.dapurku.app.modeldata.StatusDaftarRequest(status))
        )
    }

    override suspend fun hapusDaftar(id: Int) {
        hapusSukses(serviceApi.hapusDaftarBelanja(id))
    }

    override suspend fun pratinjauOtomatis(request: DaftarOtomatisRequest): DaftarOtomatisData {
        return ServerResponse.tangani(serviceApi.pratinjauDaftarOtomatis(request))
    }

    override suspend fun simpanOtomatis(request: DaftarOtomatisRequest): HasilSimpanOtomatis {
        val response = serviceApi.simpanDaftarOtomatis(request)
        if (!response.isSuccessful) {
            throw ServerException(ServerResponse.pesanError(response))
        }
        val data = response.body()?.data
            ?: throw ServerException("Respons server kosong")
        val diupdate = (data as? JsonObject)?.get("items_diupdate")?.let {
            json.decodeFromJsonElement<List<ItemTerupdateDto>>(it)
        } ?: emptyList()
        val daftarBaru = if (data is JsonObject && data.containsKey("id")) {
            json.decodeFromJsonElement<DaftarDto>(data)
        } else {
            null
        }
        return HasilSimpanOtomatis(daftarBaru = daftarBaru, itemsDiupdate = diupdate)
    }

    override suspend fun daftarItem(daftarId: Int, q: String?): ItemListData {
        return ServerResponse.tangani(
            serviceApi.daftarItem(daftarId, q = q?.ifBlank { null })
        )
    }

    override suspend fun detailItem(id: Int): ItemDto {
        return ServerResponse.tangani(serviceApi.itemDetail(id))
    }

    override suspend fun tambahItem(request: ItemRequest): ItemDto {
        return ServerResponse.tangani(serviceApi.tambahItem(request))
    }

    override suspend fun ubahItem(id: Int, request: ItemRequest): ItemDto {
        return ServerResponse.tangani(serviceApi.ubahItem(id, request))
    }

    override suspend fun centangItem(id: Int, checked: Boolean, terapkanStok: Boolean): ItemDto {
        return ServerResponse.tangani(
            serviceApi.centangItem(
                id,
                CheckItemRequest(checked),
                terapkanStok = if (terapkanStok) true else null
            )
        )
    }

    override suspend fun hapusItem(id: Int) {
        hapusSukses(serviceApi.hapusItem(id))
    }

    private fun hapusSukses(response: Response<Void>) {
        if (!response.isSuccessful) {
            throw ServerException(ServerResponse.pesanError(response))
        }
    }
}
