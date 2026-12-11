@file:Suppress("KotlinConstantConditions")

package com.takahome.server.jcommon.logging

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.classic.spi.ThrowableProxyUtil
import ch.qos.logback.core.AppenderBase
import org.slf4j.LoggerFactory
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong


/*
虽然名字是Err 但是收集warn error两个级别的日志。


 */
class ErrorCollector : AppenderBase<ILoggingEvent>() {

    override fun append(event: ILoggingEvent) {
        val levelInt = event.level.levelInt
        when {
            levelInt >= Level.ERROR_INT -> totalError.incrementAndGet()
            levelInt >= Level.WARN_INT -> totalWarn.incrementAndGet()
            else -> return
        }

        event.prepareForDeferredProcessing()

        val errorInfo = ErrorInfo(
            timestamp = event.timeStamp,
            level = event.level,
            logger = event.loggerName,
            thread = event.threadName,
            message = event.formattedMessage,
            mdc = event.mdcPropertyMap.toMap(),
            throwable = event.throwableProxy?.let {
                "${it.className}: ${it.message}"
            },
            stackTrace = event.throwableProxy?.let {
                ThrowableProxyUtil.asString(it).take(100 * 50)
            },
            caller = event.callerData.firstOrNull()?.let {
                "${it.className}.${it.methodName}(${it.fileName}:${it.lineNumber})"
            }
        )



        when {
            levelInt >= Level.ERROR_INT -> {
                val message = errorInfo.message// event.formattedMessage
                counts.computeIfAbsent(message) {
                    AtomicLong()
                }.incrementAndGet()

                val recent = recentErrors
                // 滿了就移除最舊的
                if (!recent.offer(errorInfo)) {
                    recent.poll()
                    recent.offer(errorInfo)
                }
            }

            levelInt >= Level.WARN_INT -> {
                val recent = recentWarns
                // 滿了就移除最舊的
                if (!recent.offer(errorInfo)) {
                    recent.poll()
                    recent.offer(errorInfo)
                }
            }

            else -> error("err47242")
        }


    }

    companion object {

        val AppenderName = "ERROR_COLLECTOR"

        val totalError = AtomicLong()
        val totalWarn = AtomicLong()

        // 最近 500 條錯誤
        private val recentErrors =
            ArrayBlockingQueue<ErrorInfo>(100)

        private val recentWarns =
            ArrayBlockingQueue<ErrorInfo>(100)

        // 按 message 統計
        private val counts = ConcurrentHashMap<String, AtomicLong>()

        fun getRecentErrorsLast(n: Int = 1): List<ErrorInfo> {
            return recentErrors.toList().takeLast(n)
        }

        fun getRecentWarnsLast(n: Int = 1): List<ErrorInfo> {
            return recentWarns.toList().takeLast(n)
        }


        fun getStatistics(): Map<String, Long> = counts.mapValues { it.value.get() }


        fun getErrorCollector(): ErrorCollector {
            val context = LoggerFactory.getILoggerFactory()
                    as? LoggerContext ?: error("err66501")

            val rootLogger = context.getLogger(
                org.slf4j.Logger.ROOT_LOGGER_NAME
            )

            return rootLogger.getAppender(AppenderName) as ErrorCollector
        }


    }
}


//data class EventData(val msg: String)

//import ch.qos.logback.classic.Level

data class ErrorInfo(
    /** 日志发生时间，Unix timestamp，毫秒 */
    val timestamp: Long,

    /** 日志级别 */
    val level: Level,

    /** Logger 名称 */
    val logger: String,

    /** 产生日志的线程名称 */
    val thread: String,

    /** 格式化后的日志内容 */
    val message: String,

    /** MDC 上下文 */
    val mdc: Map<String, String>,

    /** 异常信息，可能为空 */
    val throwable: String? = null,

    /** 调用位置，可能为空 */
    val caller: String? = null,

    val stackTrace: String? = null,
)