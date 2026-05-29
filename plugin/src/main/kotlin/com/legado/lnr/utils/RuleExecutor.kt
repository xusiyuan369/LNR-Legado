package com.legado.lnr.utils

import com.script.rhino.RhinoClassShutter
import io.legado.app.model.analyzeRule.AnalyzeByJSoup
import io.legado.app.model.analyzeRule.AnalyzeByJSonPath
import io.legado.app.model.analyzeRule.AnalyzeByXPath
import io.legado.app.model.analyzeRule.AnalyzeByRegex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.mozilla.javascript.Context
import org.mozilla.javascript.Scriptable
import java.net.URL
import java.net.URLConnection

/**
 * 规则执行器
 */
object RuleExecutor {

    private var rhinoContext: Context? = null
    private var rhinoScope: Scriptable? = null

    /**
     * 初始化 JS 引擎
     */
    private fun initJsEngine() {
        if (rhinoContext == null) {
            rhinoContext = Context.enter().apply {
                optimizationLevel = -1
                languageVersion = Context.VERSION_ES6
                classShutter = RhinoClassShutter
            }
            rhinoScope = rhinoContext!!.initSafeStandardObjects(null, true)
        }
    }

    /**
     * 执行 JavaScript
     */
    fun executeJS(js: String, content: String?): String? {
        return try {
            initJsEngine()

            content?.let {
                rhinoScope?.put("content", rhinoScope, Context.javaToJS(it, rhinoScope))
                rhinoScope?.put("result", rhinoScope, Context.javaToJS(it, rhinoScope))
            }

            val result = rhinoContext?.evaluateString(rhinoScope, js, "js", 1, null)
            result?.toString()
        } catch (e: Exception) {
            android.util.Log.e("RuleExecutor", "执行 JS 失败: ${e.message}", e)
            null
        }
    }

    /**
     * 执行规则
     */
    suspend fun executeRule(content: String, rule: String): Any? {
        if (rule.isBlank()) return content

        return withContext(Dispatchers.IO) {
            try {
                when {
                    // JS 规则
                    rule.startsWith("js:") || rule.startsWith("@js:") -> {
                        val js = rule.removePrefix("js:").removePrefix("@js:")
                        executeJS(js, content)
                    }

                    // JSONPath 规则
                    rule.startsWith("$.") || rule.startsWith("$[") || rule.startsWith("@json:") -> {
                        val jsonRule = rule.removePrefix("@json:")
                        AnalyzeByJSonPath(content).getString(jsonRule)
                    }

                    // XPath 规则
                    rule.startsWith("//") || rule.startsWith("/") || rule.startsWith("@xpath:") -> {
                        val xpathRule = rule.removePrefix("@xpath:")
                        val doc = Jsoup.parse(content)
                        AnalyzeByXPath(doc).getString(xpathRule)
                    }

                    // 正则规则
                    rule.startsWith("@regex:") || rule.startsWith("@Regex:") -> {
                        val regexRule = rule.removePrefix("@regex:").removePrefix("@Regex:")
                        AnalyzeByRegex.getElement(content, arrayOf(regexRule))?.firstOrNull()
                    }

                    // CSS 选择器规则
                    rule.startsWith("@css:") -> {
                        val cssRule = rule.removePrefix("@css:")
                        val doc = Jsoup.parse(content)
                        AnalyzeByJSoup(doc).getString(cssRule)
                    }

                    // 默认使用 CSS 选择器
                    else -> {
                        val doc = Jsoup.parse(content)
                        AnalyzeByJSoup(doc).getString(rule)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("RuleExecutor", "执行规则失败: ${e.message}", e)
                null
            }
        }
    }

    /**
     * 获取字符串结果
     */
    suspend fun getString(content: String, rule: String): String {
        if (rule.isBlank()) return ""

        return withContext(Dispatchers.IO) {
            try {
                val result = executeRule(content, rule)
                resultToString(result)
            } catch (e: Exception) {
                ""
            }
        }
    }

    /**
     * 从元素获取字符串
     */
    fun getStringFromElement(element: Any?, rule: String): String {
        if (element == null || rule.isBlank()) return ""

        return try {
            when (element) {
                is org.jsoup.nodes.Element -> {
                    when {
                        rule.startsWith("@") -> element.attr(rule.substring(1))
                        rule == "text" -> element.text()
                        rule == "html" -> element.outerHtml()
                        else -> element.select(rule).first()?.text() ?: ""
                    }
                }
                is String -> {
                    val doc = Jsoup.parse(element)
                    AnalyzeByJSoup(doc).getString(rule) ?: ""
                }
                else -> ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * 获取 URL 内容
     */
    suspend fun fetchUrl(url: String, headers: Map<String, String> = emptyMap()): String {
        return withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection() as URLConnection
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                // 设置请求头
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                headers.forEach { (key, value) ->
                    connection.setRequestProperty(key, value)
                }

                connection.getInputStream().bufferedReader().use { it.readText() }
            } catch (e: Exception) {
                android.util.Log.e("RuleExecutor", "获取 URL 失败: ${e.message}", e)
                ""
            }
        }
    }

    /**
     * 结果转字符串
     */
    private fun resultToString(result: Any?): String {
        return when (result) {
            null -> ""
            is String -> result
            is Number -> result.toString()
            is Boolean -> result.toString()
            is List<*> -> result.firstOrNull()?.toString() ?: ""
            else -> result.toString()
        }
    }

    /**
     * 关闭 JS 引擎
     */
    fun close() {
        try {
            Context.exit()
        } catch (e: Exception) {
            // 忽略
        }
        rhinoContext = null
        rhinoScope = null
    }
}
