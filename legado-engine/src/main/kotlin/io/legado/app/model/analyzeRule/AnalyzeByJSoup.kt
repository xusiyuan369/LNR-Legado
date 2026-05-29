package io.legado.app.model.analyzeRule

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.TextNode
import org.jsoup.select.Elements

/**
 * JSoup 解析器 - 从 Legado 移植
 */
class AnalyzeByJSoup(doc: Any) {
    private val element: Element = when (doc) {
        is Element -> doc
        is Document -> doc
        is String -> Jsoup.parse(doc)
        else -> throw IllegalArgumentException("Unsupported type: ${doc::class.java}")
    }

    /**
     * 获取元素集合
     */
    internal fun getElements(rule: String): Elements {
        if (rule.isEmpty()) return Elements(element)
        return try {
            element.select(rule)
        } catch (e: Exception) {
            Elements()
        }
    }

    /**
     * 获取单个字符串
     */
    internal fun getString(ruleStr: String): String? {
        if (ruleStr.isEmpty()) return element.outerHtml()

        val sourceRule = SourceRule(ruleStr)
        val elements = getElements(sourceRule.rule)

        if (elements.isEmpty()) return null

        return when (sourceRule.type) {
            "text" -> elements.text()
            "textNodes" -> elements.flatMap { it.textNodes() }.joinToString("\n") { it.text().trim() }
            "ownText" -> elements.ownText()
            "html" -> elements.outerHtml()
            "src" -> elements.attr("src")
            "href" -> elements.attr("href")
            "data-src" -> elements.attr("data-src")
            "alt" -> elements.attr("alt")
            "title" -> elements.attr("title")
            "value" -> elements.`val`()
            else -> {
                if (sourceRule.type.startsWith("@")) {
                    elements.attr(sourceRule.type.substring(1))
                } else {
                    elements.first()?.let { getResult(it, sourceRule.type) }
                }
            }
        }
    }

    /**
     * 获取字符串（非空）
     */
    internal fun getString0(ruleStr: String): String {
        return getString(ruleStr) ?: ""
    }

    /**
     * 获取字符串列表
     */
    internal fun getStringList(ruleStr: String): List<String> {
        if (ruleStr.isEmpty()) return listOf(element.outerHtml())

        val sourceRule = SourceRule(ruleStr)
        val elements = getElements(sourceRule.rule)

        if (elements.isEmpty()) return emptyList()

        return when (sourceRule.type) {
            "text" -> elements.map { it.text() }
            "textNodes" -> elements.flatMap { it.textNodes() }.map { it.text().trim() }
            "ownText" -> elements.map { it.ownText() }
            "html" -> elements.map { it.outerHtml() }
            "src" -> elements.map { it.attr("src") }
            "href" -> elements.map { it.attr("href") }
            "data-src" -> elements.map { it.attr("data-src") }
            "alt" -> elements.map { it.attr("alt") }
            "title" -> elements.map { it.attr("title") }
            "value" -> elements.map { it.`val`() }
            else -> {
                if (sourceRule.type.startsWith("@")) {
                    val attr = sourceRule.type.substring(1)
                    elements.map { it.attr(attr) }
                } else {
                    elements.mapNotNull { getResult(it, sourceRule.type) }
                }
            }
        }
    }

    private fun getResult(element: Element, type: String): String? {
        return when (type) {
            "text" -> element.text()
            "ownText" -> element.ownText()
            "html" -> element.outerHtml()
            "src" -> element.attr("src")
            "href" -> element.attr("href")
            "data-src" -> element.attr("data-src")
            "alt" -> element.attr("alt")
            "title" -> element.attr("title")
            "value" -> element.`val`()
            else -> {
                if (type.startsWith("@")) {
                    element.attr(type.substring(1))
                } else {
                    element.select(type).first()?.outerHtml()
                }
            }
        }
    }

    /**
     * 规则解析内部类
     */
    private class SourceRule(rule: String) {
        var rule: String = rule
        var type: String = "text"

        init {
            val dotIndex = rule.lastIndexOf('.')
            if (dotIndex > 0) {
                val lastPart = rule.substring(dotIndex + 1)
                if (lastPart in listOf("text", "textNodes", "ownText", "html", "src", "href", "data-src", "alt", "title", "value")
                    || lastPart.startsWith("@")
                ) {
                    this.rule = rule.substring(0, dotIndex)
                    this.type = lastPart
                }
            }
        }
    }
}
