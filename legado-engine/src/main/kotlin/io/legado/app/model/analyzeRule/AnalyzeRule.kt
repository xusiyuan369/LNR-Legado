package io.legado.app.model.analyzeRule

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Element

/**
 * 统一解析规则入口 - 从 Legado 移植
 */
class AnalyzeRule(
    private val bookSource: BookSource? = null
) {
    private var jsEngine: RhinoHelper? = null

    /**
     * 解析规则，获取单个结果
     */
    suspend fun getString(
        content: String,
        rule: String,
        isHtml: Boolean = true
    ): String? {
        if (rule.isEmpty()) return content
        if (rule.startsWith("@")) return content

        return withContext(Dispatchers.IO) {
            try {
                val analyzeRule = AnalyzeRuleParser(rule)
                when (analyzeRule.mode) {
                    AnalyzeMode.JS -> evalJS(analyzeRule.rule, content)
                    AnalyzeMode.CSS -> {
                        val doc = if (isHtml) Jsoup.parse(content) else Jsoup.parseBodyFragment(content)
                        AnalyzeByJSoup(doc).getString(analyzeRule.rule)
                    }
                    AnalyzeMode.XPATH -> {
                        val doc = if (isHtml) Jsoup.parse(content) else Jsoup.parseBodyFragment(content)
                        AnalyzeByXPath(doc).getString(analyzeRule.rule)
                    }
                    AnalyzeMode.JSON -> AnalyzeByJSonPath(content).getString(analyzeRule.rule)
                    AnalyzeMode.REGEX -> AnalyzeByRegex.getElement(content, arrayOf(analyzeRule.rule))?.firstOrNull()
                    AnalyzeMode.DEFAULT -> {
                        val doc = if (isHtml) Jsoup.parse(content) else Jsoup.parseBodyFragment(content)
                        AnalyzeByJSoup(doc).getString(rule)
                    }
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * 解析规则，获取列表结果
     */
    suspend fun getStringList(
        content: String,
        rule: String,
        isHtml: Boolean = true
    ): List<String> {
        if (rule.isEmpty()) return emptyList()

        return withContext(Dispatchers.IO) {
            try {
                val analyzeRule = AnalyzeRuleParser(rule)
                when (analyzeRule.mode) {
                    AnalyzeMode.JS -> {
                        val result = evalJS(analyzeRule.rule, content)
                        if (result.isNullOrBlank()) emptyList() else listOf(result)
                    }
                    AnalyzeMode.CSS -> {
                        val doc = if (isHtml) Jsoup.parse(content) else Jsoup.parseBodyFragment(content)
                        AnalyzeByJSoup(doc).getStringList(analyzeRule.rule)
                    }
                    AnalyzeMode.XPATH -> {
                        val doc = if (isHtml) Jsoup.parse(content) else Jsoup.parseBodyFragment(content)
                        AnalyzeByXPath(doc).getStringList(analyzeRule.rule)
                    }
                    AnalyzeMode.JSON -> AnalyzeByJSonPath(content).getStringList(analyzeRule.rule)
                    AnalyzeMode.REGEX -> {
                        AnalyzeByRegex.getElements(content, arrayOf(analyzeRule.rule)).map { it.firstOrNull() ?: "" }
                    }
                    else -> emptyList()
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    /**
     * 获取元素列表，用于 bookList / chapterList 等场景
     * 返回的元素可以是 Element（HTML）、JXNode（XPath）、Any（JSON）
     */
    suspend fun getElements(
        content: String,
        rule: String,
        isHtml: Boolean = true
    ): List<Any> {
        if (rule.isEmpty()) return emptyList()

        return withContext(Dispatchers.IO) {
            try {
                val parsed = AnalyzeRuleParser(rule)
                when (parsed.mode) {
                    AnalyzeMode.JS -> {
                        // JS 规则返回字符串，作为单元素列表
                        val result = evalJS(parsed.rule, content)
                        if (result.isNullOrBlank()) emptyList() else listOf(result)
                    }
                    AnalyzeMode.CSS -> {
                        val doc = if (isHtml) Jsoup.parse(content) else Jsoup.parseBodyFragment(content)
                        AnalyzeByJSoup(doc).getElements(parsed.rule).toList()
                    }
                    AnalyzeMode.XPATH -> {
                        val doc = if (isHtml) Jsoup.parse(content) else Jsoup.parseBodyFragment(content)
                        AnalyzeByXPath(doc).getElements(parsed.rule) ?: emptyList()
                    }
                    AnalyzeMode.JSON -> {
                        AnalyzeByJSonPath(content).getList(parsed.rule) ?: emptyList()
                    }
                    AnalyzeMode.REGEX -> {
                        AnalyzeByRegex.getElements(content, arrayOf(parsed.rule))
                            .mapNotNull { it.firstOrNull() }
                    }
                    else -> emptyList()
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    /**
     * 从已解析的元素上执行规则获取字符串
     * 元素可以是 Element / String / JSON 对象
     */
    suspend fun getStringFromElement(element: Any, rule: String): String? {
        if (rule.isEmpty()) return element.toString()

        return withContext(Dispatchers.IO) {
            try {
                when (element) {
                    is Element -> AnalyzeByJSoup(element).getString(rule)
                    is String -> {
                        val trimmed = element.trim()
                        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                            AnalyzeByJSonPath(element).getString(rule)
                        } else {
                            AnalyzeByJSoup(Jsoup.parse(element)).getString(rule)
                        }
                    }
                    else -> {
                        // JSON 对象/数组元素，尝试用 JSONPath
                        try {
                            AnalyzeByJSonPath(element).getString(rule)
                        } catch (e: Exception) {
                            element.toString()
                        }
                    }
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * 执行 JavaScript
     */
    private suspend fun evalJS(js: String, content: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val helper = getJsEngine()
                helper.eval(js, content)
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun getJsEngine(): RhinoHelper {
        if (jsEngine == null) {
            jsEngine = RhinoHelper(bookSource)
        }
        return jsEngine!!
    }

    /**
     * 释放资源
     */
    fun close() {
        jsEngine?.close()
        jsEngine = null
    }
}
