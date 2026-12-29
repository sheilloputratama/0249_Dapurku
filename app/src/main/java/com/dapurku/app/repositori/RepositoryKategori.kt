package com.dapurku.app.repositori

import com.dapurku.app.apiservice.ServiceApiDapurku
import com.dapurku.app.modeldata.KategoriDto
import com.dapurku.app.modeldata.KategoriRequest
import retrofit2.Response

interface RepositoryKategori {
    suspend fun daftarKategori(q: String? = null): List<KategoriDto>
    suspend fun detailKategori(id: Int): KategoriDto
    suspend fun tambahKategori(request: KategoriRequest): KategoriDto
    suspend fun ubahKategori(id: Int, request: KategoriRequest): KategoriDto
    suspend fun hapusKategori(id: Int)
}

class JaringanRepositoryKategori(
    private val serviceApi: ServiceApiDapurku
) : RepositoryKategori {

    override suspend fun daftarKategori(q: String?): List<KategoriDto> {
        return ServerResponse.tangani(serviceApi.kategori(q = q?.ifBlank { null }))
    }

    override suspend fun detailKategori(id: Int): KategoriDto {
        return ServerResponse.tangani(serviceApi.kategoriDetail(id))
    }

    override suspend fun tambahKategori(request: KategoriRequest): KategoriDto {
        return ServerResponse.tangani(serviceApi.tambahKategori(request))
    }

    override suspend fun ubahKategori(id: Int, request: KategoriRequest): KategoriDto {
        return ServerResponse.tangani(serviceApi.ubahKategori(id, request))
    }

    override suspend fun hapusKategori(id: Int) {
        val response: Response<Void> = serviceApi.hapusKategori(id)
        if (!response.isSuccessful) {
            throw ServerException(ServerResponse.pesanError(response))
        }
    }
}
