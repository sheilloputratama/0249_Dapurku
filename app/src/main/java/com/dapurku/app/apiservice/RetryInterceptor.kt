package com.dapurku.app.apiservice

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

// Retry otomatis maksimal dua kali untuk kegagalan sementara pada
// permintaan GET (IOException atau respons 5xx), sesuai SRS 4.4.
// Permintaan tulis (POST/PUT/PATCH/DELETE) tidak diulang agar tidak
// menimbulkan data ganda.
class RetryInterceptor(private val maksRetry: Int = 2) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.method != "GET") return chain.proceed(request)

        var percobaan = 0
        while (true) {
            try {
                val response = chain.proceed(request)
                if (response.code in 500..599 && percobaan < maksRetry) {
                    response.close()
                    percobaan++
                    continue
                }
                return response
            } catch (e: IOException) {
                if (percobaan >= maksRetry) throw e
                percobaan++
            }
        }
    }
}
