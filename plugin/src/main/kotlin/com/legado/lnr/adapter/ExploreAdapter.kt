package com.legado.lnr.adapter

import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.ErrorHandler
import com.legado.lnr.utils.Logger
import com.legado.lnr.utils.RuleExecutor
import com.legado.lnr.utils.UrlBuilder
import com.legado.lnr.utils.UrlRequest
import io.nightfish.lightnovelreader.api.book.BookInformation
import io.nightfish.lightnovelreader.api.web.explore.ExploreExpandedPageDataSource
import io.nightfish.lightnovelreader.api.web.explore.ExploreTapPageDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * 探索页适配器 - 动态加载 ruleExplore
 */
object ExploreAdapter {

    /**
     * 创建 TapPage 数据源
     */
    fun createTapPageDataSources(
        source: LegadoBookSource,
        scope: CoroutineScope
    ): Map<String, ExploreTapPageDataSource> {
        val result = mutableMapOf<String, ExploreTapPageDataSource>()

        source.exploreUrlList.forEachIndexed { index, (name, url) ->
            val pageId = "explore_$index"
            result[pageId] = LegadoExploreTapPageDataSource(source, name, url, scope)
        }

        return result
    }

    /**
     * 创建 ExpandedPage 数据源
     */
    fun createExpandedPageDataSources(
        source: LegadoBookSource,
        scope: CoroutineScope
    ): Map<String, ExploreExpandedPageDataSource> {
        // 暂时返回空，可后续扩展
        return emptyMap()
    }

    /**
     * 探索页 TapPage 数据源实现
     */
    private class LegadoExploreTapPageDataSource(
        private val source: LegadoBookSource,
        private val tabName: String,
        private val exploreUrl: String,
        private val scope: CoroutineScope
    ) : ExploreTapPageDataSource {

        override val id: String = "legado_explore_${source.bookSourceUrl}_$tabName"

        override val name: String = tabName

        override fun getBooks(page: Int): Flow<BookInformation> = flow {
            try {
                Logger.d("开始加载探索页: $tabName, 页码: $page")

                val request = buildExploreRequest(exploreUrl, page, source.headerMap)
                Logger.d("探索页 URL: ${request.url}, method: ${request.method}")

                val html = RuleExecutor.fetchUrl(request)
                if (html.isBlank()) {
                    Logger.w("探索页内容为空: ${request.url}")
                    return@flow
                }

                val books = parseExploreBooks(html, source)
                Logger.d("探索页解析完成: ${books.size} 本书籍")

                books.forEach { book ->
                    emit(book)
                }
            } catch (e: Exception) {
                val errorMessage = ErrorHandler.handleError(e)
                Logger.e("解析探索页失败: $errorMessage", e)
            }
        }

        /**
         * 构建探索页请求，支持分页变量和 POST
         */
        private fun buildExploreRequest(
            template: String,
            page: Int,
            defaultHeaders: Map<String, String>
        ): UrlRequest {
            var urlTemplate = template
            // 处理 JS 动态 URL
            if (urlTemplate.startsWith("js:") || urlTemplate.startsWith("@js:")) {
                val js = urlTemplate.removePrefix("js:").removePrefix("@js:")
                val jsResult = RuleExecutor.executeJS(js, null)
                if (!jsResult.isNullOrBlank()) {
                    urlTemplate = jsResult
                }
            }

            val variables = mapOf(
                "page" to page.toString(),
                "page-1" to (page - 1).toString()
            )
            return UrlBuilder.parse(urlTemplate, variables, defaultHeaders)
        }

        private suspend fun parseExploreBooks(html: String, source: LegadoBookSource): List<BookInformation> {
            val rule = source.ruleExplore
            if (rule.bookList.isBlank()) {
                // 探索页规则为空时回退到搜索规则
                val searchRule = source.ruleSearch
                if (searchRule.bookList.isBlank()) {
                    Logger.w("探索页规则和搜索规则均为空")
                    return emptyList()
                }
                return parseExploreBooksWithRule(html, source, searchRule.bookList) { item ->
                    val name = RuleExecutor.getStringFromElement(item, searchRule.name)
                    val author = RuleExecutor.getStringFromElement(item, searchRule.author)
                    val coverUrl = RuleExecutor.getStringFromElement(item, searchRule.coverUrl)
                    val intro = RuleExecutor.getStringFromElement(item, searchRule.intro)
                    val bookUrl = RuleExecutor.getStringFromElement(item, searchRule.bookUrl)
                    buildBookInformation(name, author, coverUrl, intro, bookUrl, source)
                }
            }

            return parseExploreBooksWithRule(html, source, rule.bookList) { item ->
                val name = RuleExecutor.getStringFromElement(item, rule.name)
                val author = RuleExecutor.getStringFromElement(item, rule.author)
                val coverUrl = RuleExecutor.getStringFromElement(item, rule.coverUrl)
                val intro = RuleExecutor.getStringFromElement(item, rule.intro)
                val bookUrl = RuleExecutor.getStringFromElement(item, rule.bookUrl)
                buildBookInformation(name, author, coverUrl, intro, bookUrl, source)
            }
        }

        private suspend fun parseExploreBooksWithRule(
            html: String,
            source: LegadoBookSource,
            bookListRule: String,
            parser: suspend (Any) -> BookInformation?
        ): List<BookInformation> {
            return ErrorHandler.safeExecute(emptyList()) { errorMessage ->
                Logger.e("解析书籍列表失败: $errorMessage")
            } {
                val bookList = RuleExecutor.getElements(html, bookListRule)
                if (bookList.isEmpty()) return@safeExecute emptyList()
                bookList.mapNotNull { parser(it) }
            }
        }

        private fun buildBookInformation(
            name: String,
            author: String,
            coverUrl: String,
            intro: String,
            bookUrl: String,
            source: LegadoBookSource
        ): BookInformation? {
            if (name.isBlank() && bookUrl.isBlank()) return null

            val resolvedBookUrl = if (bookUrl.isNotBlank()) {
                resolveUrl(source.bookSourceUrl, bookUrl)
            } else ""

            return BookInformation(
                id = resolvedBookUrl.ifBlank { name.hashCode().toString() },
                title = name,
                author = author,
                coverUrl = resolveUrl(source.bookSourceUrl, coverUrl),
                description = intro,
                wordCount = "",
                lastUpdated = System.currentTimeMillis()
            )
        }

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
}
