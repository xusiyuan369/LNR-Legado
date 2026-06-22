package com.legado.lnr.adapter

import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.ErrorHandler
import com.legado.lnr.utils.Logger
import com.legado.lnr.utils.RuleExecutor
import com.legado.lnr.utils.UrlBuilder
import com.legado.lnr.utils.UrlRequest
import io.nightfish.lightnovelreader.api.web.search.SearchResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * 搜索适配器
 */
object SearchAdapter {

    /**
     * 执行搜索
     */
    fun search(source: LegadoBookSource, keyword: String): Flow<SearchResult> = flow {
        try {
            Logger.d("开始搜索: $keyword, 书源: ${source.bookSourceName}")

            if (source.searchUrl.isBlank()) {
                Logger.w("搜索 URL 为空")
                return@flow
            }

            val request = buildSearchRequest(source.searchUrl, keyword, source.headerMap)
            Logger.d("搜索 URL: ${request.url}, method: ${request.method}")

            val html = RuleExecutor.fetchUrl(request)
            if (html.isBlank()) {
                Logger.w("搜索结果为空")
                return@flow
            }

            val books = parseSearchResults(html, source)
            Logger.d("搜索完成: ${books.size} 个结果")

            books.forEach { book ->
                emit(book)
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.handleError(e)
            Logger.e("搜索失败: $errorMessage", e)
        }
    }

    /**
     * 构建搜索请求，支持 POST/headers/编码选项
     */
    private fun buildSearchRequest(
        template: String,
        keyword: String,
        defaultHeaders: Map<String, String>
    ): UrlRequest {
        // 处理 JS 动态 URL
        var urlTemplate = template
        if (urlTemplate.startsWith("js:") || urlTemplate.startsWith("@js:")) {
            val js = urlTemplate.removePrefix("js:").removePrefix("@js:")
            val jsResult = RuleExecutor.executeJS(js, keyword)
            if (!jsResult.isNullOrBlank()) {
                urlTemplate = jsResult
            }
        }

        val variables = mapOf(
            "key" to keyword,
            "searchKey" to keyword,
            "page" to "1"
        )
        return UrlBuilder.parse(urlTemplate, variables, defaultHeaders)
    }

    private suspend fun parseSearchResults(html: String, source: LegadoBookSource): List<SearchResult> {
        val rule = source.ruleSearch
        if (rule.bookList.isBlank()) {
            Logger.w("搜索规则为空")
            return emptyList()
        }

        return ErrorHandler.safeExecute(emptyList()) { errorMessage ->
            Logger.e("解析搜索结果失败: $errorMessage")
        } {
            val bookList = RuleExecutor.getElements(html, rule.bookList)
            if (bookList.isEmpty()) return@safeExecute emptyList()

            val results = mutableListOf<SearchResult>()
            for (item in bookList) {
                parseSearchItem(item, rule, source)?.let { results.add(it) }
            }
            results
        }
    }

    private suspend fun parseSearchItem(
        item: Any,
        rule: com.legado.lnr.model.RuleSearch,
        source: LegadoBookSource
    ): SearchResult? {
        return ErrorHandler.safeExecute(null) { errorMessage ->
            Logger.e("解析单个搜索结果失败: $errorMessage")
        } {
            val name = RuleExecutor.getStringFromElement(item, rule.name)
            val author = RuleExecutor.getStringFromElement(item, rule.author)
            val coverUrl = RuleExecutor.getStringFromElement(item, rule.coverUrl)
            val intro = RuleExecutor.getStringFromElement(item, rule.intro)
            val bookUrl = RuleExecutor.getStringFromElement(item, rule.bookUrl)

            if (name.isBlank() && bookUrl.isBlank()) return@safeExecute null

            val resolvedBookUrl = if (bookUrl.isNotBlank()) {
                resolveUrl(source.bookSourceUrl, bookUrl)
            } else ""

            SearchResult(
                id = resolvedBookUrl.ifBlank { name.hashCode().toString() },
                title = name,
                author = author,
                coverUrl = resolveUrl(source.bookSourceUrl, coverUrl),
                description = intro,
                wordCount = "",
                sourceId = source.bookSourceUrl,
                sourceName = source.bookSourceName
            )
        }
    }

    /**
     * 解析相对 URL 为绝对 URL
     */
    private fun resolveUrl(baseUrl: String, url: String): String {
        if (url.isBlank()) return ""
        if (url.startsWith("http")) return url
        if (url.startsWith("//")) return "https:$url"
        return try {
            val base = java.net.URL(baseUrl)
            java.net.URL(base, url).toString()
        } catch (e: Exception) {
            "${baseUrl.trimEnd('/')}/${url.trimStart('/')}"
        }
    }
}
