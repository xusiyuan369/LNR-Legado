package io.legado.app.model.analyzeRule

/**
 * 解析规则模式
 */
enum class AnalyzeMode {
    DEFAULT, CSS, XPATH, JSON, REGEX, JS
}

/**
 * 规则解析器
 */
class AnalyzeRuleParser(rule: String) {
    var mode: AnalyzeMode = AnalyzeMode.DEFAULT
    var rule: String = rule

    init {
        parseRule(rule)
    }

    private fun parseRule(input: String) {
        when {
            input.startsWith("$.") || input.startsWith("$[") -> {
                mode = AnalyzeMode.JSON
                rule = input
            }
            input.startsWith("//") || input.startsWith("/") -> {
                mode = AnalyzeMode.XPATH
                rule = input
            }
            input.startsWith("@css:") -> {
                mode = AnalyzeMode.CSS
                rule = input.substring(5)
            }
            input.startsWith("@json:") -> {
                mode = AnalyzeMode.JSON
                rule = input.substring(6)
            }
            input.startsWith("@xpath:") -> {
                mode = AnalyzeMode.XPATH
                rule = input.substring(7)
            }
            input.startsWith("@regex:") || input.startsWith("@Regex:") -> {
                mode = AnalyzeMode.REGEX
                rule = input.substring(7)
            }
            input.startsWith("js:") || input.startsWith("JS:") -> {
                mode = AnalyzeMode.JS
                rule = input.substring(3)
            }
            input.startsWith("@js:") -> {
                mode = AnalyzeMode.JS
                rule = input.substring(4)
            }
            input.contains("@css:") -> {
                mode = AnalyzeMode.CSS
                rule = input.substringAfter("@css:")
            }
            input.contains("@json:") -> {
                mode = AnalyzeMode.JSON
                rule = input.substringAfter("@json:")
            }
            input.contains("@xpath:") -> {
                mode = AnalyzeMode.XPATH
                rule = input.substringAfter("@xpath:")
            }
            input.contains("@regex:") || input.contains("@Regex:") -> {
                mode = AnalyzeMode.REGEX
                rule = input.substringAfter("@Regex:").substringAfter("@regex:")
            }
            else -> {
                mode = AnalyzeMode.CSS
                rule = input
            }
        }
    }
}
