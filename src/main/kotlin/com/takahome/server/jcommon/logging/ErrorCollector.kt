package com.takahome.server.jcommon.logging

//import org.slf4j.event.Level
import ch.qos.logback.classic.Level
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.AppenderBase
import org.slf4j.LoggerFactory
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

class ErrorCollector : AppenderBase<ILoggingEvent>() {

    private val total = AtomicLong()

    // 最近 500 條錯誤
    private val recentErrors =
        ArrayBlockingQueue<ILoggingEvent>(100)

    // 按 message 統計
    private val counts =
        ConcurrentHashMap<String, AtomicLong>()

    override fun append(event: ILoggingEvent) {
        if (event.level != Level.ERROR) return

        total.incrementAndGet()

        val message = event.formattedMessage

        counts.computeIfAbsent(message) {
            AtomicLong()
        }.incrementAndGet()

        // 滿了就移除最舊的
        if (!recentErrors.offer(event)) {
            recentErrors.poll()
            recentErrors.offer(event)
        }
    }

    fun getTotal(): Long = total.get()

    fun getRecentErrors(): List<ILoggingEvent> =
        recentErrors.toList()

    fun getRecentErrorsLast(n: Int = 1): List<ILoggingEvent> {
        return recentErrors.toList().takeLast(n)
//        return recentErrors.lastOrNull()
//        return recentErrors.toList()
    }


    fun getStatistics(): Map<String, Long> =
        counts.mapValues { it.value.get() }


    companion object {

//        import ch.qos.logback.classic.LoggerContext
//        import org.slf4j.LoggerFactory

        val AppenderName = "ERROR_COLLECTOR"

        fun getErrorCollector(): ErrorCollector {
            val context = LoggerFactory.getILoggerFactory()
                    as? LoggerContext ?: error("err66501")

            val rootLogger = context.getLogger(
                org.slf4j.Logger.ROOT_LOGGER_NAME
            )

            return rootLogger.getAppender(AppenderName)
                    as ErrorCollector
        }


    }
}