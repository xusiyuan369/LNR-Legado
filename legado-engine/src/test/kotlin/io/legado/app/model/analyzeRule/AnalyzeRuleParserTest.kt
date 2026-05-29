package io.legado.app.model.analyzeRule

import org.junit.Assert.*
import org.junit.Test

/**
 * AnalyzeRuleParser 单元测试
 */
class AnalyzeRuleParserTest {

    @Test
    fun `test CSS selector rule`() {
        val parser = AnalyzeRuleParser("div.class")
        assertEquals(AnalyzeMode.CSS, parser.mode)
        assertEquals("div.class", parser.rule)
    }

    @Test
    fun `test CSS selector with prefix`() {
        val parser = AnalyzeRuleParser("@css:div.class")
        assertEquals(AnalyzeMode.CSS, parser.mode)
        assertEquals("div.class", parser.rule)
    }

    @Test
    fun `test XPath rule`() {
        val parser = AnalyzeRuleParser("//div[@class='test']")
        assertEquals(AnalyzeMode.XPATH, parser.mode)
        assertEquals("//div[@class='test']", parser.rule)
    }

    @Test
    fun `test XPath rule with prefix`() {
        val parser = AnalyzeRuleParser("@xpath://div")
        assertEquals(AnalyzeMode.XPATH, parser.mode)
        assertEquals("//div", parser.rule)
    }

    @Test
    fun `test JSONPath rule`() {
        val parser = AnalyzeRuleParser("$.data.name")
        assertEquals(AnalyzeMode.JSON, parser.mode)
        assertEquals("$.data.name", parser.rule)
    }

    @Test
    fun `test JSONPath rule with prefix`() {
        val parser = AnalyzeRuleParser("@json:$.data")
        assertEquals(AnalyzeMode.JSON, parser.mode)
        assertEquals("$.data", parser.rule)
    }

    @Test
    fun `test Regex rule`() {
        val parser = AnalyzeRuleParser("@regex:(\\d+)")
        assertEquals(AnalyzeMode.REGEX, parser.mode)
        assertEquals("(\\d+)", parser.rule)
    }

    @Test
    fun `test JS rule`() {
        val parser = AnalyzeRuleParser("js:return content")
        assertEquals(AnalyzeMode.JS, parser.mode)
        assertEquals("return content", parser.rule)
    }

    @Test
    fun `test JS rule with prefix`() {
        val parser = AnalyzeRuleParser("@js:return content")
        assertEquals(AnalyzeMode.JS, parser.mode)
        assertEquals("return content", parser.rule)
    }

    @Test
    fun `test JSONPath array rule`() {
        val parser = AnalyzeRuleParser("$[0].name")
        assertEquals(AnalyzeMode.JSON, parser.mode)
        assertEquals("$[0].name", parser.rule)
    }
}
