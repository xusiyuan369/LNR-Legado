package com.legado.lnr.utils

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.core.type.TypeReference
import io.legado.app.model.analyzeRule.AnalyzeRule
import io.legado.app.model.analyzeRule.RhinoHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.nio.charset.Charset
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * 规则执行器
 * 复用引擎层 AnalyzeRule，提供统一的规则执行入口
 */
object RuleExecutor {

    private val analyzeRule = AnalyzeRule()

    private val httpClient: OkHttpClient by lazy { createClient() }

    private fun createClient(): OkHttpClient {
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
     * 执行 JavaScript（委托给引擎层 RhinoHelper，避免 plugin 直接依赖 Rhino）
     */
    fun executeJS(js: String, content: String?): String? {
        return try {
            RhinoHelper.evalJS(js, content)
        } catch (e: Exception) {
            android.util.Log.e("RuleExecutor", "执行 JS 失败: ${e.message}", e)
            null
        }
    }

    /**
     * 执行规则，可能返回 List<Any>（元素列表）或 String（单个结果）
     */
    suspend fun executeRule(content: String, rule: String): Any? {
        if (rule.isBlank()) return content
        return try {
            analyzeRule.getElements(content, rule).ifEmpty {
                analyzeRule.getString(content, rule)
            }
        } catch (e: Exception) {
            android.util.Log.e("RuleExecutor", "执行规则失败: ${e.message}", e)
            null
        }
    }

    /**
     * 获取元素列表
     */
    suspend fun getElements(content: String, rule: String): List<Any> {
        if (rule.isBlank()) return emptyList()
        return try {
            analyzeRule.getElements(content, rule)
        } catch (e: Exception) {
            android.util.Log.e("RuleExecutor", "获取元素列表失败: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * 获取字符串结果
     */
    suspend fun getString(content: String, rule: String): String {
        if (rule.isBlank()) return ""
        return try {
            analyzeRule.getString(content, rule) ?: ""
        } catch (e: Exception) {
            android.util.Log.e("RuleExecutor", "获取字符串失败: ${e.message}", e)
            ""
        }
    }

    /**
     * 从已解析的元素获取字符串
     */
    suspend fun getStringFromElement(element: Any, rule: String): String {
        if (rule.isBlank()) return element.toString()
        return try {
            analyzeRule.getStringFromElement(element, rule) ?: ""
        } catch (e: Exception) {
            android.util.Log.e("RuleExecutor", "从元素获取字符串失败: ${e.message}", e)
            ""
        }
    }

    /**
     * 获取 URL 内容（简单 GET）
     */
    suspend fun fetchUrl(url: String, headers: Map<String, String> = emptyMap()): String {
        return fetchUrl(UrlRequest(url = url, headers = headers))
    }

    /**
     * 获取 URL 内容（支持 POST/自定义 body/headers/charset）
     */
    suspend fun fetchUrl(request: UrlRequest): String {
        return withContext(Dispatchers.IO) {
            try {
                val builder = Request.Builder().url(request.url)
                request.headers.forEach { (k, v) -> builder.addHeader(k, v) }
                if (request.method == "POST") {
                    val mediaType = (request.contentType ?: "application/x-www-form-urlencoded")
                        .toMediaType()
                    builder.post(request.body.toRequestBody(mediaType))
                } else {
                    builder.get()
                }
                httpClient.newCall(builder.build()).execute().use { response ->
                    val body = response.body ?: return@use ""
                    val bytes = body.bytes()
                    detectCharset(bytes, body.contentType()?.charset()?.name(), request.charset)
                        .let { String(bytes, it) }
                }
            } catch (e: Exception) {
                android.util.Log.e("RuleExecutor", "获取 URL 失败: ${e.message}", e)
                ""
            }
        }
    }

    /**
     * 检测字符集：优先请求参数 > Content-Type > HTML meta > UTF-8
     */
    private fun detectCharset(bytes: ByteArray, contentTypeCharset: String?, requestCharset: String): Charset {
        if (!requestCharset.isBlank()) {
            return runCatching { Charset.forName(requestCharset) }.getOrDefault(Charsets.UTF_8)
        }
        if (!contentTypeCharset.isNullOrBlank()) {
            return runCatching { Charset.forName(contentTypeCharset) }.getOrDefault(Charsets.UTF_8)
        }
        // 从 HTML meta 标签检测
        val head = String(bytes, Charsets.ISO_8859_1).take(2048)
        Regex("""charset=["']?\s*([a-zA-Z0-9_-]+)""", RegexOption.IGNORE_CASE)
            .find(head)?.let { match ->
                return runCatching { Charset.forName(match.groupValues[1]) }.getOrDefault(Charsets.UTF_8)
            }
        return Charsets.UTF_8
    }
}

/**
 * URL 请求描述
 */
data class UrlRequest(
    val url: String,
    val method: String = "GET",
    val body: String = "",
    val headers: Map<String, String> = emptyMap(),
    val charset: String = "UTF-8",
    val contentType: String? = null
)

/**
 * Legado URL 模板解析器
 * 支持格式：
 * 1. https://example.com/search?q={{key}}
 * 2. https://example.com/search,{"method":"POST","body":"keyword={{key}}","headers":{...}}
 * 3. {{key|gbk}} 编码选项
 */
object UrlBuilder {

    private val mapper = ObjectMapper()

    /**
     * 解析 URL 模板
     * @param template URL 模板
     * @param variables 变量映射，如 key=搜索词, page=页码
     * @param defaultHeaders 默认请求头（来自书源 header 字段）
     */
    fun parse(
        template: String,
        variables: Map<String, String>,
        defaultHeaders: Map<String, String> = emptyMap()
    ): UrlRequest {
        var url = template.trim()
        var method = "GET"
        var body = ""
        var charset = "UTF-8"
        var contentType: String? = null
        val headers = defaultHeaders.toMutableMap()

        // 处理 ,{json} 配置块
        val configStart = findConfigStart(url)
        if (configStart >= 0) {
            val configJson = url.substring(configStart + 1).trim()
            url = url.substring(0, configStart).trim()
            try {
                val config = mapper.readValue(configJson, object : TypeReference<Map<String, Any>>() {})
                (config["method"] as? String)?.let { method = it.uppercase() }
                (config["body"] as? String)?.let { body = it }
                (config["charset"] as? String)?.let { charset = it }
                (config["type"] as? String)?.let { contentType = it }
                (config["headers"] as? Map<*, *>)?.forEach { (k, v) ->
                    headers[k.toString()] = v.toString()
                }
            } catch (e: Exception) {
                // 忽略解析失败
            }
        }

        // 替换变量
        url = replaceVariables(url, variables, charset)
        body = replaceVariables(body, variables, charset)

        return UrlRequest(
            url = url,
            method = method,
            body = body,
            headers = headers,
            charset = charset,
            contentType = contentType
        )
    }

    /**
     * 查找 JSON 配置块的起始位置（逗号后紧跟 {）
     */
    private fun findConfigStart(url: String): Int {
        // 跳过 URL 中的查询参数，查找 ",{" 模式
        var inQuery = false
        var i = 0
        while (i < url.length - 1) {
            val c = url[i]
            when (c) {
                '?' -> inQuery = true
                ',' -> if (!inQuery && url[i + 1] == '{') return i
            }
            i++
        }
        return -1
    }

    /**
     * 替换变量 {{key}} 或 {{key|encoding}}
     */
    private fun replaceVariables(
        template: String,
        variables: Map<String, String>,
        defaultCharset: String
    ): String {
        var result = template
        variables.forEach { (key, value) ->
            val regex = Regex("""\{\{\s*$key(?:\|([a-zA-Z0-9_-]+))?\s*\}\}""")
            result = regex.replace(result) { match ->
                val encoding = match.groupValues.getOrNull(1)?.takeIf { it.isNotBlank() } ?: defaultCharset
                try {
                    URLEncoder.encode(value, encoding)
                } catch (e: Exception) {
                    URLEncoder.encode(value, "UTF-8")
                }
            }
        }
        return result
    }
}
