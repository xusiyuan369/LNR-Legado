package com.script.rhino

import org.mozilla.javascript.Context
import org.mozilla.javascript.NativeJavaClass
import org.mozilla.javascript.Scriptable

/**
 * 受保护的 NativeJavaClass - 从 Legado 移植
 */
class ProtectedNativeJavaClass : NativeJavaClass() {

    override fun get(name: String, start: Scriptable): Any {
        // 拦截危险类的访问
        if (name in DANGEROUS_MEMBERS) {
            throw SecurityException("Access to '$name' is restricted")
        }
        return super.get(name, start)
    }

    companion object {
        private val DANGEROUS_MEMBERS = setOf(
            "forName",
            "getClassLoader",
            "getRuntime",
            "exec",
            "newInstance"
        )
    }
}
