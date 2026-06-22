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
     * 支持三种格式：
     * 1. JSON 数组: [{"title":"推荐","url":"..."},...]
     * 2. 换行格式: 分类名::url\n分类名2::url2
     * 3. 单个 URL
     */
    val exploreUrlList: List<Pair<String, String>>
        get() {
            if (exploreUrl.isBlank()) return emptyList()
            val raw = exploreUrl.trim()

            // 1. 尝试 JSON 数组
            if (raw.startsWith("[")) {
                return try {
                    val mapper = com.fasterxml.jackson.databind.ObjectMapper()
                    val typeRef = object : com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Any>>>() {}
                    val list = mapper.readValue<List<Map<String, Any>>>(raw, typeRef)
                    list.mapNotNull { map ->
                        val name = map["title"]?.toString() ?: map["name"]?.toString() ?: ""
                        val url = map["url"]?.toString() ?: ""
                        if (url.isNotBlank()) Pair(name, url) else null
                    }
                } catch (e: Exception) {
                    emptyList()
                }
            }

            // 2. 尝试换行格式: name::url
            if (raw.contains("::") || raw.contains("\n")) {
                return raw.split("\n")
                    .mapNotNull { line ->
                        val trimmed = line.trim()
                        if (trimmed.isBlank()) return@mapNotNull null
                        val parts = trimmed.split("::", limit = 2)
                        if (parts.size == 2) {
                            Pair(parts[0].trim(), parts[1].trim())
                        } else {
                            // 单行 URL，无分类名
                            if (trimmed.startsWith("http")) Pair("发现", trimmed) else null
                        }
                    }
            }

            // 3. 单个 URL
            return listOf(Pair("发现", raw))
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
    @JsonProperty("content") val content: String = "",
    @JsonProperty("coverUrl") val coverUrl: String = "",
    @JsonProperty("wordCount") val wordCount: String = "",
    @JsonProperty("updateTime") val updateTime: String = "",
    @JsonProperty("nextUrl") val nextUrl: String = ""
)

/**
 * 正文规则
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class RuleContent(
    @JsonProperty("content") val content: String = "",
    @JsonProperty("title") val title: String = "",
    @JsonProperty("replaceRegex") val replaceRegex: String = "",
    @JsonProperty("imageStyle") val imageStyle: String = "",
    @JsonProperty("nextContentUrl") val nextContentUrl: String = "",
    @JsonProperty("sourceRegex") val sourceRegex: String = "",
    @JsonProperty("webJs") val webJs: String = ""
)
