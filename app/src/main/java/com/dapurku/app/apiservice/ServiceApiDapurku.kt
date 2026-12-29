package com.dapurku.app.apiservice

import com.dapurku.app.modeldata.ApiResponse
import com.dapurku.app.modeldata.BahanDto
import com.dapurku.app.modeldata.BahanRequest
import com.dapurku.app.modeldata.CheckItemRequest
import com.dapurku.app.modeldata.DaftarDto
import com.dapurku.app.modeldata.DaftarOtomatisData
import com.dapurku.app.modeldata.DaftarOtomatisRequest
import com.dapurku.app.modeldata.DaftarRequest
import com.dapurku.app.modeldata.DashboardSummary
import com.dapurku.app.modeldata.ItemDto
import com.dapurku.app.modeldata.ItemListData
import com.dapurku.app.modeldata.ItemRequest
import com.dapurku.app.modeldata.KategoriDto
import com.dapurku.app.modeldata.KategoriRequest
import com.dapurku.app.modeldata.LoginData
import com.dapurku.app.modeldata.LoginRequest
import com.dapurku.app.modeldata.LogoutRequest
import com.dapurku.app.modeldata.RefreshData
import com.dapurku.app.modeldata.RefreshRequest
import com.dapurku.app.modeldata.RegisterRequest
import com.dapurku.app.modeldata.RiwayatDto
import com.dapurku.app.modeldata.RiwayatRequest
import com.dapurku.app.modeldata.RiwayatRingkasanDto
import com.dapurku.app.modeldata.StatusDaftarRequest
import com.dapurku.app.modeldata.StokRequest
import com.dapurku.app.modeldata.UserData
import kotlinx.serialization.json.JsonElement
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint autentikasi (SRS D.3). Token Authorization disisipkan oleh
// AuthInterceptor, bukan lewat parameter di sini. Endpoint modul lain
// (kategori, bahan, dst.) ditambahkan ke interface ini pada tahap berikutnya.
interface ServiceApiDapurku {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<ApiResponse<RefreshData>>

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest): Response<Void>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<UserData>>

    // Kategori bahan (SRS D.4)
    @GET("kategori")
    suspend fun kategori(
        @Query("q") q: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ApiResponse<List<KategoriDto>>>

    @GET("kategori/{id}")
    suspend fun kategoriDetail(@Path("id") id: Int): Response<ApiResponse<KategoriDto>>

    @POST("kategori")
    suspend fun tambahKategori(@Body request: KategoriRequest): Response<ApiResponse<KategoriDto>>

    @PUT("kategori/{id}")
    suspend fun ubahKategori(
        @Path("id") id: Int,
        @Body request: KategoriRequest
    ): Response<ApiResponse<KategoriDto>>

    @DELETE("kategori/{id}")
    suspend fun hapusKategori(@Path("id") id: Int): Response<Void>

    // Bahan dan stok (SRS D.5)
    @GET("bahan")
    suspend fun bahan(
        @Query("q") q: String? = null,
        @Query("kategori_id") kategoriId: Int? = null,
        @Query("status") status: String? = null,
        @Query("sort") sort: String? = null,
        @Query("order") order: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ApiResponse<List<BahanDto>>>

    @GET("bahan/{id}")
    suspend fun bahanDetail(@Path("id") id: Int): Response<ApiResponse<BahanDto>>

    @POST("bahan")
    suspend fun tambahBahan(@Body request: BahanRequest): Response<ApiResponse<BahanDto>>

    @PUT("bahan/{id}")
    suspend fun ubahBahan(
        @Path("id") id: Int,
        @Body request: BahanRequest
    ): Response<ApiResponse<BahanDto>>

    @PATCH("bahan/{id}/stok")
    suspend fun ubahStok(
        @Path("id") id: Int,
        @Body request: StokRequest
    ): Response<ApiResponse<BahanDto>>

    @DELETE("bahan/{id}")
    suspend fun hapusBahan(@Path("id") id: Int): Response<Void>

    // Daftar belanja (SRS D.6)
    @GET("daftar-belanja")
    suspend fun daftarBelanja(
        @Query("q") q: String? = null,
        @Query("status") status: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ApiResponse<List<DaftarDto>>>

    @GET("daftar-belanja/{id}")
    suspend fun daftarBelanjaDetail(@Path("id") id: Int): Response<ApiResponse<DaftarDto>>

    @POST("daftar-belanja")
    suspend fun tambahDaftarBelanja(@Body request: DaftarRequest): Response<ApiResponse<DaftarDto>>

    @POST("daftar-belanja/otomatis")
    suspend fun pratinjauDaftarOtomatis(
        @Body request: DaftarOtomatisRequest
    ): Response<ApiResponse<DaftarOtomatisData>>

    // Respons simpan otomatis bisa berupa daftar baru (201) atau daftar
    // pembaruan item lama (200), keduanya diuraikan RepositoryBelanja.
    @POST("daftar-belanja/otomatis")
    suspend fun simpanDaftarOtomatis(
        @Body request: DaftarOtomatisRequest
    ): Response<ApiResponse<JsonElement>>

    @PUT("daftar-belanja/{id}")
    suspend fun ubahDaftarBelanja(
        @Path("id") id: Int,
        @Body request: DaftarRequest
    ): Response<ApiResponse<DaftarDto>>

    @PATCH("daftar-belanja/{id}/status")
    suspend fun ubahStatusDaftarBelanja(
        @Path("id") id: Int,
        @Body request: StatusDaftarRequest
    ): Response<ApiResponse<DaftarDto>>

    @DELETE("daftar-belanja/{id}")
    suspend fun hapusDaftarBelanja(@Path("id") id: Int): Response<Void>

    // Item belanja (SRS D.7)
    @GET("daftar-belanja/{id}/item")
    suspend fun daftarItem(
        @Path("id") daftarId: Int,
        @Query("q") q: String? = null
    ): Response<ApiResponse<ItemListData>>

    @GET("item-belanja/{id}")
    suspend fun itemDetail(@Path("id") id: Int): Response<ApiResponse<ItemDto>>

    @POST("item-belanja")
    suspend fun tambahItem(@Body request: ItemRequest): Response<ApiResponse<ItemDto>>

    @PUT("item-belanja/{id}")
    suspend fun ubahItem(
        @Path("id") id: Int,
        @Body request: ItemRequest
    ): Response<ApiResponse<ItemDto>>

    @PATCH("item-belanja/{id}/check")
    suspend fun centangItem(
        @Path("id") id: Int,
        @Body request: CheckItemRequest,
        @Query("terapkan_stok") terapkanStok: Boolean? = null
    ): Response<ApiResponse<ItemDto>>

    @DELETE("item-belanja/{id}")
    suspend fun hapusItem(@Path("id") id: Int): Response<Void>

    // Riwayat belanja (SRS D.8)
    @GET("riwayat-belanja")
    suspend fun riwayatBelanja(
        @Query("q") q: String? = null,
        @Query("toko") toko: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("total_min") totalMin: Double? = null,
        @Query("total_max") totalMax: Double? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ApiResponse<List<RiwayatDto>>>

    @GET("riwayat-belanja/ringkasan")
    suspend fun riwayatRingkasan(): Response<ApiResponse<RiwayatRingkasanDto>>

    @GET("riwayat-belanja/{id}")
    suspend fun riwayatDetail(@Path("id") id: Int): Response<ApiResponse<RiwayatDto>>

    @POST("riwayat-belanja")
    suspend fun tambahRiwayat(@Body request: RiwayatRequest): Response<ApiResponse<RiwayatDto>>

    @PUT("riwayat-belanja/{id}")
    suspend fun ubahRiwayat(
        @Path("id") id: Int,
        @Body request: RiwayatRequest
    ): Response<ApiResponse<RiwayatDto>>

    @Multipart
    @POST("riwayat-belanja/{id}/bukti")
    suspend fun uploadBuktiRiwayat(
        @Path("id") id: Int,
        @Part bukti: MultipartBody.Part
    ): Response<ApiResponse<RiwayatDto>>

    @DELETE("riwayat-belanja/{id}")
    suspend fun hapusRiwayat(@Path("id") id: Int): Response<Void>

    // Dashboard ringkasan (SRS D.9)
    @GET("dashboard/summary")
    suspend fun dashboardSummary(): Response<ApiResponse<DashboardSummary>>

    @GET("dashboard/bahan-menipis")
    suspend fun dashboardBahanMenipis(): Response<ApiResponse<List<BahanDto>>>
}

// Versi sinkron khusus Authenticator OkHttp: on-demand refresh harus
// memblokir thread OkHttp, tidak bisa memakai fungsi suspend.
interface RefreshApiDapurku {
    @POST("auth/refresh")
    fun refreshSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshData>>
}
