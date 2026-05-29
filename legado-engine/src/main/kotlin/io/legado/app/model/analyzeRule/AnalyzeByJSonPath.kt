package io.legado.app.model.analyzeRule

import com.jayway.jsonpath.Configuration
import com.jayway.jsonpath.JsonPath
import com.jayway.jsonpath.PathNotFoundException
import com.jayway.jsonpath.ReadContext
import com.jayway.jsonpath.spi.json.JacksonJsonProvider
import com.jayway.jsonpath.spi.mapper.JacksonMappingProvider

/**
 * JSONPath 解析器 - 从 Legado 移植
 */
class AnalyzeByJSonPath(json: Any) {
    private val ctx: ReadContext = parse(json)

    companion object {
        private val configuration: Configuration = Configuration.builder()
            .jsonProvider(JacksonJsonProvider())
            .mappingProvider(JacksonMappingProvider())
            .build()

        fun parse(json: Any): ReadContext {
            return when (json) {
                is String -> JsonPath.parse(json, configuration)
                else -> JsonPath.parse(json, configuration)
            }
        }
    }

    /**
     * 获取单个字符串
     */
    fun getString(rule: String): String? {
        if (rule.isEmpty()) return null
        return try {
            val result = ctx.read<Any>(rule)
            resultToString(result)
        } catch (e: PathNotFoundException) {
            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 获取字符串列表
     */
    internal fun getStringList(rule: String): List<String> {
        if (rule.isEmpty()) return emptyList()
        return try {
            val result = ctx.read<List<Any>>(rule)
            result.mapNotNull { resultToString(it) }
        } catch (e: PathNotFoundException) {
            emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 获取对象
     */
    internal fun getObject(rule: String): Any {
        return ctx.read(rule)
    }

    /**
     * 获取列表
     */
    internal fun getList(rule: String): ArrayList<Any>? {
        if (rule.isEmpty()) return null
        return try {
            val result = ctx.read<List<Any>>(rule)
            ArrayList(result)
        } catch (e: PathNotFoundException) {
            null
        } catch (e: Exception) {
            null
        }
    }

    private fun resultToString(result: Any?): String? {
        return when (result) {
            null -> null
            is String -> result
            is Number -> result.toString()
            is Boolean -> result.toString()
            is List<*> -> result.firstOrNull()?.toString()
            else -> result.toString()
        }
    }
}
