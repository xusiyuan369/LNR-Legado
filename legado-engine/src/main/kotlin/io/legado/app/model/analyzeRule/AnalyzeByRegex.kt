package io.legado.app.model.analyzeRule

import java.util.regex.Pattern

/**
 * 正则解析器 - 从 Legado 移植
 */
object AnalyzeByRegex {

    /**
     * 获取单个匹配结果
     */
    fun getElement(res: String, regs: Array<String>, index: Int = 0): List<String>? {
        if (regs.isEmpty()) return null

        for (reg in regs) {
            if (reg.isEmpty()) continue
            try {
                val pattern = Pattern.compile(reg, Pattern.MULTILINE or Pattern.DOTALL)
                val matcher = pattern.matcher(res)
                if (matcher.find()) {
                    val result = mutableListOf<String>()
                    val groupCount = matcher.groupCount()
                    if (index in 0..groupCount) {
                        for (i in index..groupCount) {
                            result.add(matcher.group(i) ?: "")
                        }
                        return result
                    }
                }
            } catch (e: Exception) {
                // 忽略无效正则
            }
        }
        return null
    }

    /**
     * 获取所有匹配结果
     */
    fun getElements(res: String, regs: Array<String>, index: Int = 0): List<List<String>> {
        if (regs.isEmpty()) return emptyList()

        val result = mutableListOf<List<String>>()
        for (reg in regs) {
            if (reg.isEmpty()) continue
            try {
                val pattern = Pattern.compile(reg, Pattern.MULTILINE or Pattern.DOTALL)
                val matcher = pattern.matcher(res)
                while (matcher.find()) {
                    val row = mutableListOf<String>()
                    val groupCount = matcher.groupCount()
                    if (index in 0..groupCount) {
                        for (i in index..groupCount) {
                            row.add(matcher.group(i) ?: "")
                        }
                        result.add(row)
                    }
                }
            } catch (e: Exception) {
                // 忽略无效正则
            }
        }
        return result
    }
}
