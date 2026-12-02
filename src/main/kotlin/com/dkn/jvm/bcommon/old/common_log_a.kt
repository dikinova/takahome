package com.dkn.jvm.bcommon.old

import org.slf4j.Logger
import org.slf4j.LoggerFactory

@Deprecated("")
val app_loggerOLD by lazy { __get_logger_foo() }

@Deprecated("")
val logOLD by lazy { app_loggerOLD }


@Deprecated("")
fun iprint_debug(s: Any) {
    if (logOLD.isDebugEnabled) {
        logOLD.debug(s.toString())
    }
}
@Deprecated("")
fun iprint_info(s: Any) {
    if (logOLD.isInfoEnabled) {
        logOLD.info(s.toString())
    }
}

@Deprecated("")
private fun __get_logger_foo(): Logger {
    val _logger: Logger = LoggerFactory.getLogger("foo")
    return _logger
}