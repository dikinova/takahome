package com.dkn.jvm.ccommon.etc

sealed interface StringResult<out T> {

    data class Ok<T>(
        val value: T
    ) : StringResult<T>

    data class Err(
        val message: String
    ) : StringResult<Nothing>

    /**
     * 成功时转换 value。
     * 失败时原样传递 Err。
     */
    fun <R> map(
        transform: (T) -> R
    ): StringResult<R> =
        when (this) {
            is Ok -> Ok(transform(value))
            is Err -> this
        }

    /**
     * 成功时执行可能返回 StringResult 的操作。
     * 失败时原样传递 Err。
     */
    fun <R> flatMap(
        transform: (T) -> StringResult<R>
    ): StringResult<R> =
        when (this) {
            is Ok -> transform(value)
            is Err -> this
        }

    /**
     * 成功时返回 value。
     * 失败时调用 onError，并返回默认值。
     */
    fun getOrElse(
        onError: (String) -> @UnsafeVariance T
    ): T =
        when (this) {
            is Ok -> value
            is Err -> onError(message)
        }

    /**
     * 成功时执行 action。
     */
    fun onSuccess(
        action: (T) -> Unit
    ): StringResult<T> {
        if (this is Ok) {
            action(value)
        }
        return this
    }

    /**
     * 失败时执行 action。
     */
    fun onError(
        action: (String) -> Unit
    ): StringResult<T> {
        if (this is Err) {
            action(message)
        }
        return this
    }
}