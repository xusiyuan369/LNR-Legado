package com.legado.lnr.utils

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import com.legado.lnr.model.LegadoBookSource

/**
 * 书源管理器
 */
class SourceManager {

    private val mapper = ObjectMapper().apply {
        registerModule(KotlinModule.Builder().build())
        configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    }

    private val sources = mutableListOf<LegadoBookSource>()

    /**
     * 从 JSON 字符串导入书源
     */
    fun importFromJson(json: String): Int {
        return try {
            val newSources = try {
                mapper.readValue<List<LegadoBookSource>>(json)
            } catch (e: Exception) {
                listOf(mapper.readValue<LegadoBookSource>(json))
            }

            var addedCount = 0
            for (source in newSources) {
                if (source.enabled && !sources.any { it.bookSourceUrl == source.bookSourceUrl }) {
                    sources.add(source)
                    addedCount++
                }
            }

            addedCount
        } catch (e: Exception) {
            android.util.Log.e("SourceManager", "导入书源失败: ${e.message}", e)
            0
        }
    }

    /**
     * 从文件导入书源
     */
    fun importFromFile(filePath: String): Int {
        return try {
            val json = java.io.File(filePath).readText()
            importFromJson(json)
        } catch (e: Exception) {
            android.util.Log.e("SourceManager", "从文件导入书源失败: ${e.message}", e)
            0
        }
    }

    /**
     * 获取所有书源
     */
    fun getAllSources(): List<LegadoBookSource> {
        return sources.toList()
    }

    /**
     * 获取启用的书源
     */
    fun getEnabledSources(): List<LegadoBookSource> {
        return sources.filter { it.enabled }
    }

    /**
     * 根据 URL 获取书源
     */
    fun getSourceByUrl(url: String): LegadoBookSource? {
        return sources.find { it.bookSourceUrl == url }
    }

    /**
     * 根据名称搜索书源
     */
    fun searchSources(keyword: String): List<LegadoBookSource> {
        return sources.filter {
            it.bookSourceName.contains(keyword, ignoreCase = true) ||
            it.bookSourceGroup.contains(keyword, ignoreCase = true)
        }
    }

    /**
     * 启用/禁用书源
     */
    fun toggleSource(url: String, enabled: Boolean) {
        val index = sources.indexOfFirst { it.bookSourceUrl == url }
        if (index >= 0) {
            val source = sources[index]
            sources[index] = source.copy(enabled = enabled)
        }
    }

    /**
     * 删除书源
     */
    fun removeSource(url: String) {
        sources.removeAll { it.bookSourceUrl == url }
    }

    /**
     * 清空书源
     */
    fun clearSources() {
        sources.clear()
    }

    /**
     * 获取书源数量
     */
    fun getSourceCount(): Int {
        return sources.size
    }

    /**
     * 获取书源分组
     */
    fun getSourceGroups(): List<String> {
        return sources.map { it.bookSourceGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }

    /**
     * 按分组获取书源
     */
    fun getSourcesByGroup(group: String): List<LegadoBookSource> {
        return sources.filter { it.bookSourceGroup == group }
    }

    /**
     * 导出书源为 JSON
     */
    fun exportToJson(): String {
        return try {
            mapper.writerWithDefaultPrettyPrinter().writeValueAsString(sources)
        } catch (e: Exception) {
            "[]"
        }
    }

    /**
     * 保存书源到文件
     */
    fun saveToFile(filePath: String) {
        try {
            java.io.File(filePath).writeText(exportToJson())
        } catch (e: Exception) {
            android.util.Log.e("SourceManager", "保存书源失败: ${e.message}", e)
        }
    }
}
