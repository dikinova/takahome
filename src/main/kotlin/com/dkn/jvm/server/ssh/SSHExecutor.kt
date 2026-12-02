@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.jvm.server.ssh

import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement

// 使用示例
object SSHExecutor {
    suspend fun execute(params: SSHCommandParamsIfc): SSHExecuteResult {
        // 实现逻辑
        return executeCommandViaSSH(
            host = params.host,
            username = params.username,
            password = params.password,
            port = params.port,
            command = params.command,
            id = params.id ?: SSHCommandParamsIfc._cmd_id.fetchAndIncrement(),
            remoteDataDir = params.remoteDataDir,
            connectTimeout = params.connectTimeout.inWholeMilliseconds,
            onStdout = params.onStdout,
            onStderr = params.onStderr,
            params = params,
        )
    }
}