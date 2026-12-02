@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.jvm.server.ssh

import com.dkn.jvm.bcommon.appLogger
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p33download.service.app_title_lower
import org.slf4j.event.Level

import org.slf4j.spi.LoggingEventBuilder
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * SSH 执行参数接口
 */
interface SSHCommandParamsIfc {
    val host: String
    val username: String
    val password: String
    val port: Int get() = 22
    val command: String

    /*
    id可以不提供。如果提供，绝对不要重复。
     */
    val id: Long? get() = null
    val remoteDataDir: String
        get() {
            val rdirSshServer = "/home/$username/$remoteSubDirLastPart"
            return rdirSshServer
        }
    val remoteScriptDir: String get() = "/tmp/$username"
    val localClientDir: String? get() = null// "/tmp/client86863"
    val autoDeleteDir: Boolean get() = false

    val downloadFiles: Boolean get() = false

    /*
    超时限制。ssh超时限制。
     */
    val connectTimeout: Duration get() = 3.seconds
    val onStdout: ((String) -> Unit)? get() = { line -> L.ytb.B.log("STDOUT: $line") }
    val onStderr: ((String) -> Unit)? get() = { line -> L.ytb.B.log("STDERR: $line") }

//    val logger_A: LoggingEventBuilder get() = app_logger.atLevel(Level.INFO)
//    val logger_B: LoggingEventBuilder get() = app_logger.atLevel(Level.DEBUG)
//    val logger_C: LoggingEventBuilder get() = app_logger.atLevel(Level.TRACE)

    companion object {
        val _cmd_id = AtomicLong(0)

        val remoteSubDirLastPart by lazy {
            ".${app_title_lower}_remote_server/${appEnvInstance}/data"
        }
    }
}

interface ILogKit {
    val A: LoggingEventBuilder get() = appLogger.atLevel(Level.INFO)
    val B: LoggingEventBuilder get() = appLogger.atLevel(Level.INFO)
    val C: LoggingEventBuilder get() = appLogger.atLevel(Level.TRACE)
}


val L: ILogTool by lazy {
    ILogTool()
}