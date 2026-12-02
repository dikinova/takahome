package com.dkn.common.acommon


import io.github.oshai.kotlinlogging.KotlinLogging



// 在 commonMain 的任意 Kotlin 文件中
//import mu.KotlinLogging

// 推荐为每个类创建一个 logger 实例
private val logger_kmp = KotlinLogging.logger {}

//------------------------------------------------
private val _logger by lazy { logger_kmp }
private val log get() = _logger
private val app_logger get()  = _logger

fun iprint_debug(s: Any) {
    if (log.isDebugEnabled()) {
        log.debug{s.toString()}
    }
}

fun iprint_info(s: Any) {
    if (log.isInfoEnabled()) {
        log.info{s.toString()}
    }
}


fun dkn_log_trace(s: Any) {
    if (app_logger.isTraceEnabled)
        app_logger.trace("$s")
}

fun dkn_log_debug(s: Any) {
    if (app_logger.isDebugEnabled)
        app_logger.debug("$s")

}

fun dkn_log_info(s: Any) {
    if (app_logger.isInfoEnabled)
        app_logger.info("$s")

}

fun dkn_log_warn(s: Any) {
//    if (app_logger.isInfoEnabled)
        app_logger.warn("$s")

}

fun dkn_log_error(s: Any) {
//    if (app_logger.isInfoEnabled)
        app_logger.error ("$s")

}






//--------------------------------------------------------
