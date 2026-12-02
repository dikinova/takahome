@file:Suppress("RemoveCurlyBracesFromTemplate", "LocalVariableName")

package com.dkn.jvm.bcommon

import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.time.LocalDateTime
import java.time.Month
import java.util.concurrent.atomic.AtomicLong

val _cmd_cnt = AtomicLong(100000)


val app_is_prod:Boolean by lazy {
    fun _app_is_prod(): Boolean {
        assert(AT3._app_profile.isNotEmpty()) { "err95728 app profile is empty" }
        return AT3._app_profile == AT3.ProfileProd
    }
    _app_is_prod()
}

fun run_cmd_a_exec(s: String) {
    val cid = _cmd_cnt.getAndIncrement()
    log2_trace("run cmd start $cid: $s")
    Runtime.getRuntime().exec(s)
}

private val _sttt = "2024-10-20T22:13:33.364"

val DD = "\$"


fun do_nothing(s: Any? = null) {
    //do nothing
}

fun logmsg_info(s: Any) {

//    val date = LocalDateTime.now()
//    val st = date.format(DateTimeFormatter.ISO_DATE_TIME).take(_sttt.length)
    log2_info("$s")
//    println("$st - [$prefix] $s")
}

fun <T> T.wrapAsList(): List<T> {
    return listOf(this)
}

//------------------------------------------------
private val app_logger_foo: Logger by lazy { _app_get_logger(s = "foo") }
val appLogger by lazy { app_logger_foo }

private val log by lazy { appLogger }

fun iprint_debug(s: Any) {
    if (log.isDebugEnabled) {
        log.debug(s.toString())
    }
}

fun iprint_info(s: Any) {
    if (log.isInfoEnabled) {
        log.info(s.toString())
    }
}


fun _app_get_logger(s: String): Logger {
    val _logger: Logger = LoggerFactory.getLogger(s)
    return _logger
}


fun log2_trace(s: Any) {
    if (appLogger.isTraceEnabled)
        appLogger.trace("$s")
}

fun log2_debug(s: Any) {
    if (appLogger.isDebugEnabled)
        appLogger.debug("$s")

}

fun log2_info(s: Any) {
    if (appLogger.isInfoEnabled)
        appLogger.info("$s")

}

//--------------------------------------------------------

fun log_warnold(s: Any) {
    AT2.log_warn(s)
}

fun log_errorold(s: Any) {
    AT2.log_error(s)
}


val datetime_local_20200101: LocalDateTime = LocalDateTime.of(2020, Month.JANUARY, 1, 0, 0, 0)







