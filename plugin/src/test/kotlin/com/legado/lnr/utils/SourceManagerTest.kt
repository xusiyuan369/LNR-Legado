package com.legado.lnr.utils

import com.legado.lnr.model.LegadoBookSource
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * SourceManager 单元测试
 */
class SourceManagerTest {

    private lateinit var sourceManager: SourceManager

    @Before
    fun setUp() {
        sourceManager = SourceManager()
    }

    @Test
    fun `test import single source`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "enabled": true
        }
        """.trimIndent()

        val count = sourceManager.importFromJson(json)
        assertEquals(1, count)
        assertEquals(1, sourceManager.getSourceCount())
    }

    @Test
    fun `test import multiple sources`() {
        val json = """
        [
            {
                "bookSourceName": "Source 1",
                "bookSourceUrl": "https://example1.com",
                "enabled": true
            },
            {
                "bookSourceName": "Source 2",
                "bookSourceUrl": "https://example2.com",
                "enabled": true
            }
        ]
        """.trimIndent()

        val count = sourceManager.importFromJson(json)
        assertEquals(2, count)
        assertEquals(2, sourceManager.getSourceCount())
    }

    @Test
    fun `test import disabled source`() {
        val json = """
        {
            "bookSourceName": "Disabled Source",
            "bookSourceUrl": "https://example.com",
            "enabled": false
        }
        """.trimIndent()

        val count = sourceManager.importFromJson(json)
        assertEquals(0, count)
        assertEquals(0, sourceManager.getSourceCount())
    }

    @Test
    fun `test import duplicate source`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "enabled": true
        }
        """.trimIndent()

        sourceManager.importFromJson(json)
        val count = sourceManager.importFromJson(json)
        assertEquals(0, count)
        assertEquals(1, sourceManager.getSourceCount())
    }

    @Test
    fun `test get all sources`() {
        val json = """
        [
            {
                "bookSourceName": "Source 1",
                "bookSourceUrl": "https://example1.com",
                "enabled": true
            },
            {
                "bookSourceName": "Source 2",
                "bookSourceUrl": "https://example2.com",
                "enabled": false
            }
        ]
        """.trimIndent()

        sourceManager.importFromJson(json)
        val allSources = sourceManager.getAllSources()
        assertEquals(2, allSources.size)
    }

    @Test
    fun `test get enabled sources`() {
        val json = """
        [
            {
                "bookSourceName": "Source 1",
                "bookSourceUrl": "https://example1.com",
                "enabled": true
            },
            {
                "bookSourceName": "Source 2",
                "bookSourceUrl": "https://example2.com",
                "enabled": false
            }
        ]
        """.trimIndent()

        sourceManager.importFromJson(json)
        val enabledSources = sourceManager.getEnabledSources()
        assertEquals(1, enabledSources.size)
        assertEquals("Source 1", enabledSources[0].bookSourceName)
    }

    @Test
    fun `test get source by url`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "enabled": true
        }
        """.trimIndent()

        sourceManager.importFromJson(json)
        val source = sourceManager.getSourceByUrl("https://example.com")
        assertNotNull(source)
        assertEquals("Test Source", source?.bookSourceName)
    }

    @Test
    fun `test search sources`() {
        val json = """
        [
            {
                "bookSourceName": "Novel Source",
                "bookSourceUrl": "https://novel.com",
                "bookSourceGroup": "小说",
                "enabled": true
            },
            {
                "bookSourceName": "Comic Source",
                "bookSourceUrl": "https://comic.com",
                "bookSourceGroup": "漫画",
                "enabled": true
            }
        ]
        """.trimIndent()

        sourceManager.importFromJson(json)
        val results = sourceManager.searchSources("Novel")
        assertEquals(1, results.size)
        assertEquals("Novel Source", results[0].bookSourceName)
    }

    @Test
    fun `test toggle source`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "enabled": true
        }
        """.trimIndent()

        sourceManager.importFromJson(json)
        sourceManager.toggleSource("https://example.com", false)

        val source = sourceManager.getSourceByUrl("https://example.com")
        assertNotNull(source)
        assertFalse(source?.enabled ?: true)
    }

    @Test
    fun `test remove source`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "enabled": true
        }
        """.trimIndent()

        sourceManager.importFromJson(json)
        sourceManager.removeSource("https://example.com")

        assertEquals(0, sourceManager.getSourceCount())
    }

    @Test
    fun `test clear sources`() {
        val json = """
        [
            {
                "bookSourceName": "Source 1",
                "bookSourceUrl": "https://example1.com",
                "enabled": true
            },
            {
                "bookSourceName": "Source 2",
                "bookSourceUrl": "https://example2.com",
                "enabled": true
            }
        ]
        """.trimIndent()

        sourceManager.importFromJson(json)
        sourceManager.clearSources()

        assertEquals(0, sourceManager.getSourceCount())
    }

    @Test
    fun `test get source groups`() {
        val json = """
        [
            {
                "bookSourceName": "Source 1",
                "bookSourceUrl": "https://example1.com",
                "bookSourceGroup": "小说",
                "enabled": true
            },
            {
                "bookSourceName": "Source 2",
                "bookSourceUrl": "https://example2.com",
                "bookSourceGroup": "漫画",
                "enabled": true
            },
            {
                "bookSourceName": "Source 3",
                "bookSourceUrl": "https://example3.com",
                "bookSourceGroup": "小说",
                "enabled": true
            }
        ]
        """.trimIndent()

        sourceManager.importFromJson(json)
        val groups = sourceManager.getSourceGroups()

        assertEquals(2, groups.size)
        assertTrue(groups.contains("小说"))
        assertTrue(groups.contains("漫画"))
    }

    @Test
    fun `test get sources by group`() {
        val json = """
        [
            {
                "bookSourceName": "Source 1",
                "bookSourceUrl": "https://example1.com",
                "bookSourceGroup": "小说",
                "enabled": true
            },
            {
                "bookSourceName": "Source 2",
                "bookSourceUrl": "https://example2.com",
                "bookSourceGroup": "漫画",
                "enabled": true
            }
        ]
        """.trimIndent()

        sourceManager.importFromJson(json)
        val novelSources = sourceManager.getSourcesByGroup("小说")

        assertEquals(1, novelSources.size)
        assertEquals("Source 1", novelSources[0].bookSourceName)
    }

    @Test
    fun `test export to json`() {
        val json = """
        {
            "bookSourceName": "Test Source",
            "bookSourceUrl": "https://example.com",
            "enabled": true
        }
        """.trimIndent()

        sourceManager.importFromJson(json)
        val exported = sourceManager.exportToJson()

        assertTrue(exported.contains("Test Source"))
        assertTrue(exported.contains("https://example.com"))
    }
}
