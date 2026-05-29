package com.script.rhino

/**
 * 类名匹配器 - 从 Legado 移植
 */
class ClassNameMatcher(private val maxSize: Int = 100) {
    private val cache = object : LinkedHashMap<String, Boolean>(maxSize, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Boolean>?): Boolean {
            return size > maxSize
        }
    }

    /**
     * 检查类名是否匹配规则
     */
    fun match(className: String, pattern: String): Boolean {
        val key = "$className:$pattern"
        cache[key]?.let { return it }

        val result = doMatch(className, pattern)
        cache[key] = result
        return result
    }

    private fun doMatch(className: String, pattern: String): Boolean {
        if (pattern == "*") return true
        if (pattern.endsWith(".*")) {
            return className.startsWith(pattern.substring(0, pattern.length - 1))
        }
        if (pattern.endsWith(".**")) {
            val prefix = pattern.substring(0, pattern.length - 2)
            return className.startsWith(prefix)
        }
        return className == pattern
    }

    fun clear() {
        cache.clear()
    }
}
