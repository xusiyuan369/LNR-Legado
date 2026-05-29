package io.legado.app.model.analyzeRule

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue

/**
 * 书源加载器
 */
object BookSourceLoader {
    private val mapper = ObjectMapper().apply {
        registerModule(KotlinModule.Builder().build())
        configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    }

    /**
     * 从 JSON 字符串加载书源
     */
    fun loadFromJson(json: String): List<BookSourceData> {
        return try {
            // 尝试解析为数组
            mapper.readValue<List<BookSourceData>>(json)
        } catch (e: Exception) {
            try {
                // 尝试解析为单个对象
                listOf(mapper.readValue<BookSourceData>(json))
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    /**
     * 从 JSON 文件加载书源
     */
    fun loadFromFile(filePath: String): List<BookSourceData> {
        return try {
            val json = java.io.File(filePath).readText()
            loadFromJson(json)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 书源数据类
     */
    data class BookSourceData(
        val bookSourceName: String = "",
        val bookSourceGroup: String = "",
        val bookSourceUrl: String = "",
        val bookSourceOrder: Int = 0,
        val enabled: Boolean = true,
        val enabledExplore: Boolean = true,
        val loginUrl: String = "",
        val loginUi: String = "",
        val loginCheckJs: String = "",
        val bookSourceComment: String = "",
        val lastUpdateTime: Long = 0,
        val customOrder: Int = 0,
        val header: String = "",
        val searchUrl: String = "",
        val exploreUrl: String = "",
        val bookUrlPattern: String = "",
        val ruleSearch: String = "",
        val ruleExplore: String = "",
        val ruleBookInfo: String = "",
        val ruleToc: String = "",
        val ruleContent: String = ""
    ) : BookSource {
        override val sourceUrl: String get() = bookSourceUrl
        override val sourceName: String get() = bookSourceName
        override val sourceGroup: String get() = bookSourceGroup
        override val sourceOrder: Int get() = bookSourceOrder
        override val bookInfoRule: BookInfoRule
            get() = try {
                mapper.readValue(ruleBookInfo)
            } catch (e: Exception) {
                BookInfoRule()
            }
        override val tocRule: TocRule
            get() = try {
                mapper.readValue(ruleToc)
            } catch (e: Exception) {
                TocRule()
            }
        override val contentRule: ContentRule
            get() = try {
                mapper.readValue(ruleContent)
            } catch (e: Exception) {
                ContentRule()
            }
        override val ruleSearch: SearchRule
            get() = try {
                mapper.readValue(ruleSearch)
            } catch (e: Exception) {
                SearchRule()
            }
        override val ruleExplore: ExploreRule
            get() = try {
                mapper.readValue(ruleExplore)
            } catch (e: Exception) {
                ExploreRule()
            }
    }
}
