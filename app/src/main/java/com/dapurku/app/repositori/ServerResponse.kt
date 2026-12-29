package com.dapurku.app.repositori

import com.dapurku.app.modeldata.ApiResponse
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.Response

class ServerException(message: String) : Exception(message)

// Penanganan amplop respons backend (SRS D.2) dipakai bersama semua
// repository: sukses mengambil data, gagal melempar ServerException
// berisi pesan backend agar bisa ditampilkan apa adanya di UI.
object ServerResponse {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
    }

    fun <T> tangani(response: Response<ApiResponse<T>>): T {
        if (response.isSuccessful) {
            val body = response.body()
            return body?.data
                ?: throw ServerException(body?.message ?: "Respons server kosong")
        }
        throw ServerException(pesanError(response))
    }

    fun pesanError(response: Response<*>): String {
        val mentah = try {
            response.errorBody()?.string().orEmpty()
        } catch (e: Exception) {
            ""
        }
        return try {
            val err = json.decodeFromString<ApiResponse<JsonElement>>(mentah)
            val detail = err.errors?.values?.joinToString(", ").orEmpty()
            if (detail.isNotEmpty()) "${err.message}: $detail" else err.message
        } catch (e: Exception) {
            "Terjadi kesalahan (HTTP ${response.code()})"
        }
    }
}
