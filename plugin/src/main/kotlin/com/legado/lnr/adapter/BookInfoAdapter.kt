package com.legado.lnr.adapter

import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.ErrorHandler
import com.legado.lnr.utils.Logger
import com.legado.lnr.utils.RuleExecutor
import io.nightfish.lightnovelreader.api.book.BookInformation

/**
 * 书籍信息适配器
 */
object BookInfoAdapter {

    /**
     * 获取书籍信息
     */
    suspend fun getBookInformation(source: LegadoBookSource, bookUrl: String): BookInformation {
        Logger.d("获取书籍信息: $bookUrl, 书源: ${source.bookSourceName}")

        return ErrorHandler.safeExecuteAsync(BookInformation.empty()) { errorMessage ->
            Logger.e("获取书籍信息失败: $errorMessage")
        } {
            val html = RuleExecutor.fetchUrl(bookUrl, source.headerMap)
            if (html.isBlank()) {
                Logger.w("书籍信息页为空: $bookUrl")
                return@safeExecuteAsync BookInformation.empty()
            }

            parseBookInfo(html, source, bookUrl)
        }
    }

    private suspend fun parseBookInfo(
        html: String,
        source: LegadoBookSource,
        bookUrl: String
    ): BookInformation {
        val rule = source.ruleBookInfo

        // init 规则：通常是 JS 预处理，用于设置变量等，不返回 HTML
        // 只执行不替换 html
        if (rule.init.isNotBlank()) {
            Logger.d("执行初始化规则: ${rule.init}")
            RuleExecutor.executeRule(html, rule.init)
        }

        return ErrorHandler.safeExecute(BookInformation.empty()) { errorMessage ->
            Logger.e("解析书籍信息失败: $errorMessage")
        } {
            val name = RuleExecutor.getString(html, rule.name)
            val author = RuleExecutor.getString(html, rule.author)
            val coverUrl = RuleExecutor.getString(html, rule.coverUrl)
            val intro = RuleExecutor.getString(html, rule.intro)
            val kind = RuleExecutor.getString(html, rule.kind)
            val lastChapter = RuleExecutor.getString(html, rule.lastChapter)
            val updateTime = RuleExecutor.getString(html, rule.updateTime)
            val wordCount = RuleExecutor.getString(html, rule.wordCount)

            Logger.d("书籍信息解析完成: $name, $author")

            BookInformation(
                id = bookUrl,
                title = name,
                author = author,
                coverUrl = resolveUrl(source.bookSourceUrl, coverUrl),
                description = intro,
                wordCount = wordCount,
                lastUpdated = parseUpdateTime(updateTime)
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

    private fun parseUpdateTime(timeStr: String): Long {
        if (timeStr.isBlank()) return System.currentTimeMillis()

        return ErrorHandler.safeExecute(System.currentTimeMillis()) { errorMessage ->
            Logger.e("解析时间失败: $errorMessage")
        } {
            // 尝试解析各种时间格式
            val formats = listOf(
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy-MM-dd",
                "yyyy/MM/dd HH:mm:ss",
                "yyyy/MM/dd"
            )

            for (format in formats) {
                try {
                    val sdf = java.text.SimpleDateFormat(format, java.util.Locale.CHINA)
                    val date = sdf.parse(timeStr)
                    if (date != null) return@safeExecute date.time
                } catch (e: Exception) {
                    // 继续尝试下一个格式
                }
            }

            // 尝试解析相对时间
            when {
                timeStr.contains("分钟前") -> {
                    val minutes = timeStr.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0
                    System.currentTimeMillis() - minutes * 60 * 1000
                }
                timeStr.contains("小时前") -> {
                    val hours = timeStr.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0
                    System.currentTimeMillis() - hours * 60 * 60 * 1000
                }
                timeStr.contains("天前") -> {
                    val days = timeStr.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0
                    System.currentTimeMillis() - days * 24 * 60 * 60 * 1000
                }
                timeStr.contains("刚刚") || timeStr.contains("刚才") -> System.currentTimeMillis()
                else -> System.currentTimeMillis()
            }
        }
    }
}
