package io.legado.app.model.analyzeRule

import com.script.rhino.RhinoClassShutter
import org.mozilla.javascript.Context
import org.mozilla.javascript.Scriptable
import org.mozilla.javascript.ScriptableObject
import org.mozilla.javascript.WrapFactory

/**
 * Rhino JS 引擎助手
 */
class RhinoHelper(private val bookSource: BookSource? = null) {
    private var cx: Context? = null
    private var scope: Scriptable? = null

    init {
        initEngine()
    }

    companion object {
        @Volatile
        private var sharedHelper: RhinoHelper? = null

        /**
         * 执行 JS（使用共享实例，线程不安全，仅用于简单场景）
         * 多线程或带状态的 JS 应自行 new RhinoHelper()
         */
        @Synchronized
        fun evalJS(js: String, content: String? = null): String? {
            val helper = sharedHelper ?: RhinoHelper().also { sharedHelper = it }
            return helper.eval(js, content)
        }
    }

    private fun initEngine() {
        cx = Context.enter().apply {
            optimizationLevel = -1
            languageVersion = Context.VERSION_ES6
            wrapFactory = object : WrapFactory() {
                override fun wrapAsType(
                    cx: Context?,
                    scope: Scriptable?,
                    obj: Any?,
                    staticType: Class<*>?
                ): Any? {
                    return obj
                }
            }
            classShutter = RhinoClassShutter
        }

        scope = cx!!.initSafeStandardObjects(null, true).apply {
            // 注入基础工具
            putConst("java", this, Context.javaToJS(System::class.java, this))
            putConst("cookie", this, Context.javaToJS(CookieStore(), this))
            putConst("cache", this, Context.javaToJS(CacheStore(), this))

            // 注入 bookSource 信息
            bookSource?.let { source ->
                putConst("source", this, Context.javaToJS(source, this))
                putConst("baseUrl", this, Context.javaToJS(source.sourceUrl, this))
            }
        }
    }

    /**
     * 执行 JavaScript
     */
    fun eval(js: String, content: String? = null): String? {
        return try {
            content?.let {
                scope?.put("content", scope, Context.javaToJS(it, scope))
                scope?.put("result", scope, Context.javaToJS(it, scope))
            }

            val result = cx?.evaluateString(scope, js, "js", 1, null)
            result?.toString()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 执行 JavaScript 并返回对象
     */
    fun evalObject(js: String, content: String? = null): Any? {
        return try {
            content?.let {
                scope?.put("content", scope, Context.javaToJS(it, scope))
                scope?.put("result", scope, Context.javaToJS(it, scope))
            }

            cx?.evaluateString(scope, js, "js", 1, null)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 调用 JavaScript 函数
     */
    fun callFunction(functionName: String, vararg args: Any?): Any? {
        return try {
            val fn = scope?.get(functionName, scope) as? org.mozilla.javascript.Function ?: return null
            val wrappedArgs = args.map { Context.javaToJS(it, scope) }.toTypedArray()
            fn.call(cx, scope, scope, wrappedArgs)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 设置变量
     */
    fun put(key: String, value: Any?) {
        scope?.put(key, scope, Context.javaToJS(value, scope))
    }

    /**
     * 关闭引擎
     */
    fun close() {
        try {
            Context.exit()
        } catch (e: Exception) {
            // 忽略
        }
        cx = null
        scope = null
    }

    /**
     * Cookie 存储
     */
    class CookieStore {
        private val cookies = mutableMapOf<String, String>()

        fun get(key: String): String = cookies[key] ?: ""
        fun set(key: String, value: String) {
            cookies[key] = value
        }
        fun remove(key: String) {
            cookies.remove(key)
        }
        fun clear() {
            cookies.clear()
        }
    }

    /**
     * 缓存存储
     */
    class CacheStore {
        private val cache = mutableMapOf<String, String>()

        fun get(key: String): String = cache[key] ?: ""
        fun set(key: String, value: String) {
            cache[key] = value
        }
        fun remove(key: String) {
            cache.remove(key)
        }
        fun clear() {
            cache.clear()
        }
    }
}

/**
 * 书源接口
 */
interface BookSource {
    val sourceUrl: String
    val sourceName: String
    val sourceGroup: String
    val sourceOrder: Int
    val enabled: Boolean
    val loginUrl: String
    val loginUi: String
    val loginCheckJs: String
    val bookSourceComment: String
    val lastUpdateTime: Long
    val customOrder: Int
    val enabledExplore: Boolean
    val header: String
    val searchUrl: String
    val exploreUrl: String
    val bookUrlPattern: String
    val bookInfoRule: BookInfoRule
    val tocRule: TocRule
    val contentRule: ContentRule
    val ruleSearch: SearchRule
    val ruleExplore: ExploreRule
}

data class BookInfoRule(
    val init: String = "",
    val name: String = "",
    val author: String = "",
    val coverUrl: String = "",
    val intro: String = "",
    val kind: String = "",
    val lastChapter: String = "",
    val updateTime: String = "",
    val wordCount: String = "",
    val tocUrl: String = ""
)

data class TocRule(
    val init: String = "",
    val list: String = "",
    val name: String = "",
    val coverUrl: String = "",
    val wordCount: String = "",
    val updateTime: String = ""
)

data class ContentRule(
    val content: String = "",
    val title: String = "",
    val replaceRegex: String = "",
    val imageStyle: String = ""
)

data class SearchRule(
    val bookList: String = "",
    val name: String = "",
    val author: String = "",
    val coverUrl: String = "",
    val intro: String = "",
    val kind: String = "",
    val lastChapter: String = "",
    val wordCount: String = ""
)

data class ExploreRule(
    val bookList: String = "",
    val name: String = "",
    val author: String = "",
    val coverUrl: String = "",
    val intro: String = "",
    val kind: String = "",
    val lastChapter: String = "",
    val wordCount: String = ""
)
