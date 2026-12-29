package com.dapurku.app.repositori

import com.dapurku.app.apiservice.ServiceApiDapurku
import com.dapurku.app.modeldata.RiwayatDto
import com.dapurku.app.modeldata.RiwayatRequest
import com.dapurku.app.modeldata.RiwayatRingkasanDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import java.io.File

interface RepositoryRiwayat {
    suspend fun daftarRiwayat(
        q: String? = null,
        totalMin: Double? = null,
        totalMax: Double? = null,
        from: String? = null,
        to: String? = null,
        toko: String? = null
    ): List<RiwayatDto>

    suspend fun ringkasan(): RiwayatRingkasanDto
    suspend fun detailRiwayat(id: Int): RiwayatDto
    suspend fun tambahRiwayat(request: RiwayatRequest): RiwayatDto
    suspend fun ubahRiwayat(id: Int, request: RiwayatRequest): RiwayatDto
    suspend fun uploadBukti(id: Int, file: File): RiwayatDto
    suspend fun hapusRiwayat(id: Int)
}

class JaringanRepositoryRiwayat(
    private val serviceApi: ServiceApiDapurku
) : RepositoryRiwayat {

    override suspend fun daftarRiwayat(
        q: String?,
        totalMin: Double?,
        totalMax: Double?,
        from: String?,
        to: String?,
        toko: String?
    ): List<RiwayatDto> {
        return ServerResponse.tangani(
            serviceApi.riwayatBelanja(
                q = q?.ifBlank { null },
                toko = toko?.ifBlank { null },
                totalMin = totalMin,
                totalMax = totalMax,
                from = from,
                to = to
            )
        )
    }

    override suspend fun ringkasan(): RiwayatRingkasanDto {
        return ServerResponse.tangani(serviceApi.riwayatRingkasan())
    }

    override suspend fun detailRiwayat(id: Int): RiwayatDto {
        return ServerResponse.tangani(serviceApi.riwayatDetail(id))
    }

    override suspend fun tambahRiwayat(request: RiwayatRequest): RiwayatDto {
        return ServerResponse.tangani(serviceApi.tambahRiwayat(request))
    }

    override suspend fun ubahRiwayat(id: Int, request: RiwayatRequest): RiwayatDto {
        return ServerResponse.tangani(serviceApi.ubahRiwayat(id, request))
    }

    override suspend fun uploadBukti(id: Int, file: File): RiwayatDto {
        val mediaType = when (file.extension.lowercase()) {
            "png" -> "image/png"
            "webp" -> "image/webp"
            "pdf" -> "application/pdf"
            else -> "image/jpeg"
        }
        val bagian = MultipartBody.Part.createFormData(
            "bukti",
            file.name,
            file.asRequestBody(mediaType.toMediaType())
        )
        return ServerResponse.tangani(serviceApi.uploadBuktiRiwayat(id, bagian))
    }

    override suspend fun hapusRiwayat(id: Int) {
        val response: Response<Void> = serviceApi.hapusRiwayat(id)
        if (!response.isSuccessful) {
            throw ServerException(ServerResponse.pesanError(response))
        }
    }
}
