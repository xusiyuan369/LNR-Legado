package com.legado.lnr.model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import org.junit.Assert.*
import org.junit.Test

/**
 * LegadoBookSource 单元测试
 */
class LegadoBookSourceTest {

    private val mapper = ObjectMapper().apply {
        registerModule(KotlinModule.Builder().build())
    }

    @Test
    fun `test deserialize basic source`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "bookSourceGroup": "小说",
            "enabled": true
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)

        assertEquals("Test Source", source.bookSourceName)
        assertEquals("https://example.com", source.bookSourceUrl)
        assertEquals("小说", source.bookSourceGroup)
        assertTrue(source.enabled)
    }

    @Test
    fun `test deserialize with rules`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "ruleSearch": {
                "bookList": ".book-item",
                "name": ".book-title",
                "author": ".book-author"
            }
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)

        assertEquals(".book-item", source.ruleSearch.bookList)
        assertEquals(".book-title", source.ruleSearch.name)
        assertEquals(".book-author", source.ruleSearch.author)
    }

    @Test
    fun `test default values`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com"
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)

        assertEquals("", source.bookSourceGroup)
        assertTrue(source.enabled)
        assertTrue(source.enabledExplore)
        assertEquals(0, source.bookSourceOrder)
        assertEquals(0, source.customOrder)
        assertEquals(0, source.lastUpdateTime)
    }

    @Test
    fun `test exploreUrlList with JSON array`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "exploreUrl": "[{\"title\":\"推荐\",\"url\":\"https://example.com/recommend\"},{\"title\":\"排行\",\"url\":\"https://example.com/rank\"}]"
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)
        val exploreList = source.exploreUrlList

        assertEquals(2, exploreList.size)
        assertEquals("推荐", exploreList[0].first)
        assertEquals("https://example.com/recommend", exploreList[0].second)
        assertEquals("排行", exploreList[1].first)
        assertEquals("https://example.com/rank", exploreList[1].second)
    }

    @Test
    fun `test exploreUrlList with single URL`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "exploreUrl": "https://example.com/explore"
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)
        val exploreList = source.exploreUrlList

        assertEquals(1, exploreList.size)
        assertEquals("发现", exploreList[0].first)
        assertEquals("https://example.com/explore", exploreList[0].second)
    }

    @Test
    fun `test exploreUrlList with empty string`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "exploreUrl": ""
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)
        val exploreList = source.exploreUrlList

        assertTrue(exploreList.isEmpty())
    }

    @Test
    fun `test headerMap with JSON`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "header": "{\"User-Agent\":\"Mozilla/5.0\",\"Referer\":\"https://example.com\"}"
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)
        val headerMap = source.headerMap

        assertEquals("Mozilla/5.0", headerMap["User-Agent"])
        assertEquals("https://example.com", headerMap["Referer"])
    }

    @Test
    fun `test headerMap with empty string`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "header": ""
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)
        val headerMap = source.headerMap

        assertTrue(headerMap.isEmpty())
    }

    @Test
    fun `test ignore unknown properties`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "unknownProperty": "value",
            "anotherUnknown": 123
        }
        """.trimIndent()

        val source = mapper.readValue<LegadoBookSource>(json)

        assertEquals("Test Source", source.bookSourceName)
        assertEquals("https://example.com", source.bookSourceUrl)
    }
}
