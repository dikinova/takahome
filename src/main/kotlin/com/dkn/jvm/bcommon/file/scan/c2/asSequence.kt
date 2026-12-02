package com.dkn.jvm.bcommon.file.scan.c2// FlowExtensions.kt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 将 Flow 转换为 Sequence，保持流式特性
 * @param bufferSize 缓冲区大小，默认使用 Channel.BUFFERED
 * @param timeoutMs 轮询超时时间（毫秒）
 */
fun <T> Flow<T>.asSequence(
    bufferSize: Int = Channel.BUFFERED,
    timeoutMs: Long = 50
): Sequence<T> = sequence {
    val channel = Channel<T>(bufferSize)
    val scope = CoroutineScope(Dispatchers.IO)
    val done = AtomicBoolean(false)

    val job = scope.launch {
        try {
            collect { value ->
                channel.send(value)
            }
        } finally {
            done.set(true)
            channel.close()
        }
    }

    while (true) {
        val value = if (done.get() && channel.isEmpty) {
            null
        } else {
            runBlocking { channel.receiveCatching().getOrNull() }
        }

        if (value != null) {
            yield(value)
        } else if (done.get() && channel.isEmpty) {
            break
        } else if (!done.get()) {
            Thread.sleep(timeoutMs)  // 避免忙等待
        }
    }

    runBlocking { job.join() }
}

