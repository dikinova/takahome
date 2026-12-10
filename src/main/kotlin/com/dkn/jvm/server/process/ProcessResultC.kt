package com.dkn.jvm.server.process

import com.dkn.common.acommon.SysBaseIfc
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.build_atsys_demo_jvm
import com.dkn.jvm.server.process.CmdRunnerIfc.Companion.getTmp_cmdfile
import org.buildobjects.process.ProcBuilder
import org.buildobjects.process.ProcResult
import java.io.File
import java.util.*
import kotlin.time.Duration.Companion.seconds


/*

org.buildobjects.process.ProcBuilder.withOutputConsumer
这个函数是调用一个回调函数。
如果回调函数被阻塞，会让执行的进程暂停从而等待回调处理完毕再继续吗？


 */

data class ProcessResultC(
    val cmd_id: Long,
    val cmd_uuid: String,
    val code: Int,
)


fun run_process_c(
    cmd: String,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
    verbose: Boolean = true,
    cmd_uuid: String? = null,
    encoding: String? = null,
    timeoutMillis: Long = Long.MAX_VALUE,
    onNonZeroRetCodeThrowExp: Boolean = false,
    sleepAfter: Long = 200,
): ProcessResultC {

    val uuid = cmd_uuid ?: UUID.randomUUID().toString()
    val cmdId = System.currentTimeMillis()

    // 创建临时脚本文件
    val scriptFile = getTmp_cmdfile()
//    var scriptExecuted = false

    try {
        // 将命令写入临时文件
        scriptFile.writeText(buildScriptContent(cmd))

        // 设置可执行权限
//        scriptFile.setExecutable(true, false)  // 所有用户可执行
//        scriptFile.setReadable(true, false)    // 所有用户可读

        if (verbose) {
            println("[Process $uuid] Created script file: ${scriptFile.absolutePath}")
            println("[Process $uuid] Script content:\n${scriptFile.readText()}")
            println("[Process $uuid] Executing command via bash: $cmd")
        }

        // 构建通过 bash 执行脚本的命令
        val builder = ProcBuilder("/bin/bash")
            .withArgs(scriptFile.absolutePath)
            .withTimeoutMillis(timeoutMillis)

        if (!onNonZeroRetCodeThrowExp) {
            builder.ignoreExitStatus()
        }

        builder.withOutputConsumer { stream ->
            stream.bufferedReader().forEachLine { line ->
                onStdout(line)
            }
        }

        builder.withErrorConsumer { stream ->
            stream.bufferedReader().forEachLine { line ->
                onStderr(line)
            }
        }

        // 执行命令
        val procResult: ProcResult = try {
            builder.run()
        } catch (e: Exception) {
            if (verbose) {
                System.err.println("[Process $uuid] Execution failed: ${e.message}")
            }
            throw RuntimeException("Failed to execute command via bash: $cmd", e)
        }

        // 检查返回码
        val exitCode = procResult.getExitValue()

        if (onNonZeroRetCodeThrowExp && exitCode != 0) {
            val errorMsg = """
                Command failed with exit code $exitCode
                Command: $cmd
                Script file: ${scriptFile.absolutePath}
                Stdout: ${procResult.getOutputString()}
                Stderr: ${procResult.getErrorString()}
            """.trimIndent()
            throw RuntimeException(errorMsg)
        }

        // 可选：执行完成后 sleep 一段时间
        if (sleepAfter > 0) {
            Thread.sleep(sleepAfter)
        }

        if (verbose) {
            println("[Process $uuid] Completed with exit code: $exitCode")
        }

        return ProcessResultC(
            cmd_id = cmdId,
            cmd_uuid = uuid,
            code = exitCode
        )

    } finally {
        //临时文件没有情理

    }
}

/**
 * 构建脚本内容
 * 添加一些有用的 shell 选项来提高执行稳定性
 */
private fun buildScriptContent(cmd: String): String {
    return buildString {
        appendLine("#!/bin/bash")
        appendLine("# Auto-generated script for command execution")
//        appendLine("# Original command: $cmd")
        appendLine()
        appendLine("# Exit on error")
        appendLine("set -e")
        appendLine()
//        appendLine("# Print command before execution (optional, useful for debugging)")
//        appendLine("echo \"Executing: $cmd\" >&2")
        appendLine()
        appendLine("# Execute the actual command")
        appendLine(cmd)
    }
}

// ========== 使用示例 ==========

fun main() {
    SysBaseIfc.curr = SysBaseIfc.build_atsys_demo_jvm()
    AT3._tmp_dir = File("/tmp")

    // 示例1：执行简单命令
    val result = run_process_c(
        cmd = "echo 'Hello World' && ls -la / ",
        onStdout = { line ->
            println("实时输出: $line")
        },
        onStderr = { line ->
            System.err.println("错误: $line")
        },
        verbose = false
    )
    println("进程结束，退出码: ${result.code}")

    // 示例2：执行多行命令
    if (true) {

        val result2 = run_process_c(
            cmd = $$"""
            for i in 1 2 3 4 5; do
                echo "Count: ok"
                sleep 1
            done
        """.trimIndent(),
            onStdout = { line ->
                println("收到: $line")
            },
            onStderr = { line ->
                System.err.println("错误: $line")
            },
            timeoutMillis = 10000
        )
    }

    // 示例3：执行失败的命令
    try {
        run_process_c(
            cmd = "nonexistent-command",
            onStdout = { println("OUT: $it") },
            onStderr = { System.err.println("ERR: $it") },
            onNonZeroRetCodeThrowExp = true
        )
    } catch (e: Exception) {
        println("捕获到异常: ${e.message}")
    }

    // 示例4：复杂的管道命令
    val result3 = run_process_c(
        cmd = "ps -aef | grep java | head -5 |abcdefg",
        onStdout = { line ->
            if (true || line.contains("java")) {
                println("Java进程: $line")
            }
        },
        onStderr = { line ->
            System.err.println("错误: $line")
        }
    )

    thread_sleep(3.seconds)
}