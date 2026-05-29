package io.legado.app.model.analyzeRule

/**
 * 规则解析器 - 从 Legado 移植，无 Android 依赖
 */
class RuleAnalyzer(
    var data: String,
    private val code: Boolean = false
) {
    var pos = 0
    private val end: Int get() = data.length

    fun trim() {
        while (pos < end && data[pos].isWhitespace()) pos++
    }

    fun reSetPos() {
        pos = 0
    }

    private fun consumeTo(c: Char): String {
        val start = pos
        while (pos < end && data[pos] != c) pos++
        return data.substring(start, pos)
    }

    private fun consumeToAny(vararg chars: Char): String {
        val start = pos
        while (pos < end && data[pos] !in chars) pos++
        return data.substring(start, pos)
    }

    private fun findToAny(vararg chars: Char): Boolean {
        val p = pos
        while (p < end && data[p] !in chars) return true
        return false
    }

    private fun chompCodeBalanced(open: Char, close: Char): String? {
        var depth = 0
        var inSingleQuote = false
        var inDoubleQuote = false
        var inTemplate = false
        val start = pos

        while (pos < end) {
            val c = data[pos]
            when {
                inSingleQuote -> {
                    if (c == '\'' && data.getOrNull(pos - 1) != '\\') inSingleQuote = false
                }
                inDoubleQuote -> {
                    if (c == '"' && data.getOrNull(pos - 1) != '\\') inDoubleQuote = false
                }
                inTemplate -> {
                    if (c == '`' && data.getOrNull(pos - 1) != '\\') inTemplate = false
                }
                c == '\'' -> inSingleQuote = true
                c == '"' -> inDoubleQuote = true
                c == '`' -> inTemplate = true
                c == open -> depth++
                c == close -> {
                    depth--
                    if (depth == 0) {
                        pos++
                        return data.substring(start + 1, pos - 1)
                    }
                }
            }
            pos++
        }
        return null
    }

    private fun chompRuleBalanced(open: Char, close: Char): String? {
        var depth = 0
        var escaped = false
        val start = pos

        while (pos < end) {
            val c = data[pos]
            if (escaped) {
                escaped = false
                pos++
                continue
            }
            when (c) {
                '\\' -> escaped = true
                open -> depth++
                close -> {
                    depth--
                    if (depth == 0) {
                        pos++
                        return data.substring(start + 1, pos - 1)
                    }
                }
            }
            pos++
        }
        return null
    }

    private fun chompBalanced(open: Char, close: Char): String? {
        return if (code) chompCodeBalanced(open, close) else chompRuleBalanced(open, close)
    }

    /**
     * 核心规则切分方法
     */
    tailrec fun splitRule(vararg split: String): ArrayList<String> {
        val result = ArrayList<String>()
        val start = pos

        while (pos < end) {
            val c = data[pos]
            when {
                c == '@' -> {
                    if (pos > start) result.add(data.substring(start, pos))
                    pos++
                    return result.apply { addAll(splitRule(*split)) }
                }
                c == '{' -> chompBalanced('{', '}')
                c == '[' -> chompBalanced('[', ']')
                c == '(' -> chompBalanced('(', ')')
                split.any { data.startsWith(it, pos) } -> {
                    if (pos > start) result.add(data.substring(start, pos))
                    pos += split.first { data.startsWith(it, pos) }.length
                    return result.apply { addAll(splitRule(*split)) }
                }
            }
            pos++
        }

        if (pos > start) result.add(data.substring(start, pos))
        return result
    }

    /**
     * 内部规则解析
     */
    fun innerRule(inner: String, startStep: Int = 1, endStep: Int = 1, fr: (String) -> String?): String {
        val start = inner.indexOfFirst { it == '{' || it == '[' || it == '(' }
        if (start < 0) return fr(inner) ?: ""

        val close = when (inner[start]) {
            '{' -> '}'
            '[' -> ']'
            '(' -> ')'
            else -> return fr(inner) ?: ""
        }

        val rule = inner.substring(start + startStep, inner.length - endStep)
        return fr(rule) ?: ""
    }

    fun innerRule(startStr: String, endStr: String, fr: (String) -> String?): String {
        val startIdx = data.indexOf(startStr)
        if (startIdx < 0) return ""

        val endIdx = data.indexOf(endStr, startIdx + startStr.length)
        if (endIdx < 0) return ""

        val rule = data.substring(startIdx + startStr.length, endIdx)
        return fr(rule) ?: ""
    }
}
