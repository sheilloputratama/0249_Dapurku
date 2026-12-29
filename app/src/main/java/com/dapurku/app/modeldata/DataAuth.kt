package com.dapurku.app.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// Amplop respons backend (SRS D.2): success, message, data, errors, meta.
@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val errors: Map<String, String>? = null,
    val meta: MetaPagination? = null
)

@Serializable
data class MetaPagination(
    val page: Int,
    val limit: Int,
    val total: Int
)

@Serializable
data class UserData(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    @SerialName("atribut_tambahan")
    val atributTambahan: JsonObject? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerialName("confirm_password")
    val confirmPassword: String? = null
)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token")
    val refreshToken: String
)

@Serializable
data class LogoutRequest(
    @SerialName("refresh_token")
    val refreshToken: String? = null
)

// expires_in null karena Access Token berlaku unlimited (keputusan ISS-06 di SRS).
@Serializable
data class LoginData(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("refresh_token")
    val refreshToken: String,
    @SerialName("token_type")
    val tokenType: String,
    @SerialName("expires_in")
    val expiresIn: Int? = null,
    val user: UserData
)

@Serializable
data class RefreshData(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("token_type")
    val tokenType: String,
    @SerialName("expires_in")
    val expiresIn: Int? = null,
    val user: UserData? = null
)
