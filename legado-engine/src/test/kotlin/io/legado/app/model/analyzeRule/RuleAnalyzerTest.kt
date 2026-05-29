package io.legado.app.model.analyzeRule

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * RuleAnalyzer 单元测试
 */
class RuleAnalyzerTest {

    private lateinit var analyzer: RuleAnalyzer

    @Before
    fun setUp() {
        // 初始化测试环境
    }

    @Test
    fun `test basic rule splitting`() {
        analyzer = RuleAnalyzer("rule1@rule2@rule3")
        val result = analyzer.splitRule("@")
        assertEquals(3, result.size)
        assertEquals("rule1", result[0])
        assertEquals("rule2", result[1])
        assertEquals("rule3", result[2])
    }

    @Test
    fun `test rule splitting with nested brackets`() {
        analyzer = RuleAnalyzer("rule1[inner]@rule2{deep}")
        val result = analyzer.splitRule("@")
        assertEquals(2, result.size)
        assertEquals("rule1[inner]", result[0])
        assertEquals("rule2{deep}", result[1])
    }

    @Test
    fun `test trim`() {
        analyzer = RuleAnalyzer("  hello  ")
        analyzer.trim()
        assertEquals(2, analyzer.pos)
    }

    @Test
    fun `test reSetPos`() {
        analyzer = RuleAnalyzer("hello")
        analyzer.pos = 3
        analyzer.reSetPos()
        assertEquals(0, analyzer.pos)
    }

    @Test
    fun `test innerRule with curly braces`() {
        analyzer = RuleAnalyzer("")
        val result = analyzer.innerRule("prefix{content}suffix", 1, 1) { it }
        assertEquals("content", result)
    }

    @Test
    fun `test innerRule with square brackets`() {
        analyzer = RuleAnalyzer("")
        val result = analyzer.innerRule("prefix[content]suffix", 1, 1) { it }
        assertEquals("content", result)
    }

    @Test
    fun `test splitRule with multiple delimiters`() {
        analyzer = RuleAnalyzer("rule1||rule2&&rule3")
        val result = analyzer.splitRule("||", "&&")
        assertEquals(3, result.size)
        assertEquals("rule1", result[0])
        assertEquals("rule2", result[1])
        assertEquals("rule3", result[2])
    }

    @Test
    fun `test empty rule`() {
        analyzer = RuleAnalyzer("")
        val result = analyzer.splitRule("@")
        assertTrue(result.isEmpty())
    }
}
