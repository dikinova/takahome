package com.dkn.jvm.server.ssh

import com.dkn.jvm.bcommon.appLogger
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.event.Level
import org.slf4j.spi.LoggingEventBuilder

class ILogTool {

    val logger_download_user = LoggerFactory.getLogger("download.user")

    val ytb: ILogKit by lazy {
        object : ILogKit {
            override val A: LoggingEventBuilder = appLogger.atLevel(Level.INFO)
            override val B: LoggingEventBuilder = appLogger.atLevel(Level.DEBUG)
            override val C: LoggingEventBuilder = appLogger.atLevel(Level.TRACE)
        }
    }

    val ytb_video: ILogKit by lazy {
        val _logger: Logger = LoggerFactory.getLogger("video")
        object : ILogKit {
            override val A: LoggingEventBuilder = _logger.atLevel(Level.INFO)
            override val B: LoggingEventBuilder = _logger.atLevel(Level.DEBUG)
            override val C: LoggingEventBuilder = _logger.atLevel(Level.TRACE)
        }
    }

    val ytb_download: ILogKit by lazy {
        val _logger: Logger = LoggerFactory.getLogger("download")
        object : ILogKit {
            override val A: LoggingEventBuilder = _logger.atLevel(Level.INFO)
            override val B: LoggingEventBuilder = _logger.atLevel(Level.DEBUG)
            override val C: LoggingEventBuilder = _logger.atLevel(Level.TRACE)
        }
    }

}