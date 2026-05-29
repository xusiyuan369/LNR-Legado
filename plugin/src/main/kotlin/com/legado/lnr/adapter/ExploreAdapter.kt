package com.legado.lnr.adapter

import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.ErrorHandler
import com.legado.lnr.utils.Logger
import com.legado.lnr.utils.RuleExecutor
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

                val url = buildExploreUrl(exploreUrl, page)
                Logger.d("探索页 URL: $url")

                val html = RuleExecutor.fetchUrl(url, source.headerMap)
                if (html.isBlank()) {
                    Logger.w("探索页内容为空: $url")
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

        private fun buildExploreUrl(template: String, page: Int): String {
            var url = template
            url = url.replace("{{page}}", page.toString())
            url = url.replace("{{page-1}}", (page - 1).toString())

            // 处理 JS 动态 URL
            if (url.startsWith("js:") || url.startsWith("@js:")) {
                val js = url.removePrefix("js:").removePrefix("@js:")
                url = RuleExecutor.executeJS(js, null) ?: ""
            }

            // 处理相对 URL
            if (url.startsWith("//")) {
                url = "https:$url"
            } else if (url.startsWith("/")) {
                val baseUrl = source.bookSourceUrl
                url = "${baseUrl.substringBefore("/", 8)}${baseUrl.substringAfter("://").substringBefore("/")}$url"
            }

            return url
        }

        private suspend fun parseExploreBooks(html: String, source: LegadoBookSource): List<BookInformation> {
            val rule = source.ruleExplore
            if (rule.bookList.isBlank()) {
                Logger.w("探索页规则为空")
                return emptyList()
            }

            return ErrorHandler.safeExecute(emptyList()) { errorMessage ->
                Logger.e("解析书籍列表失败: $errorMessage")
            } {
                val bookList = RuleExecutor.executeRule(html, rule.bookList)
                if (bookList is List<*>) {
                    bookList.mapNotNull { item ->
                        parseBookItem(item, rule, source)
                    }
                } else {
                    emptyList()
                }
            }
        }

        private fun parseBookItem(
            item: Any?,
            rule: com.legado.lnr.model.RuleExplore,
            source: LegadoBookSource
        ): BookInformation? {
            if (item == null) return null

            return ErrorHandler.safeExecute(null) { errorMessage ->
                Logger.e("解析单本书籍失败: $errorMessage")
            } {
                val name = RuleExecutor.getStringFromElement(item, rule.name)
                val author = RuleExecutor.getStringFromElement(item, rule.author)
                val coverUrl = RuleExecutor.getStringFromElement(item, rule.coverUrl)
                val intro = RuleExecutor.getStringFromElement(item, rule.intro)
                val kind = RuleExecutor.getStringFromElement(item, rule.kind)
                val lastChapter = RuleExecutor.getStringFromElement(item, rule.lastChapter)
                val bookUrl = RuleExecutor.getStringFromElement(item, rule.bookUrl)

                if (name.isBlank() && bookUrl.isBlank()) return@safeExecute null

                BookInformation(
                    id = bookUrl.ifBlank { name.hashCode().toString() },
                    title = name,
                    author = author,
                    coverUrl = coverUrl,
                    description = intro,
                    wordCount = "",
                    lastUpdated = System.currentTimeMillis()
                )
            }
        }
    }
}
