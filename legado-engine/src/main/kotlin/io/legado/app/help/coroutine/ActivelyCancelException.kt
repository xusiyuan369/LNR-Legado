package io.legado.app.help.coroutine

/**
 * 主动取消异常
 */
class ActivelyCancelException : CancellationException("Actively cancelled")
