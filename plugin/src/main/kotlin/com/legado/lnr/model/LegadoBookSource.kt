package com.legado.lnr.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

/**
 * Legado 书源数据模型
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class LegadoBookSource(
    @JsonProperty("bookSourceName")
    val bookSourceName: String = "",

    @JsonProperty("bookSourceGroup")
    val bookSourceGroup: String = "",

    @JsonProperty("bookSourceUrl")
    val bookSourceUrl: String = "",

    @JsonProperty("bookSourceOrder")
    val bookSourceOrder: Int = 0,

    @JsonProperty("enabled")
    val enabled: Boolean = true,

    @JsonProperty("enabledExplore")
    val enabledExplore: Boolean = true,

    @JsonProperty("loginUrl")
    val loginUrl: String = "",

    @JsonProperty("loginUi")
    val loginUi: String = "",

    @JsonProperty("loginCheckJs")
    val loginCheckJs: String = "",

    @JsonProperty("bookSourceComment")
    val bookSourceComment: String = "",

    @JsonProperty("lastUpdateTime")
    val lastUpdateTime: Long = 0,

    @JsonProperty("customOrder")
    val customOrder: Int = 0,

    @JsonProperty("header")
    val header: String = "",

    @JsonProperty("searchUrl")
    val searchUrl: String = "",

    @JsonProperty("exploreUrl")
    val exploreUrl: String = "",

    @JsonProperty("bookUrlPattern")
    val bookUrlPattern: String = "",

    @JsonProperty("ruleSearch")
    val ruleSearch: RuleSearch = RuleSearch(),

    @JsonProperty("ruleExplore")
    val ruleExplore: RuleExplore = RuleExplore(),

    @JsonProperty("ruleBookInfo")
    val ruleBookInfo: RuleBookInfo = RuleBookInfo(),

    @JsonProperty("ruleToc")
    val ruleToc: RuleToc = RuleToc(),

    @JsonProperty("ruleContent")
    val ruleContent: RuleContent = RuleContent()
) {
    /**
     * 获取探索页 URL 列表
     */
    val exploreUrlList: List<Pair<String, String>>
        get() {
            if (exploreUrl.isBlank()) return emptyList()
            return try {
                // 尝试解析 JSON 数组
                val mapper = com.fasterxml.jackson.databind.ObjectMapper()
                val typeRef = object : com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Any>>>() {}
                val list = mapper.readValue<List<Map<String, Any>>>(exploreUrl, typeRef)
                list.mapNotNull { map ->
                    val name = map["title"]?.toString() ?: map["name"]?.toString() ?: ""
                    val url = map["url"]?.toString() ?: ""
                    if (url.isNotBlank()) Pair(name, url) else null
                }
            } catch (e: Exception) {
                // 单个 URL
                listOf(Pair("发现", exploreUrl))
            }
        }

    /**
     * 获取请求头 Map
     */
    val headerMap: Map<String, String>
        get() {
            if (header.isBlank()) return emptyMap()
            return try {
                val mapper = com.fasterxml.jackson.databind.ObjectMapper()
                val typeRef = object : com.fasterxml.jackson.core.type.TypeReference<Map<String, String>>() {}
                mapper.readValue(header, typeRef)
            } catch (e: Exception) {
                emptyMap()
            }
        }
}

/**
 * 搜索规则
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class RuleSearch(
    @JsonProperty("bookList") val bookList: String = "",
    @JsonProperty("name") val name: String = "",
    @JsonProperty("author") val author: String = "",
    @JsonProperty("coverUrl") val coverUrl: String = "",
    @JsonProperty("intro") val intro: String = "",
    @JsonProperty("kind") val kind: String = "",
    @JsonProperty("lastChapter") val lastChapter: String = "",
    @JsonProperty("wordCount") val wordCount: String = "",
    @JsonProperty("bookUrl") val bookUrl: String = ""
)

/**
 * 探索规则
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class RuleExplore(
    @JsonProperty("bookList") val bookList: String = "",
    @JsonProperty("name") val name: String = "",
    @JsonProperty("author") val author: String = "",
    @JsonProperty("coverUrl") val coverUrl: String = "",
    @JsonProperty("intro") val intro: String = "",
    @JsonProperty("kind") val kind: String = "",
    @JsonProperty("lastChapter") val lastChapter: String = "",
    @JsonProperty("wordCount") val wordCount: String = "",
    @JsonProperty("bookUrl") val bookUrl: String = ""
)

/**
 * 书籍信息规则
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class RuleBookInfo(
    @JsonProperty("init") val init: String = "",
    @JsonProperty("name") val name: String = "",
    @JsonProperty("author") val author: String = "",
    @JsonProperty("coverUrl") val coverUrl: String = "",
    @JsonProperty("intro") val intro: String = "",
    @JsonProperty("kind") val kind: String = "",
    @JsonProperty("lastChapter") val lastChapter: String = "",
    @JsonProperty("updateTime") val updateTime: String = "",
    @JsonProperty("wordCount") val wordCount: String = "",
    @JsonProperty("tocUrl") val tocUrl: String = ""
)

/**
 * 目录规则
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class RuleToc(
    @JsonProperty("init") val init: String = "",
    @JsonProperty("list") val list: String = "",
    @JsonProperty("name") val name: String = "",
    @JsonProperty("coverUrl") val coverUrl: String = "",
    @JsonProperty("wordCount") val wordCount: String = "",
    @JsonProperty("updateTime") val updateTime: String = ""
)

/**
 * 正文规则
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class RuleContent(
    @JsonProperty("content") val content: String = "",
    @JsonProperty("title") val title: String = "",
    @JsonProperty("replaceRegex") val replaceRegex: String = "",
    @JsonProperty("imageStyle") val imageStyle: String = ""
)
