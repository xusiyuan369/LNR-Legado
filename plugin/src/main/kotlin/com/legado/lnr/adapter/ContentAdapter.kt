package com.legado.lnr.adapter

import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.ErrorHandler
import com.legado.lnr.utils.Logger
import com.legado.lnr.utils.RuleExecutor
import io.nightfish.lightnovelreader.api.book.ChapterContent

/**
 * 正文适配器
 */
object ContentAdapter {

    /**
     * 正文分页最大拉取次数，防止死循环
     */
    private const val MAX_NEXT_PAGE = 20

    /**
     * 获取章节正文
     */
    suspend fun getChapterContent(
        source: LegadoBookSource,
        chapterUrl: String,
        bookUrl: String
    ): ChapterContent {
        Logger.d("获取章节正文: $chapterUrl, 书源: ${source.bookSourceName}")

        return ErrorHandler.safeExecuteAsync(ChapterContent.empty()) { errorMessage ->
            Logger.e("获取正文失败: $errorMessage")
        } {
            val html = RuleExecutor.fetchUrl(chapterUrl, source.headerMap)
            if (html.isBlank()) {
                Logger.w("章节内容为空: $chapterUrl")
                return@safeExecuteAsync ChapterContent.empty()
            }

            parseContent(html, source, chapterUrl)
        }
    }

    private suspend fun parseContent(
        html: String,
        source: LegadoBookSource,
        chapterUrl: String
    ): ChapterContent {
        val rule = source.ruleContent

        return ErrorHandler.safeExecute(ChapterContent.empty()) { errorMessage ->
            Logger.e("解析正文失败: $errorMessage")
        } {
            // 获取标题
            val title = if (rule.title.isNotBlank()) {
                Logger.d("解析标题: ${rule.title}")
                RuleExecutor.getString(html, rule.title)
            } else {
                ""
            }

            // 获取正文内容
            Logger.d("解析正文: ${rule.content}")
            var content = RuleExecutor.getString(html, rule.content)

            if (content.isBlank()) {
                Logger.w("正文内容为空")
                return@safeExecute ChapterContent.empty()
            }

            // 处理替换规则
            if (rule.replaceRegex.isNotBlank()) {
                Logger.d("应用替换规则: ${rule.replaceRegex}")
                content = applyReplaceRules(content, rule.replaceRegex)
            }

            // 处理正文分页（nextContentUrl）
            if (rule.nextContentUrl.isNotBlank()) {
                content = fetchNextPages(content, html, source, chapterUrl)
            }

            // 清理 HTML 标签（保留段落结构）
            content = cleanHtmlContent(content)

            Logger.d("正文解析完成: ${content.length} 字符")

            ChapterContent(
                id = chapterUrl,
                title = title,
                content = content
            )
        }
    }

    /**
     * 拉取正文分页，拼接所有页内容
     */
    private suspend fun fetchNextPages(
        initialContent: String,
        initialHtml: String,
        source: LegadoBookSource,
        chapterUrl: String
    ): String {
        val rule = source.ruleContent
        val allContent = StringBuilder(initialContent)
        var currentHtml = initialHtml
        val visitedUrls = mutableSetOf(chapterUrl)

        var pageCount = 0
        while (pageCount < MAX_NEXT_PAGE) {
            val nextUrl = RuleExecutor.getString(currentHtml, rule.nextContentUrl)
            if (nextUrl.isBlank()) break

            val resolvedNextUrl = resolveUrl(source.bookSourceUrl, nextUrl)
            if (visitedUrls.contains(resolvedNextUrl)) {
                Logger.w("检测到分页 URL 循环，停止: $resolvedNextUrl")
                break
            }
            visitedUrls.add(resolvedNextUrl)

            Logger.d("拉取正文分页: $resolvedNextUrl")
            val nextHtml = RuleExecutor.fetchUrl(resolvedNextUrl, source.headerMap)
            if (nextHtml.isBlank()) break

            val nextContent = RuleExecutor.getString(nextHtml, rule.content)
            if (nextContent.isBlank()) break

            allContent.append(nextContent)
            currentHtml = nextHtml
            pageCount++
        }

        if (pageCount > 0) {
            Logger.d("正文分页拉取完成: 共 $pageCount 页")
        }

        return allContent.toString()
    }

    private fun applyReplaceRules(content: String, replaceRegex: String): String {
        var result = content

        return ErrorHandler.safeExecute(result) { errorMessage ->
            Logger.e("应用替换规则失败: $errorMessage")
        } {
            // 解析替换规则，格式：regex##replacement 或 regex##replacement##replacement
            val rules = replaceRegex.split("\n")
            for (rule in rules) {
                if (rule.isBlank()) continue

                val parts = rule.split("##")
                if (parts.size >= 2) {
                    val regex = parts[0]
                    val replacement = parts[1]
                    try {
                        result = result.replace(Regex(regex), replacement)
                    } catch (e: Exception) {
                        Logger.e("替换规则执行失败: $regex -> $replacement", e)
                    }
                }
            }

            result
        }
    }

    /**
     * 清理 HTML 内容，保留段落结构和图片
     */
    private fun cleanHtmlContent(content: String): String {
        var result = content

        return ErrorHandler.safeExecute(result) { errorMessage ->
            Logger.e("清理 HTML 内容失败: $errorMessage")
        } {
            // 将块级元素转换为换行
            result = result.replace(Regex("(?i)<br\\s*/?>"), "\n")
            result = result.replace(Regex("(?i)</p>"), "\n")
            result = result.replace(Regex("(?i)</div>"), "\n")
            result = result.replace(Regex("(?i)</h[1-6]>"), "\n")
            result = result.replace(Regex("(?i)<p[^>]*>"), "")
            result = result.replace(Regex("(?i)<div[^>]*>"), "")

            // 保留图片标签：先用占位符替换，最后还原
            val images = Regex("(?i)<img[^>]*>").findAll(result).map { it.value }.toList()
            result = result.replace(Regex("(?i)<img[^>]*>"), "\u0000IMG\u0000")

            // 移除其他 HTML 标签
            result = result.replace(Regex("<[^>]+>"), "")

            // 还原图片
            var imgIndex = 0
            while (result.contains("\u0000IMG\u0000") && imgIndex < images.size) {
                result = result.replaceFirst("\u0000IMG\u0000", images[imgIndex])
                imgIndex++
            }
            result = result.replace("\u0000IMG\u0000", "")

            // 解码 HTML 实体
            result = result.replace("&nbsp;", " ")
            result = result.replace("&lt;", "<")
            result = result.replace("&gt;", ">")
            result = result.replace("&amp;", "&")
            result = result.replace("&quot;", "\"")
            result = result.replace("&#39;", "'")
            result = result.replace("&ldquo;", "\u201C")
            result = result.replace("&rdquo;", "\u201D")
            result = result.replace("&hellip;", "\u2026")
            result = result.replace("&mdash;", "\u2014")

            // 清理多余空白
            result = result.replace(Regex("[ \\t]+"), " ")
            result = result.replace(Regex(" *\n *"), "\n")
            result = result.replace(Regex("\n{3,}"), "\n\n")
            result = result.trim()

            result
        }
    }

    /**
     * 解析相对 URL 为绝对 URL
     */
    private fun resolveUrl(baseUrl: String, url: String): String {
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
