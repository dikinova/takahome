package com.dkn.jvm.dcommon

import com.dkn.jvm.dcommon.AT2.Companion.recordInfoStr
import org.slf4j.spi.LoggingEventBuilder
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.minutes
import kotlin.time.DurationUnit


fun AT2_record_start_log_thread(
    logeb: LoggingEventBuilder,
    wait_ms: Long? = null,
    prefix: String? = null,
) {
    val wms = wait_ms ?: 3.minutes.toLong(DurationUnit.MILLISECONDS)

    fun job() {
        var _log_cnt = 0
        while (true) {
            Thread.sleep(wms)
            var s = recordInfoStr()
            if (prefix != null) {
                s = s.lineSequence().map { "$prefix $it" }
                    .joinToString("\n")
            }
            logeb.log("step28029 $_log_cnt record cnt: ${"=".repeat(30)} \n$s")
            _log_cnt += 1
        }
    }

    thread(start = true, isDaemon = true) { job() }
}