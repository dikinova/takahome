package com.takahome.server.p33download.jobs

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT2
import com.takahome.server.jcommon.TakaServerLogEvent
import org.slf4j.spi.LoggingEventBuilder
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class CatchAllRunnable(
    private val task: Runnable
) : Runnable {
    override fun run() {
        try {
            task.run()
        } catch (t: Throwable) {
            AT2.recordCnt(
                TakaServerLogEvent.v1050_CatchAllRunnableErr,
                t = true,
                msg = t.message
            )
            appLogger.error("err59741 exception caught in SafeRunnable wrapper", t)
        }
    }

    companion object {
        fun catchAllRunnable(task: Runnable): Runnable {
            return CatchAllRunnable(task)
        }
    }
}


interface IMyWrapper {


    companion object {


        @Volatile
        lateinit var Loge_Default_normal: LoggingEventBuilder

        @Volatile
        lateinit var Loge_Default_error: LoggingEventBuilder


        fun <R> wrap(
            key: String,
            loge: LoggingEventBuilder? = null,
            loge_err: LoggingEventBuilder? = null,
            reThrow: Boolean = true,
            errDuration: Duration? = null,

            cb: () -> R,

            ): R? {
            /*
            内部使用的ms计时 不是很准确 主要用于长期运行的函数的时间统计。
             */

            val loge = loge ?: Loge_Default_normal
            val loge_err = loge_err ?: Loge_Default_error

            val start = AtSys_now_ms
            var end: Long = 0

            try {
                loge.log("$key run begin")
                val r = cb()
                end = AtSys_now_ms
                loge.log("$key run end ok. span:${(end - start).milliseconds}")
                return r

            } catch (t: Throwable) {
                end = AtSys_now_ms
                loge_err.log("$key run error. span:${(end - start).milliseconds}", t)

                if (reThrow) {
                    throw t
                }
                return null

            } finally {
                val span = end - start
                if (errDuration != null && errDuration.inMillis < span) {
                    loge_err.log(
                        "$key run time too long. " +
                                "should-be:${errDuration} execute:${span.milliseconds}"
                    )
                }

            }


        }

    }
}


/*

kotlin jvm平台中
希望可以将函数作为参数，进行增强

参数函数开始运行
正常结束运行
异常结束运行
打印日志

函数key string
正常日志loge
异常日志loge
异常时间:duration

mywrap("key",normal_log=logea,except_log=logea,warnDur=3.minutes)

 */

