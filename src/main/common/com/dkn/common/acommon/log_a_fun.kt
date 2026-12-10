package com.dkn.common.acommon


import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging


// 在 commonMain 的任意 Kotlin 文件中
//import mu.KotlinLogging

private fun f_logger_kmp_foo(): KLogger {
    /*
    // 推荐为每个类创建一个 logger 实例

    它通常会使用声明这个 logger 属性的类名（包含 package）。

    在jvm平台上 这个logger跟
        val _logger: Logger = org.slf4j.LoggerFactory.getLogger(s)
    有什么关系呢

     */
//    return io.github.oshai.kotlinlogging.KotlinLogging.logger {}
    return KotlinLogging.logger("foo")
}

//------------------------------------------------
val _logger_kmp_foo: KLogger by lazy { f_logger_kmp_foo() }
inline val loggerKmp get() = _logger_kmp_foo


fun iprint_debug(s: Any) {
    if (loggerKmp.isDebugEnabled()) {
        loggerKmp.debug { s.toString() }
    }
}

fun iprint_info(s: Any) {
    if (loggerKmp.isInfoEnabled()) {
        loggerKmp.info { s.toString() }
    }
}


fun dkn_log_trace(s: Any) {
    if (loggerKmp.isTraceEnabled())
        loggerKmp.trace { "$s" }
}

fun dkn_log_debug(s: Any) {
    if (loggerKmp.isDebugEnabled())
        loggerKmp.debug { "$s" }

}

fun dkn_log_info(s: Any) {
    if (loggerKmp.isInfoEnabled())
        loggerKmp.info { "$s" }

}

fun dkn_log_warn(s: Any) {
    loggerKmp.warn { "$s" }

}

fun dkn_log_error(s: Any) {
    loggerKmp.error { "$s" }

}


//--------------------------------------------------------
