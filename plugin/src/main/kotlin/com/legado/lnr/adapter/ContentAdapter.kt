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

            // 清理 HTML 标签
            content = cleanHtmlContent(content)

            Logger.d("正文解析完成: ${content.length} 字符")

            ChapterContent(
                id = chapterUrl,
                title = title,
                content = content
            )
        }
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

    private fun cleanHtmlContent(content: String): String {
        var result = content

        return ErrorHandler.safeExecute(result) { errorMessage ->
            Logger.e("清理 HTML 内容失败: $errorMessage")
        } {
            // 移除 HTML 标签
            result = result.replace(Regex("<br[^>]*>"), "\n")
            result = result.replace(Regex("<p[^>]*>"), "\n")
            result = result.replace(Regex("</p>"), "")
            result = result.replace(Regex("<[^>]+>"), "")

            // 解码 HTML 实体
            result = result.replace("&nbsp;", " ")
            result = result.replace("&lt;", "<")
            result = result.replace("&gt;", ">")
            result = result.replace("&amp;", "&")
            result = result.replace("&quot;", "\"")
            result = result.replace("&#39;", "'")

            // 清理多余空白
            result = result.replace(Regex("\n{3,}"), "\n\n")
            result = result.trim()

            result
        }
    }
}
