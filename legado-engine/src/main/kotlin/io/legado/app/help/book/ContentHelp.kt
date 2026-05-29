package io.legado.app.help.book

import java.util.regex.Pattern

/**
 * 内容辅助工具 - 从 Legado 移植
 */
object ContentHelp {

    private val reSegmentPattern = Pattern.compile("[\\s　]+")
    private val quotePattern = Pattern.compile("[\""「『（《]([^\"」』）》]+)[\"」』）》]")

    /**
     * 段落重排算法
     */
    fun reSegment(content: String, chapterName: String): String {
        if (content.isBlank()) return content

        var result = content.trim()

        // 移除章节标题重复
        if (chapterName.isNotBlank()) {
            val titlePattern = Pattern.compile("^\\s*" + Pattern.quote(chapterName) + "\\s*$", Pattern.MULTILINE)
            result = titlePattern.matcher(result).replaceAll("")
        }

        // 处理多余空白
        result = reSegmentPattern.matcher(result).replaceAll(" ")

        // 处理段落
        val lines = result.split("\n").map { it.trim() }.filter { it.isNotBlank() }

        val sb = StringBuilder()
        var lastLine = ""

        for (line in lines) {
            if (line == lastLine) continue
            if (line.length < 3 && line.matches(Regex("^[.。…]+$"))) continue

            if (sb.isNotEmpty()) {
                sb.append("\n")
            }
            sb.append(line)
            lastLine = line
        }

        return sb.toString()
    }

    /**
     * 减少行长度
     */
    private fun reduceLength(line: String, maxLength: Int): List<String> {
        if (line.length <= maxLength) return listOf(line)

        val result = mutableListOf<String>()
        val current = StringBuilder()

        for (char in line) {
            current.append(char)
            if (current.length >= maxLength && char in "，。！？、；：,.!?;:") {
                result.add(current.toString().trim())
                current.clear()
            }
        }

        if (current.isNotEmpty()) {
            result.add(current.toString().trim())
        }

        return result
    }

    /**
     * 分割引号内容
     */
    private fun splitQuote(line: String): List<String> {
        val result = mutableListOf<String>()
        val matcher = quotePattern.matcher(line)
        var lastEnd = 0

        while (matcher.find()) {
            val before = line.substring(lastEnd, matcher.start()).trim()
            if (before.isNotBlank()) {
                result.add(before)
            }
            result.add(matcher.group())
            lastEnd = matcher.end()
        }

        val after = line.substring(lastEnd).trim()
        if (after.isNotBlank()) {
            result.add(after)
        }

        return result.ifEmpty { listOf(line) }
    }

    /**
     * 强制分割
     */
    private fun forceSplit(line: String, maxLength: Int): List<String> {
        val result = mutableListOf<String>()
        var start = 0

        while (start < line.length) {
            val end = minOf(start + maxLength, line.length)
            result.add(line.substring(start, end))
            start = end
        }

        return result
    }
}
