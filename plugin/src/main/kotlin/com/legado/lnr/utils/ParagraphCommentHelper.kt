package com.legado.lnr.utils

import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 段评助手 - 管理段落评论功能
 */
class ParagraphCommentHelper(private val context: Context) {

    private val mapper = ObjectMapper().apply {
        registerModule(KotlinModule.Builder().build())
    }

    private val _comments = MutableStateFlow<Map<Int, List<Comment>>>(emptyMap())
    val comments: StateFlow<Map<Int, List<Comment>>> = _comments

    private var webView: WebView? = null
    private var currentBookId: String = ""

    /**
     * 初始化 WebView 并注入段评脚本
     */
    fun initWebView(webView: WebView, bookId: String) {
        this.webView = webView
        this.currentBookId = bookId

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
        }

        // 添加 JavaScript 接口
        webView.addJavascriptInterface(CommentBridge(), "LNRBridge")

        // 设置 WebViewClient
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // 注入段评脚本
                injectCommentScript()
                // 加载已保存的评论
                loadSavedComments()
            }
        }
    }

    /**
     * 注入段评脚本
     */
    private fun injectCommentScript() {
        try {
            val script = context.assets.open("custom.js").bufferedReader().use { it.readText() }
            webView?.evaluateJavascript(script, null)
        } catch (e: Exception) {
            android.util.Log.e("ParagraphCommentHelper", "注入段评脚本失败: ${e.message}", e)
        }
    }

    /**
     * 加载已保存的评论
     */
    private fun loadSavedComments() {
        try {
            val prefs = context.getSharedPreferences("paragraph_comments", Context.MODE_PRIVATE)
            val savedJson = prefs.getString("comments_$currentBookId", null)

            if (savedJson != null) {
                val savedComments = mapper.readValue<Map<Int, List<Comment>>>(savedJson)
                _comments.value = savedComments

                // 注入到 WebView
                webView?.evaluateJavascript(
                    "window.setAllComments('$savedJson')",
                    null
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("ParagraphCommentHelper", "加载评论失败: ${e.message}", e)
        }
    }

    /**
     * 保存评论
     */
    private fun saveComments() {
        try {
            val prefs = context.getSharedPreferences("paragraph_comments", Context.MODE_PRIVATE)
            val json = mapper.writeValueAsString(_comments.value)
            prefs.edit().putString("comments_$currentBookId", json).apply()
        } catch (e: Exception) {
            android.util.Log.e("ParagraphCommentHelper", "保存评论失败: ${e.message}", e)
        }
    }

    /**
     * 添加评论
     */
    fun addComment(paragraphIndex: Int, comment: Comment) {
        val currentComments = _comments.value.toMutableMap()
        val paragraphComments = currentComments.getOrDefault(paragraphIndex, emptyList()).toMutableList()
        paragraphComments.add(comment)
        currentComments[paragraphIndex] = paragraphComments
        _comments.value = currentComments
        saveComments()
    }

    /**
     * 获取指定段落的评论
     */
    fun getComments(paragraphIndex: Int): List<Comment> {
        return _comments.value.getOrDefault(paragraphIndex, emptyList())
    }

    /**
     * 获取所有评论
     */
    fun getAllComments(): Map<Int, List<Comment>> {
        return _comments.value
    }

    /**
     * 清除所有评论
     */
    fun clearComments() {
        _comments.value = emptyMap()
        saveComments()
        webView?.evaluateJavascript("window.setAllComments('{}')", null)
    }

    /**
     * 清除指定段落的评论
     */
    fun clearComments(paragraphIndex: Int) {
        val currentComments = _comments.value.toMutableMap()
        currentComments.remove(paragraphIndex)
        _comments.value = currentComments
        saveComments()
    }

    /**
     * 释放资源
     */
    fun release() {
        webView?.removeJavascriptInterface("LNRBridge")
        webView = null
    }

    /**
     * JavaScript 桥接接口
     */
    inner class CommentBridge {
        @JavascriptInterface
        fun onCommentAdded(paragraphIndex: Int, commentJson: String) {
            try {
                val comment = mapper.readValue<Comment>(commentJson)
                addComment(paragraphIndex, comment)
            } catch (e: Exception) {
                android.util.Log.e("ParagraphCommentHelper", "处理评论失败: ${e.message}", e)
            }
        }

        @JavascriptInterface
        fun getComments(paragraphIndex: Int, callback: String) {
            val comments = getComments(paragraphIndex)
            val json = mapper.writeValueAsString(comments)
            webView?.evaluateJavascript(
                "javascript:$callback('$json')",
                null
            )
        }

        @JavascriptInterface
        fun getAllComments(): String {
            return mapper.writeValueAsString(_comments.value)
        }

        @JavascriptInterface
        fun log(message: String) {
            android.util.Log.d("ParagraphComment", message)
        }
    }

    /**
     * 评论数据类
     */
    data class Comment(
        val id: Long = System.currentTimeMillis(),
        val text: String = "",
        val author: String = "匿名",
        val time: Long = System.currentTimeMillis()
    )
}
