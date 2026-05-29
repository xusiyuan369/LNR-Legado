package com.legado.lnr.utils

import android.util.Log

/**
 * 日志工具类
 */
object Logger {

    private const val TAG = "LNR-Legado"
    private var isDebug = true

    /**
     * 设置调试模式
     */
    fun setDebug(debug: Boolean) {
        isDebug = debug
    }

    /**
     * 调试日志
     */
    fun d(message: String, tag: String = TAG) {
        if (isDebug) {
            Log.d(tag, message)
        }
    }

    /**
     * 信息日志
     */
    fun i(message: String, tag: String = TAG) {
        Log.i(tag, message)
    }

    /**
     * 警告日志
     */
    fun w(message: String, tag: String = TAG) {
        Log.w(tag, message)
    }

    /**
     * 错误日志
     */
    fun e(message: String, throwable: Throwable? = null, tag: String = TAG) {
        if (throwable != null) {
            Log.e(tag, message, throwable)
        } else {
            Log.e(tag, message)
        }
    }

    /**
     * 错误日志（带异常）
     */
    fun e(throwable: Throwable, tag: String = TAG) {
        Log.e(tag, throwable.message ?: "Unknown error", throwable)
    }

    /**
     * 格式化日志
     */
    fun f(message: String, vararg args: Any?, tag: String = TAG) {
        if (isDebug) {
            try {
                val formatted = String.format(message, *args)
                Log.d(tag, formatted)
            } catch (e: Exception) {
                Log.d(tag, message)
            }
        }
    }
}

/**
 * 错误处理工具类
 */
object ErrorHandler {

    /**
     * 处理异常并返回用户友好的错误信息
     */
    fun handleError(throwable: Throwable): String {
        return when (throwable) {
            is java.net.UnknownHostException -> "网络连接失败，请检查网络设置"
            is java.net.SocketTimeoutException -> "网络请求超时，请稍后重试"
            is java.net.ConnectException -> "无法连接到服务器，请检查网络设置"
            is javax.net.ssl.SSLException -> "SSL 证书验证失败"
            is java.io.IOException -> "IO 错误: ${throwable.message}"
            is com.fasterxml.jackson.databind.JsonMappingException -> "JSON 解析错误: ${throwable.message}"
            is com.fasterxml.jackson.databind.exc.MismatchedInputException -> "数据格式错误: ${throwable.message}"
            is IllegalArgumentException -> "参数错误: ${throwable.message}"
            is SecurityException -> "安全错误: ${throwable.message}"
            is UnsupportedOperationException -> "不支持的操作: ${throwable.message}"
            else -> "未知错误: ${throwable.message}"
        }
    }

    /**
     * 包装异常处理
     */
    fun <T> safeExecute(
        defaultValue: T,
        onError: ((String) -> Unit)? = null,
        block: () -> T
    ): T {
        return try {
            block()
        } catch (e: Exception) {
            val errorMessage = handleError(e)
            Logger.e(errorMessage, e)
            onError?.invoke(errorMessage)
            defaultValue
        }
    }

    /**
     * 包装挂起函数异常处理
     */
    suspend fun <T> safeExecuteAsync(
        defaultValue: T,
        onError: ((String) -> Unit)? = null,
        block: suspend () -> T
    ): T {
        return try {
            block()
        } catch (e: Exception) {
            val errorMessage = handleError(e)
            Logger.e(errorMessage, e)
            onError?.invoke(errorMessage)
            defaultValue
        }
    }

    /**
     * 检查网络连接
     */
    fun isNetworkError(throwable: Throwable): Boolean {
        return when (throwable) {
            is java.net.UnknownHostException,
            is java.net.SocketTimeoutException,
            is java.net.ConnectException -> true
            else -> false
        }
    }

    /**
     * 检查解析错误
     */
    fun isParseError(throwable: Throwable): Boolean {
        return when (throwable) {
            is com.fasterxml.jackson.databind.JsonMappingException,
            is com.fasterxml.jackson.databind.exc.MismatchedInputException,
            is com.fasterxml.jackson.core.JsonParseException -> true
            else -> false
        }
    }

    /**
     * 获取重试建议
     */
    fun getRetryAdvice(throwable: Throwable): String {
        return when {
            isNetworkError(throwable) -> "请检查网络连接后重试"
            isParseError(throwable) -> "数据格式错误，请检查书源配置"
            throwable is SecurityException -> "权限不足，请检查应用权限"
            else -> "请稍后重试"
        }
    }
}
