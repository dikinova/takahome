package com.takahome.server.jcommon.memory

import com.dkn.common.acommon.SysBaseIfc
import com.dkn.common.acommon.log_debug
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.build_atsys_demo_jvm
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p33download.jobs.inSeconds
import kotlinx.coroutines.*
import java.io.StringWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

data class JvmMemory(
    val maxMemory: Long,      // JVM能分配的最大堆内存
    val capMemory: Long,      // JVM当前分配的堆内存总量
    val usedMemory: Long      // 实际已使用内存
) {
    fun toSimplestr(): String {
        return "JvmMemory(used=${formatBytes(usedMemory)}, cap=${formatBytes(capMemory)}, max=${formatBytes(maxMemory)})"
    }

    private fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> String.format("%.2f MB", bytes / 1024.0 / 1024.0)
            else -> String.format("%.2f GB", bytes / 1024.0 / 1024.0 / 1024.0)
        }
    }
}

class JvmMemoryMonitor {
    // 全局记录运行期间最大的usedMemory数值
    val globalMaxUsedMemory = AtomicLong(0)

    // 5分钟期间的内存数据存储
    private val fiveMinuteMemoryData = mutableListOf<Long>()
    private var lastReportTime = System.currentTimeMillis()

    // 监控协程的Job
    private var monitorJob: Job? = null

    // 格式化器
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    /**
     * 获取JVM内存信息
     */
    fun jvmMemoryInfo(verbose: Boolean = false): JvmMemory {
        val runtime = Runtime.getRuntime()
        val totalMemory = runtime.totalMemory() // JVM当前分配的堆内存总量（字节）
        val freeMemory = runtime.freeMemory() // JVM中未使用的内存（字节）
        val maxMemory = runtime.maxMemory() // JVM能分配的最大堆内存（字节）

        val usedMemory = totalMemory - freeMemory // 实际已使用内存

        if (verbose) {
            System.out.printf(
                "[%s] Total Memory: %.2f MB%n",
                LocalDateTime.now().format(dateFormatter), totalMemory / 1024.0 / 1024.0
            )
            System.out.printf(
                "[%s] Used Memory: %.2f MB%n",
                LocalDateTime.now().format(dateFormatter), usedMemory / 1024.0 / 1024.0
            )
            System.out.printf(
                "[%s] Max Memory: %.2f MB%n",
                LocalDateTime.now().format(dateFormatter), maxMemory / 1024.0 / 1024.0
            )
        }

        val result = JvmMemory(maxMemory = maxMemory, capMemory = totalMemory, usedMemory = usedMemory)

        // 更新全局最大值
        val setmax = updateGlobalMax(usedMemory)
        if (setmax) {
            appLogger.debug("step92362 use max memory:${usedMemory.WTS_}")
        }


        if (verbose) {
            println("[${LocalDateTime.now().format(dateFormatter)}] ${result.toSimplestr()}")
        }
        return result
    }

    /**
     * 更新全局最大usedMemory
     */
    private fun updateGlobalMax(currentUsed: Long): Boolean {
        while (true) {
            val currentMax = globalMaxUsedMemory.get()
            if (currentUsed <= currentMax) return false
            if (globalMaxUsedMemory.compareAndSet(currentMax, currentUsed)) return true
        }
    }

    /**
     * 获取全局最大usedMemory
     */
    fun getGlobalMaxUsedMemory(): Long = globalMaxUsedMemory.get()

    /**
     * 获取格式化的全局最大usedMemory
     */
    fun getFormattedGlobalMax(): String {
        val maxBytes = globalMaxUsedMemory.get()
        return when {
            maxBytes < 1024 -> "$maxBytes B"
            maxBytes < 1024 * 1024 -> "${maxBytes / 1024} KB"
            maxBytes < 1024 * 1024 * 1024 -> String.format("%.2f MB", maxBytes / 1024.0 / 1024.0)
            else -> String.format("%.2f GB", maxBytes / 1024.0 / 1024.0 / 1024.0)
        }
    }

    /**
     * 上报5分钟期间的内存占用统计
     */
    private fun reportFiveMinuteStats() {
        if (fiveMinuteMemoryData.isEmpty()) return

        val maxInPeriod = fiveMinuteMemoryData.maxOrNull() ?: 0L
        val avgInPeriod = fiveMinuteMemoryData.average()
        val minInPeriod = fiveMinuteMemoryData.minOrNull() ?: 0L

        val currentTime = LocalDateTime.now().format(dateFormatter)

//        println("=" .repeat(60))
        val sw = StringWriter()
        fun println(s: String) = sw.write(s + "\n")
        println("step25554\n===== 内存统计报告 =====")
        println("采样点数: ${fiveMinuteMemoryData.size}")
        println("minMemory 最小内存: ${formatBytes(minInPeriod)}")
        println("avgMemory 平均内存: ${formatBytes(avgInPeriod.toLong())}")
        println("maxMemory 最大内存: ${formatBytes(maxInPeriod)} ⬅️ 期间峰值")
        println("topMemory 历史峰值: ${getFormattedGlobalMax()} (运行期间最大值)")
//        println("=" .repeat(60))

        log_debug(sw.toString())

        // 清空当前周期的数据
        fiveMinuteMemoryData.clear()
    }

    /**
     * 启动内存监控
     * @param scope 协程作用域
     * @param collectIntervalSeconds 采集间隔（秒），默认1秒
     * @param reportIntervalSeconds 上报间隔（分钟），默认5分钟
     * @param verbose 是否详细输出每次采集信息
     */
    fun startMonitoring(
        scope: CoroutineScope,
        collectIntervalSeconds: Long = 1,
        reportIntervalSeconds: Long = 5 * 60,
        verbose: Boolean = false
    ) {
        monitorJob = scope.launch {
            val collectIntervalMs = collectIntervalSeconds * 1000
            val reportIntervalMs = reportIntervalSeconds * 1000

            println("内存监控已启动:")
            println("  - 采集间隔: ${collectIntervalSeconds}秒")
            println("  - 上报间隔: ${reportIntervalSeconds}secs")
            println("  - 详细输出: ${if (verbose) "开启" else "关闭"}")
            println()

            while (isActive) {
                val startTime = System.currentTimeMillis()

                // 采集内存信息
                val memory = jvmMemoryInfo(verbose)

                // 添加到5分钟统计数据中
                synchronized(fiveMinuteMemoryData) {
                    fiveMinuteMemoryData.add(memory.usedMemory)
                }

                // 检查是否需要上报5分钟统计
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastReportTime >= reportIntervalMs) {
                    synchronized(fiveMinuteMemoryData) {
                        reportFiveMinuteStats()
                    }
                    lastReportTime = currentTime
                }

                // 计算下一次采集需要等待的时间
                val elapsed = System.currentTimeMillis() - startTime
                val waitTime = collectIntervalMs - elapsed
                if (waitTime > 0) {
                    delay(waitTime)
                }
            }
        }
    }

    /**
     * 停止监控
     */
    fun stopMonitoring() {
        monitorJob?.cancel()
        println("内存监控已停止")
    }

    /**
     * 立即生成一份当前统计报告
     */
    fun generateImmediateReport() {
        val currentMemory = jvmMemoryInfo(false)
        val globalMax = getGlobalMaxUsedMemory()

        println()
        println("=".repeat(60))
        println("当前内存快照报告")
        println("-".repeat(60))
        println("当前已使用: ${formatBytes(currentMemory.usedMemory)}")
        println("当前已分配: ${formatBytes(currentMemory.capMemory)}")
        println("最大可用: ${formatBytes(currentMemory.maxMemory)}")
        println("使用率: ${String.format("%.2f", currentMemory.usedMemory * 100.0 / currentMemory.maxMemory)}%")
        println("-".repeat(60))
        println("运行期间峰值: ${formatBytes(globalMax)}")

        synchronized(fiveMinuteMemoryData) {
            if (fiveMinuteMemoryData.isNotEmpty()) {
                val currentPeriodMax = fiveMinuteMemoryData.maxOrNull() ?: 0L
                println("本周期峰值(未满5分钟): ${formatBytes(currentPeriodMax)}")
            }
        }
        println("=".repeat(60))
        println()
    }

    private fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> String.format("%.2f MB", bytes / 1024.0 / 1024.0)
            else -> String.format("%.2f GB", bytes / 1024.0 / 1024.0 / 1024.0)
        }
    }
}


fun f_auto_force_FULLGC(delay: Duration = 3.seconds) {
    /*

可以。如果你的目的是测试/测量 Java 应用的 live heap，可以每 3 秒请求一次 GC。但要注意：System.gc() 是“请求”，不是无条件保证执行 Full GC。

-XX:+UseG1GC
-XX:-ExplicitGCInvokesConcurrent


     */
    val scheduler = Executors.newSingleThreadScheduledExecutor()

    scheduler.scheduleWithFixedDelay(
        {
            AT2.recordCnt(TakaServerLogEvent.v1072_InvokeFullGC)
            System.gc()
        },
        delay.inSeconds,
        delay.inSeconds,
        TimeUnit.SECONDS
    )
}


// 使用示例
fun main() = runBlocking {
    SysBaseIfc.curr = SysBaseIfc.build_atsys_demo_jvm()

    // 模拟一些内存使用
    val memoryHogs = mutableListOf<ByteArray>()

    // 启动一个协程模拟内存波动
    val memorySimulator = launch {
        while (isActive) {
            // 模拟内存使用波动
            if (memoryHogs.size < 100) {
                // 每隔一段时间分配一些内存
                memoryHogs.add(ByteArray(1024 * 1024)) // 分配1MB
                println("分配内存，当前列表大小: ${memoryHogs.size}")
            } else {
                // 释放一些内存
                if (memoryHogs.isNotEmpty()) {
                    memoryHogs.removeAt(0)
                    println("释放内存，当前列表大小: ${memoryHogs.size}")
                }
            }
            delay(2000) // 每2秒变化一次
        }
    }


    val monitor = JvmMemoryMonitor()

    // 启动监控
    monitor.startMonitoring(
        scope = this,
        collectIntervalSeconds = 1,  // 每秒采集一次
        reportIntervalSeconds = 5 * 60,   // 每5分钟报告一次
        verbose = false              // 不详细输出每次采集（减少日志）
    )

    // 等待30秒后生成一份即时报告
    delay(30000)
    monitor.generateImmediateReport()

    // 继续运行一段时间观察自动报告
    delay(180000) // 运行3分钟，观察5分钟报告

    // 停止监控
    monitor.stopMonitoring()

    // 取消模拟器
    memorySimulator.cancel()
}