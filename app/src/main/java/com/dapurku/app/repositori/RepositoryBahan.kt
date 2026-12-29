package com.dapurku.app.repositori

import com.dapurku.app.apiservice.ServiceApiDapurku
import com.dapurku.app.modeldata.BahanDto
import com.dapurku.app.modeldata.BahanRequest
import com.dapurku.app.modeldata.StokRequest
import retrofit2.Response

interface RepositoryBahan {
    suspend fun daftarBahan(
        q: String? = null,
        kategoriId: Int? = null,
        status: String? = null,
        sort: String? = null,
        order: String? = null
    ): List<BahanDto>

    suspend fun detailBahan(id: Int): BahanDto
    suspend fun tambahBahan(request: BahanRequest): BahanDto
    suspend fun ubahBahan(id: Int, request: BahanRequest): BahanDto
    suspend fun sesuaikanStok(id: Int, delta: Double): BahanDto
    suspend fun hapusBahan(id: Int)
}

class JaringanRepositoryBahan(
    private val serviceApi: ServiceApiDapurku
) : RepositoryBahan {

    override suspend fun daftarBahan(
        q: String?,
        kategoriId: Int?,
        status: String?,
        sort: String?,
        order: String?
    ): List<BahanDto> {
        return ServerResponse.tangani(
            serviceApi.bahan(
                q = q?.ifBlank { null },
                kategoriId = kategoriId,
                status = status,
                sort = sort,
                order = order
            )
        )
    }

    override suspend fun detailBahan(id: Int): BahanDto {
        return ServerResponse.tangani(serviceApi.bahanDetail(id))
    }

    override suspend fun tambahBahan(request: BahanRequest): BahanDto {
        return ServerResponse.tangani(serviceApi.tambahBahan(request))
    }

    override suspend fun ubahBahan(id: Int, request: BahanRequest): BahanDto {
        return ServerResponse.tangani(serviceApi.ubahBahan(id, request))
    }

    override suspend fun sesuaikanStok(id: Int, delta: Double): BahanDto {
        return ServerResponse.tangani(serviceApi.ubahStok(id, StokRequest(delta)))
    }

    override suspend fun hapusBahan(id: Int) {
        val response: Response<Void> = serviceApi.hapusBahan(id)
        if (!response.isSuccessful) {
            throw ServerException(ServerResponse.pesanError(response))
        }
    }
}
