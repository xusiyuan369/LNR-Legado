package io.legado.app.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.*

/**
 * HTTP 客户端工具
 */
object HttpHelper {
    private val client: OkHttpClient by lazy {
        createClient()
    }

    private fun createClient(): OkHttpClient {
        // 信任所有证书（仅用于开发）
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })

        val sslContext = SSLContext.getInstance("SSL").apply {
            init(null, trustAllCerts, SecureRandom())
        }

        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    /**
     * GET 请求
     */
    suspend fun get(
        url: String,
        headers: Map<String, String> = emptyMap(),
        cookie: String = ""
    ): ResponseData = withContext(Dispatchers.IO) {
        val requestBuilder = Request.Builder().url(url).get()

        headers.forEach { (key, value) ->
            requestBuilder.addHeader(key, value)
        }

        if (cookie.isNotBlank()) {
            requestBuilder.addHeader("Cookie", cookie)
        }

        try {
            val response = client.newCall(requestBuilder.build()).execute()
            ResponseData(
                code = response.code,
                body = response.body?.string() ?: "",
                headers = response.headers.toMap(),
                url = response.request.url.toString()
            )
        } catch (e: IOException) {
            ResponseData(code = -1, body = "", error = e.message)
        }
    }

    /**
     * POST 请求
     */
    suspend fun post(
        url: String,
        body: String = "",
        contentType: String = "application/json",
        headers: Map<String, String> = emptyMap(),
        cookie: String = ""
    ): ResponseData = withContext(Dispatchers.IO) {
        val requestBody = body.toRequestBody(contentType.toMediaType())
        val requestBuilder = Request.Builder().url(url).post(requestBody)

        headers.forEach { (key, value) ->
            requestBuilder.addHeader(key, value)
        }

        if (cookie.isNotBlank()) {
            requestBuilder.addHeader("Cookie", cookie)
        }

        try {
            val response = client.newCall(requestBuilder.build()).execute()
            ResponseData(
                code = response.code,
                body = response.body?.string() ?: "",
                headers = response.headers.toMap(),
                url = response.request.url.toString()
            )
        } catch (e: IOException) {
            ResponseData(code = -1, body = "", error = e.message)
        }
    }

    /**
     * 响应数据
     */
    data class ResponseData(
        val code: Int,
        val body: String,
        val headers: Map<String, List<String>> = emptyMap(),
        val url: String = "",
        val error: String? = null
    ) {
        val isSuccessful: Boolean get() = code in 200..299
    }
}
