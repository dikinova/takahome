package com.takahome.server.p33download.service

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

class KeyedSerializerExecutor {
    /*

    // 存储每个 key 对应的 Mutex

     */
    private val mutexMap = ConcurrentHashMap<String, Mutex>()

    suspend fun <T> execute(key: String, block: suspend () -> T): T {
        // 获取或创建该 key 对应的 Mutex
        val mutex = mutexMap.getOrPut(key) { Mutex() }

        // 记录执行开始（可选，用于监控）
        val startTime = System.currentTimeMillis()
//        val executionId = counter.incrementAndGet()

//        println("[$executionId] Key: $key 开始执行，等待获取锁...")

        // 使用 Mutex 保证同一个 key 串行执行
        return mutex.withLock {
//            println("[$executionId] Key: $key 获得锁，开始执行业务逻辑")
//            val startTime = System.currentTimeMillis()
            try {
                block()
            } finally {
                val duration = System.currentTimeMillis() - startTime
//                println("[$executionId] Key: $key 执行完成，耗时: ${duration}ms")
            }

//            block()
        }
    }

    // 可选：清理不再使用的 Mutex
    fun cleanup(key: String) {
        mutexMap.remove(key)
    }
}