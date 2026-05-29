package com.script.rhino

import org.mozilla.javascript.ClassShutter
import org.mozilla.javascript.Scriptable

/**
 * Rhino JS 安全沙箱 - 从 Legado 移植
 */
object RhinoClassShutter : ClassShutter {

    /**
     * 可见的包前缀白名单
     */
    private val allowedPackages = setOf(
        "java.lang.",
        "java.util.",
        "java.math.",
        "java.text.",
        "java.io.StringReader",
        "java.io.StringWriter",
        "java.net.URL",
        "java.net.URLDecoder",
        "java.net.URLEncoder",
        "org.jsoup.",
        "com.jayway.jsonpath.",
        "io.legado.app."
    )

    /**
     * 可见的类白名单
     */
    private val allowedClasses = setOf(
        "java.lang.String",
        "java.lang.Integer",
        "java.lang.Long",
        "java.lang.Double",
        "java.lang.Float",
        "java.lang.Boolean",
        "java.lang.Math",
        "java.lang.Number",
        "java.lang.StringBuilder",
        "java.lang.StringBuffer",
        "java.util.ArrayList",
        "java.util.HashMap",
        "java.util.LinkedList",
        "java.util.LinkedHashMap",
        "java.util.regex.Pattern",
        "java.util.regex.Matcher",
        "java.text.SimpleDateFormat",
        "java.text.DecimalFormat",
        "java.math.BigDecimal",
        "java.math.BigInteger",
        "java.net.URL",
        "java.net.URLDecoder",
        "java.net.URLEncoder"
    )

    /**
     * 受保护的类黑名单
     */
    private val blockedClasses = setOf(
        "java.lang.Runtime",
        "java.lang.ProcessBuilder",
        "java.lang.System",
        "java.lang.Thread",
        "java.lang.ClassLoader",
        "java.lang.reflect.",
        "java.io.File",
        "java.io.FileInputStream",
        "java.io.FileOutputStream",
        "java.io.FileWriter",
        "java.io.FileReader",
        "java.net.ServerSocket",
        "java.net.Socket",
        "java.sql.",
        "javax.",
        "android.",
        "androidx.",
        "dalvik.",
        "com.android.",
        "io.legado.app.data.",
        "io.legado.app.ui."
    )

    override fun visibleToScripts(fullClassName: String): Boolean {
        // 检查黑名单
        if (blockedClasses.any { fullClassName.startsWith(it) }) {
            return false
        }

        // 检查白名单
        if (allowedClasses.contains(fullClassName)) {
            return true
        }

        // 检查包前缀
        if (allowedPackages.any { fullClassName.startsWith(it) }) {
            return true
        }

        return false
    }

    fun visibleToScripts(obj: Any): Boolean {
        return visibleToScripts(obj.javaClass.name)
    }

    fun visibleToScripts(clazz: Class<*>): Boolean {
        return visibleToScripts(clazz.name)
    }

    fun wrapJavaClass(scope: Scriptable, javaClass: Class<*>): Scriptable {
        return org.mozilla.javascript.NativeJavaClass(scope, javaClass)
    }
}
