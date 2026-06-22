package com.legado.lnr.adapter

import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.ErrorHandler
import com.legado.lnr.utils.Logger
import com.legado.lnr.utils.RuleExecutor
import io.nightfish.lightnovelreader.api.book.BookVolumes
import io.nightfish.lightnovelreader.api.book.Chapter

/**
 * 目录适配器
 */
object TocAdapter {

    /**
     * 获取书籍目录
     */
    suspend fun getBookVolumes(source: LegadoBookSource, bookUrl: String): BookVolumes {
        Logger.d("获取书籍目录: $bookUrl, 书源: ${source.bookSourceName}")

        return ErrorHandler.safeExecuteAsync(BookVolumes.empty(bookUrl)) { errorMessage ->
            Logger.e("获取目录失败: $errorMessage")
        } {
            // 获取目录页 URL
            val tocUrl = getTocUrl(source, bookUrl)
            Logger.d("目录页 URL: $tocUrl")

            val html = RuleExecutor.fetchUrl(tocUrl, source.headerMap)
            if (html.isBlank()) {
                Logger.w("目录页为空: $tocUrl")
                return@safeExecuteAsync BookVolumes.empty(bookUrl)
            }

            parseToc(html, source, bookUrl)
        }
    }

    private suspend fun getTocUrl(source: LegadoBookSource, bookUrl: String): String {
        val rule = source.ruleBookInfo

        // 先获取书籍信息页
        val html = RuleExecutor.fetchUrl(bookUrl, source.headerMap)

        // 尝试从书籍信息页获取目录 URL
        if (rule.tocUrl.isNotBlank()) {
            Logger.d("尝试从书籍信息页获取目录 URL: ${rule.tocUrl}")
            val tocUrl = RuleExecutor.getString(html, rule.tocUrl)
            if (tocUrl.isNotBlank()) {
                Logger.d("获取到目录 URL: $tocUrl")
                return resolveUrl(source.bookSourceUrl, tocUrl)
            }
        }

        // 默认使用书籍 URL 作为目录 URL
        Logger.d("使用书籍 URL 作为目录 URL")
        return bookUrl
    }

    private suspend fun parseToc(
        html: String,
        source: LegadoBookSource,
        bookUrl: String
    ): BookVolumes {
        val rule = source.ruleToc

        // init 规则：通常是 JS 预处理，不返回 HTML
        // 只在 init 是 JS 规则时执行，不替换 html
        if (rule.init.isNotBlank()) {
            Logger.d("执行目录初始化规则: ${rule.init}")
            RuleExecutor.executeRule(html, rule.init)
        }

        return ErrorHandler.safeExecute(BookVolumes.empty(bookUrl)) { errorMessage ->
            Logger.e("解析目录失败: $errorMessage")
        } {
            val chapterList = RuleExecutor.getElements(html, rule.list)
            if (chapterList.isEmpty()) {
                Logger.w("目录列表解析结果为空")
                return@safeExecute BookVolumes.empty(bookUrl)
            }

            val chapters = chapterList.mapNotNull { item ->
                parseChapterItem(item, rule, source)
            }

            Logger.d("目录解析完成: ${chapters.size} 个章节")

            BookVolumes(
                bookId = bookUrl,
                chapters = chapters
            )
        }
    }

    private suspend fun parseChapterItem(
        item: Any,
        rule: com.legado.lnr.model.RuleToc,
        source: LegadoBookSource
    ): Chapter? {
        return ErrorHandler.safeExecute(null) { errorMessage ->
            Logger.e("解析单个章节失败: $errorMessage")
        } {
            val name = RuleExecutor.getStringFromElement(item, rule.name)
            // 用 rule.content 取章节 URL，回退到 href
            val urlRule = if (rule.content.isNotBlank()) rule.content else "@href"
            val url = RuleExecutor.getStringFromElement(item, urlRule)

            if (name.isBlank() || url.isBlank()) return@safeExecute null

            val fullUrl = resolveUrl(source.bookSourceUrl, url)

            Chapter(
                id = fullUrl,
                title = name,
                volumeId = ""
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
            // 回退到简单拼接
            "${baseUrl.trimEnd('/')}/${url.trimStart('/')}"
        }
    }
}
