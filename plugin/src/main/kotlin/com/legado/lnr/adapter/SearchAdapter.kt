package com.legado.lnr.adapter

import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.ErrorHandler
import com.legado.lnr.utils.Logger
import com.legado.lnr.utils.RuleExecutor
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

            val searchUrl = buildSearchUrl(source.searchUrl, keyword)
            if (searchUrl.isBlank()) {
                Logger.w("搜索 URL 为空")
                return@flow
            }

            Logger.d("搜索 URL: $searchUrl")

            val html = RuleExecutor.fetchUrl(searchUrl, source.headerMap)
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

    private fun buildSearchUrl(template: String, keyword: String): String {
        var url = template
        url = url.replace("{{key}}", java.net.URLEncoder.encode(keyword, "UTF-8"))
        url = url.replace("{{searchKey}}", java.net.URLEncoder.encode(keyword, "UTF-8"))
        url = url.replace("{{page}}", "1")

        // 处理 JS 动态 URL
        if (url.startsWith("js:") || url.startsWith("@js:")) {
            val js = url.removePrefix("js:").removePrefix("@js:")
            url = RuleExecutor.executeJS(js, keyword) ?: ""
        }

        return url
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
            val bookList = RuleExecutor.executeRule(html, rule.bookList)
            if (bookList is List<*>) {
                bookList.mapNotNull { item ->
                    parseSearchItem(item, rule, source)
                }
            } else {
                emptyList()
            }
        }
    }

    private fun parseSearchItem(
        item: Any?,
        rule: com.legado.lnr.model.RuleSearch,
        source: LegadoBookSource
    ): SearchResult? {
        if (item == null) return null

        return ErrorHandler.safeExecute(null) { errorMessage ->
            Logger.e("解析单个搜索结果失败: $errorMessage")
        } {
            val name = RuleExecutor.getStringFromElement(item, rule.name)
            val author = RuleExecutor.getStringFromElement(item, rule.author)
            val coverUrl = RuleExecutor.getStringFromElement(item, rule.coverUrl)
            val intro = RuleExecutor.getStringFromElement(item, rule.intro)
            val kind = RuleExecutor.getStringFromElement(item, rule.kind)
            val lastChapter = RuleExecutor.getStringFromElement(item, rule.lastChapter)
            val bookUrl = RuleExecutor.getStringFromElement(item, rule.bookUrl)

            if (name.isBlank() && bookUrl.isBlank()) return@safeExecute null

            SearchResult(
                id = bookUrl.ifBlank { name.hashCode().toString() },
                title = name,
                author = author,
                coverUrl = coverUrl,
                description = intro,
                wordCount = "",
                sourceId = source.bookSourceUrl,
                sourceName = source.bookSourceName
            )
        }
    }
}
