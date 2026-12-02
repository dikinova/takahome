package com.takahome.server.jcommon

import com.dkn.jvm.bcommon.appLogger
import java.io.File
import java.util.*
import java.util.concurrent.*
import kotlin.concurrent.thread

class MyGlobalExceptionHandler : Thread.UncaughtExceptionHandler {
    //    private val logger = Logger.getLogger("GlobalExceptionHandler")
    private val logger get() = appLogger

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        // 记录到日志
        logger.error("Uncaught exception in thread: ${thread.name}",throwable)
//        logger.error(null, throwable)

        // 打印到控制台
        System.err.println("=".repeat(80))
        System.err.println("UNCAUGHT EXCEPTION in thread: ${thread.name}")
        System.err.println("Thread ID: ${thread.id}")
        System.err.println("Thread State: ${thread.state}")
        System.err.println("Exception Type: ${throwable.javaClass.name}")
        System.err.println("Exception Message: ${throwable.message}")
        System.err.println("Stack Trace:")
        throwable.printStackTrace(System.err)

        // 打印完整异常链
        var current = throwable.cause
        var level = 1
        while (current != null) {
            System.err.println("\nCaused by (level $level):")
            current.printStackTrace(System.err)
            current = current.cause
            level++
        }
        System.err.println("=".repeat(80))

        if (false) {
            // 可选：将异常写入文件
            try {
                val errorFile = File("error_log_${System.currentTimeMillis()}.txt")
                errorFile.writeText(buildString {
                    appendLine("Time: ${Date()}")
                    appendLine("Thread: ${thread.name}")
                    appendLine("Exception: ${throwable.javaClass.name}")
                    appendLine("Message: ${throwable.message}")
                    appendLine("Stack trace:")
                    append(throwable.stackTraceToString())
                })
            } catch (e: Exception) {
                logger.error("err19637 Failed to write error file: ${e.message}")
            }
        }
    }
}

// 配置应用
fun configureThreadExceptionHandling() {
    /*
Thread.setDefaultUncaughtExceptionHandler 是Java中一个全局的“最后一公里”异常处理机制。
它的核心作用是：为整个JVM中所有未被任何线程内try-catch捕获的异常，提供一个统一的、兜底的处理入口。


     */
    // 1. 设置全局默认处理器
    Thread.setDefaultUncaughtExceptionHandler(MyGlobalExceptionHandler())

    // 2. 为现有线程组设置处理器
//    Thread.currentThread().threadGroup?.uncaughtExceptionHandler = GlobalExceptionHandler()

    // 3. 为系统类加载器设置
    try {
        val systemGroup = Thread.currentThread().threadGroup?.parent
//        systemGroup?.uncaughtExceptionHandler = GlobalExceptionHandler()
    } catch (e: Exception) {
        // 某些系统可能不允许设置
        System.err.println("Cannot set handler for system thread group: ${e.message}")
    }
}

// 自定义线程工厂
class ExceptionAwareThreadFactory(
    private val namePrefix: String = "worker-",
    private val daemon: Boolean = false
) : ThreadFactory {
    private var counter = 0

    override fun newThread(r: Runnable): Thread {
        return Thread(r, "$namePrefix${counter++}").apply {
            isDaemon = daemon
            uncaughtExceptionHandler = MyGlobalExceptionHandler()
        }
    }
}

// 自定义线程池
fun createSafeThreadPool(coreSize: Int = 4): ExecutorService {
    return ThreadPoolExecutor(
        coreSize,
        coreSize,
        60L,
        TimeUnit.SECONDS,
        LinkedBlockingQueue(),
        ExceptionAwareThreadFactory("safe-pool-")
    )
}

fun main() {
    // 配置异常处理
    configureThreadExceptionHandling()

    // 测试1：普通线程
    Thread {
        println("Thread 1 starting")
        throw RuntimeException("Error in thread 1")
    }.start()

    // 测试2：使用线程池
    val executor = createSafeThreadPool()
    executor.submit {
        println("Thread pool task starting")
        throw RuntimeException("Error in thread pool")
    }

    // 测试3：使用 Kotlin 的线程
    thread(name = "KotlinThread") {
        println("Kotlin thread starting")
        throw RuntimeException("Error in Kotlin thread")
    }

    // 测试4：带延迟的异常
    Thread {
        Thread.sleep(100)
        throw NullPointerException("NPE after delay")
    }.start()

    // 测试5：异常链
    Thread {
        try {
            throw IllegalArgumentException("Original error")
        } catch (e: IllegalArgumentException) {
            throw RuntimeException("Wrapper error", e)
        }
    }.start()

    // 保持运行以便看到所有输出
    Thread.sleep(2000)
    executor.shutdown()
}