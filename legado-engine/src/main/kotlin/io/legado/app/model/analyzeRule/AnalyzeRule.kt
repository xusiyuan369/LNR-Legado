package io.legado.app.model.analyzeRule

import com.script.rhino.RhinoClassShutter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.mozilla.javascript.Context
import org.mozilla.javascript.ScriptableObject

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
