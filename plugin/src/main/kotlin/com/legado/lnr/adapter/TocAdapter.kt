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
                return if (tocUrl.startsWith("http")) tocUrl else {
                    "${source.bookSourceUrl}${if (tocUrl.startsWith("/")) "" else "/"}$tocUrl"
                }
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

        // 执行初始化规则
        val initHtml = if (rule.init.isNotBlank()) {
            Logger.d("执行目录初始化规则: ${rule.init}")
            RuleExecutor.executeRule(html, rule.init)?.toString() ?: html
        } else {
            html
        }

        return ErrorHandler.safeExecute(BookVolumes.empty(bookUrl)) { errorMessage ->
            Logger.e("解析目录失败: $errorMessage")
        } {
            val chapterList = RuleExecutor.executeRule(initHtml, rule.list)
            if (chapterList !is List<*>) {
                Logger.w("目录列表解析结果不是数组")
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

    private fun parseChapterItem(
        item: Any?,
        rule: com.legado.lnr.model.RuleToc,
        source: LegadoBookSource
    ): Chapter? {
        if (item == null) return null

        return ErrorHandler.safeExecute(null) { errorMessage ->
            Logger.e("解析单个章节失败: $errorMessage")
        } {
            val name = RuleExecutor.getStringFromElement(item, rule.name)
            val url = RuleExecutor.getStringFromElement(item, "href")

            if (name.isBlank() || url.isBlank()) return@safeExecute null

            val fullUrl = if (url.startsWith("http")) url else {
                "${source.bookSourceUrl}${if (url.startsWith("/")) "" else "/"}$url"
            }

            Chapter(
                id = fullUrl,
                title = name,
                volumeId = ""
            )
        }
    }
}
