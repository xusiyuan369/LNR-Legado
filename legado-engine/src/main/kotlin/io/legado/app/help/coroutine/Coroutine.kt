package io.legado.app.help.coroutine

import kotlinx.coroutines.*

/**
 * 链式协程 - 从 Legado 移植
 */
class Coroutine<T>(
    private val scope: CoroutineScope,
    private val context: CoroutineContext = Dispatchers.IO,
    private val startOption: CoroutineStart = CoroutineStart.DEFAULT,
    private val executeContext: CoroutineContext = Dispatchers.Main,
    private val block: suspend CoroutineScope.() -> T
) {
    private var job: Job? = null
    private var onStart: (suspend () -> Unit)? = null
    private var onSuccess: (suspend (T) -> Unit)? = null
    private var onError: (suspend (Throwable) -> Unit)? = null
    private var onFinally: (suspend () -> Unit)? = null
    private var onCancel: (suspend () -> Unit)? = null
    private var timeoutMillis: Long = 0L
    private var errorReturn: T? = null
    private var hasErrorReturn = false

    companion object {
        fun <T> async(
            scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            context: CoroutineContext = Dispatchers.IO,
            block: suspend CoroutineScope.() -> T
        ): Coroutine<T> {
            return Coroutine(scope, context, block = block)
        }
    }

    fun timeout(timeMillis: Long): Coroutine<T> {
        this.timeoutMillis = timeMillis
        return this
    }

    fun onErrorReturn(value: T?): Coroutine<T> {
        this.errorReturn = value
        this.hasErrorReturn = true
        return this
    }

    fun onStart(context: CoroutineContext? = null, block: suspend () -> Unit): Coroutine<T> {
        this.onStart = block
        return this
    }

    fun onSuccess(context: CoroutineContext? = null, block: suspend (T) -> Unit): Coroutine<T> {
        this.onSuccess = block
        return this
    }

    fun onError(context: CoroutineContext? = null, block: suspend (Throwable) -> Unit): Coroutine<T> {
        this.onError = block
        return this
    }

    fun onFinally(context: CoroutineContext? = null, block: suspend () -> Unit): Coroutine<T> {
        this.onFinally = block
        return this
    }

    fun onCancel(context: CoroutineContext? = null, block: suspend () -> Unit): Coroutine<T> {
        this.onCancel = block
        return this
    }

    fun cancel(cause: ActivelyCancelException = ActivelyCancelException()) {
        job?.cancel(cause)
    }

    fun start(): Coroutine<T> {
        job = scope.launch(context, startOption) {
            try {
                onStart?.invoke()
                val result = withContext(this@Coroutine.context) {
                    if (timeoutMillis > 0) {
                        withTimeout(timeoutMillis) { block() }
                    } else {
                        block()
                    }
                }
                withContext(executeContext) {
                    onSuccess?.invoke(result)
                }
            } catch (e: ActivelyCancelException) {
                withContext(executeContext) {
                    onCancel?.invoke()
                }
            } catch (e: CancellationException) {
                withContext(executeContext) {
                    onCancel?.invoke()
                }
            } catch (e: Throwable) {
                withContext(executeContext) {
                    if (hasErrorReturn) {
                        @Suppress("UNCHECKED_CAST")
                        onSuccess?.invoke(errorReturn as T)
                    } else {
                        onError?.invoke(e)
                    }
                }
            } finally {
                withContext(executeContext) {
                    onFinally?.invoke()
                }
            }
        }
        return this
    }
}
