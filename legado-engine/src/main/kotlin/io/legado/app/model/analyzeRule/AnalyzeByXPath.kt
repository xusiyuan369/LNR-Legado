package io.legado.app.model.analyzeRule

import cn.wanghaomiao.xpath.exception.XpathSyntaxErrorException
import cn.wanghaomiao.xpath.model.JXNode
import cn.wanghaomiao.xpath.spi.JaxpHandler
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * XPath 解析器 - 从 Legado 移植
 */
class AnalyzeByXPath(doc: Any) {
    private val element: Element = when (doc) {
        is Element -> doc
        is Document -> doc
        is String -> Jsoup.parse(doc)
        else -> throw IllegalArgumentException("Unsupported type: ${doc::class.java}")
    }

    /**
     * 获取元素列表
     */
    internal fun getElements(xPath: String): List<JXNode>? {
        if (xPath.isEmpty()) return null
        return try {
            val jxDocument = cn.wanghaomiao.xpath.util.JXDocument(element)
            val nodes = jxDocument.selN(xPath)
            nodes?.filter { it.isElement }
        } catch (e: XpathSyntaxErrorException) {
            null
        }
    }

    /**
     * 获取字符串列表
     */
    internal fun getStringList(xPath: String): List<String> {
        if (xPath.isEmpty()) return listOf(element.outerHtml())
        return try {
            val jxDocument = cn.wanghaomiao.xpath.util.JXDocument(element)
            val nodes = jxDocument.sel(xPath)
            nodes?.map { it.toString() } ?: emptyList()
        } catch (e: XpathSyntaxErrorException) {
            emptyList()
        }
    }

    /**
     * 获取单个字符串
     */
    fun getString(rule: String): String? {
        if (rule.isEmpty()) return element.outerHtml()
        return try {
            val jxDocument = cn.wanghaomiao.xpath.util.JXDocument(element)
            val result = jxDocument.selOne(rule)
            result?.toString()
        } catch (e: XpathSyntaxErrorException) {
            null
        }
    }
}
