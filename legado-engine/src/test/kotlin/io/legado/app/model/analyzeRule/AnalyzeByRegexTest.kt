package io.legado.app.model.analyzeRule

import org.junit.Assert.*
import org.junit.Test

/**
 * AnalyzeByRegex 单元测试
 */
class AnalyzeByRegexTest {

    @Test
    fun `test getElement with simple regex`() {
        val content = "Hello World 123"
        val regs = arrayOf("(\\d+)")
        val result = AnalyzeByRegex.getElement(content, regs)
        assertNotNull(result)
        assertEquals("123", result?.firstOrNull())
    }

    @Test
    fun `test getElement with multiple groups`() {
        val content = "Name: John, Age: 25"
        val regs = arrayOf("Name: (\\w+), Age: (\\d+)")
        val result = AnalyzeByRegex.getElement(content, regs, 1)
        assertNotNull(result)
        assertEquals("John", result?.get(0))
        assertEquals("25", result?.get(1))
    }

    @Test
    fun `test getElement with no match`() {
        val content = "Hello World"
        val regs = arrayOf("(\\d+)")
        val result = AnalyzeByRegex.getElement(content, regs)
        assertNull(result)
    }

    @Test
    fun `test getElements with multiple matches`() {
        val content = "Item1, Item2, Item3"
        val regs = arrayOf("(Item\\d)")
        val result = AnalyzeByRegex.getElements(content, regs)
        assertEquals(3, result.size)
        assertEquals("Item1", result[0][0])
        assertEquals("Item2", result[1][0])
        assertEquals("Item3", result[2][0])
    }

    @Test
    fun `test getElements with no match`() {
        val content = "Hello World"
        val regs = arrayOf("(Item\\d)")
        val result = AnalyzeByRegex.getElements(content, regs)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `test getElement with empty regex array`() {
        val content = "Hello World"
        val regs = emptyArray<String>()
        val result = AnalyzeByRegex.getElement(content, regs)
        assertNull(result)
    }
}
