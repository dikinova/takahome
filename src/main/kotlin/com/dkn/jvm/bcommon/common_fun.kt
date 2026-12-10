@file:Suppress("LocalVariableName")

package com.dkn.jvm.bcommon

import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.dcommon.AT2
import org.slf4j.event.Level
import org.slf4j.spi.LoggingEventBuilder

fun dk_retry_catch_exception(
    n: Int,
    wait_ms: Long = 200,
    log_msg: String? = null,
    call_back: () -> Unit,
): Boolean {
    /*
    执行cb 如果出现异常，则反复执行，最多n次。
    如果某次执行成功，则返回。
    只要执行成功一次，则返回true 否则全部执行失败，返回false

     */
    assert(n >= 1)
    for (i in 1..n) {
        try {
            call_back()
            return true
        } catch (t: Exception) {
            //ignore
            log2_debug(t)
            if (log_msg != null) {
                AT2.log_warn("retry error $i/$n $log_msg")
            }
            if (wait_ms > 0) {
                Thread.sleep(wait_ms)
            }
        }
    }
    return false
}

fun <T> dk_ignore_exception(
    msg: Any = "",
    loge: LoggingEventBuilder? = null,
    loge_level_default: Level? = Level.DEBUG,
    call_back: () -> T,
): Pair<T?, String?> {
    try {
        val r = call_back()
        return Pair(r, null)
    } catch (e: Exception) {
        //ignore
        val mm = "err5127 msg=${msg} ${e.javaClass.name} ${e.message ?: e.toString()}"
        val logeb = loge ?: (if (loge_level_default != null) logOLD.atLevel(loge_level_default) else null)
        when {
            logeb != null -> {
                logeb.log("ignore $mm", e)
            }

            else -> {
                println(mm)
                e.printStackTrace()
            }
        }
        return Pair(null, mm)
    }
}