@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.jvm.server.ssh

import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.jcraft.jsch.ChannelExec
import com.jcraft.jsch.ChannelSftp
import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import com.takahome.server.p33download.ytdlp.video.linux_local_cal_dirsize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.*
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.seconds


/**
 * SSH 执行结果
 */
data class SSHExecuteResult(
    override val command: String,
    override val success: Boolean,
    override val exitCode: Int = -999,
    override val stdout: String = "",
    override val stderr: String = "",
    val message: String = "",
//    val remoteScriptDir: String,
    val remoteDataDir: String,
    val localClientDir: String?,
    val commandId: Long,
    val params: SSHCommandParamsIfc,
    val info: List<String> = emptyList(),
) : ProcessResultIfc


val delay_time get() = 1.seconds


/**
 * SSH 命令执行器
 */
suspend fun executeCommandViaSSH(
    host: String,
    port: Int = 22,
    username: String,
    password: String,
    command: String,
    id: Long,//= UUID.randomUUID().toString(),
    onStdout: ((String) -> Unit)? = null,
    onStderr: ((String) -> Unit)? = null,
    remoteDataDir: String = "/tmp/data87557",
    connectTimeout: Long = 3000,
    params: SSHCommandParamsIfc,
): SSHExecuteResult = withContext(Dispatchers.IO) {
    AT2.assert_(!params.autoDeleteDir)

    var session: Session? = null

    val uuid = UUID.randomUUID().toString()

    val localClientDir = params.localClientDir



    run {
        val msg = "step35419 start ssh cmd $id: ${command}"
        L.ytb.B.log(msg)

        L.ytb.B.log("step19330 remoteDataDir:$remoteDataDir localclientDir:$localClientDir ")
//        println(msg)

    }

    try {
        // 定义远程目录
//        val remoteScriptDir = "$remoteScriptDir/$id"
//        val remoteDataDir = "$remoteDataDir/$id"

//        val localClientDir = "$localClientDir/$id"

        val scriptFileName = "script_${id}_$uuid.sh"
        val scriptPath = "${params.remoteScriptDir}/$scriptFileName"

        // 1. 创建 SSH 会话
        val jsch = JSch()
        session = jsch.getSession(username, host, port)
        session.setPassword(password)

        // 基础配置
        val config = Properties()
        config["StrictHostKeyChecking"] = "no"
        config["PreferredAuthentications"] = "password"

        // 超时相关配置
        config["connect_timeout"] = "10000"      // 连接超时 10秒
        config["server_alive_interval"] = "60"   // 保活间隔 60秒
        config["server_alive_count_max"] = "3"   // 保活重试次数

        session.setConfig(config)

        session.connect(connectTimeout.toInt())

        if (false) {
            // 2. 创建远程目录 A 和 B，并设置正确的权限
            val setupDirsCommand = """
            mkdir -p $remoteDataDir
            chmod 755 $remoteDataDir
            rm -rf "$remoteDataDir"/* 
        """.trimIndent()

            val setupResult = executeRemoteCommand(session, setupDirsCommand)
            if (setupResult.exitCode != 0) {
                return@withContext SSHExecuteResult(
                    success = false,
                    message = "创建远程目录失败: ${setupResult.stderr}",
//                remoteScriptDir = remoteScriptDir,
                    remoteDataDir = remoteDataDir,
                    localClientDir = localClientDir,
                    command = command,
                    commandId = id, params = params,
                )
            }
        }


        // 3. 将命令保存到远程脚本文件（使用多种方式确保权限正确）
        val scriptContent = """
            #!/bin/bash
            #这是让脚本在任何一个错误的时候都终止运行
            set -e
            $command
        """.trimIndent()

        // 方法1：使用 tee 命令创建脚本并设置权限
        // // 修改远程命令，使用进程组
        //val execCommand = """
        //    trap 'kill -TERM -$$' EXIT
        //    cd $remoteDataDir && bash $scriptPath
        //""".trimIndent()
        val createScriptCommand = """
            
mkdir -p "${params.remoteScriptDir}"
tee $scriptPath > /dev/null << 'EOF'
# -e参数让脚本遇到任何错误均终止运行
set -e
$scriptContent
EOF

chmod 755 $scriptPath

# 验证脚本是否存在且有执行权限
if [ ! -x "$scriptPath" ]; then
    echo "ERROR: Failed to set execute permission on $scriptPath" >&2
    exit 1
fi

# 显示脚本内容用于调试
echo "Script created successfully at $scriptPath" >&2
ls -la $scriptPath >&2
        """.trimIndent()

        val createScriptResult = executeRemoteCommand(session, createScriptCommand)
        if (createScriptResult.exitCode != 0) {
            return@withContext SSHExecuteResult(
                success = false,
                message = "创建远程脚本失败: ${createScriptResult.stderr}",
//                remoteScriptDir = remoteScriptDir,
                remoteDataDir = remoteDataDir,
                localClientDir = localClientDir,
                command = command,
                commandId = id, params = params,
            )
        }

        // 4. 执行脚本，实时捕获输出
        // 使用 bash 直接执行脚本文件，确保使用正确的 shell
        /*
        目前这个效果似乎并没有生效。客户端终止时 服务端进程并没有终止。
         */
        val execCommand = """
            
#set -m        
# 当脚本接收到 EXIT, HUP, INT, TERM 等信号时，杀死所有子进程
#trap 'kill $(jobs -p) 2>/dev/null' EXIT HUP INT TERM
            
bash $scriptPath

#wait
           
            
            """.trimIndent()
        val execResult = executeRemoteCommandWithCallback(
            session = session,
            command = execCommand,
            onStdout = onStdout,
            onStderr = onStderr
        )


        delay(delay_time)

        // 5. 创建本地目录 C
        if (localClientDir != null) {

            val localDir = File(localClientDir)
            if (!localDir.exists()) {
                localDir.mkdirs()
            }
        }

        if (params.downloadFiles) {
            AT2.assert_(localClientDir != null) { "err23579" }
            // 6. 下载目录 B 中的所有文件到本地
            val downloadResult = downloadDirectorySFTP(
                session = session,
                remotePath = remoteDataDir,
                localPath = localClientDir!!,
            )
            delay(delay_time)

            if (!downloadResult && execResult.exitCode == 0) {
                // 只有脚本执行成功但下载失败时才返回失败
                return@withContext SSHExecuteResult(
                    success = false,
                    message = "下载文件失败",
                    exitCode = execResult.exitCode,
                    stdout = execResult.stdout,
                    stderr = execResult.stderr,
//                remoteScriptDir = remoteScriptDir,
                    remoteDataDir = remoteDataDir,
                    localClientDir = localClientDir,
                    command = command,
                    commandId = id, params = params,
                )
            }
        }


        // 8. 返回结果
        SSHExecuteResult(
            success = execResult.exitCode == 0,
            exitCode = execResult.exitCode,
            stdout = execResult.stdout,
            stderr = execResult.stderr,
            message = when (execResult.exitCode) {
                0 -> "执行成功"
                else -> "执行失败，退出码: ${execResult.exitCode}"
            },
//            remoteScriptDir = remoteScriptDir,
            remoteDataDir = remoteDataDir,
            localClientDir = localClientDir,
            command = command,
            commandId = id,
            params = params,
        )

    } catch (e: Exception) {
        appLogger.error(null, e)
        SSHExecuteResult(
            success = false,
            exitCode = -999,
            message = "SSH ${params.host} 连接或执行异常: ${e.message}",
            remoteDataDir = remoteDataDir,
            localClientDir = localClientDir,
            command = command,
            commandId = id, params = params,
        )
    } finally {

        delay(delay_time)

        val autoDeleteDir = params.autoDeleteDir

        if (autoDeleteDir && session != null) {
            // 7. 清理远程目录 A 和 B
            val cleanCommand = "rm -rf $remoteDataDir/* "
            executeRemoteCommand(session, cleanCommand) // 忽略清理失败
        }

        session?.disconnect()


        run {
            val msg = "step93985 end ssh cmd $id: ${command}"
            L.ytb.B.log(msg)
            if (localClientDir != null) {
                val localdirsize = linux_local_cal_dirsize(localClientDir.toFile())
                L.ytb.B.log("step74121 localdir size:${localdirsize.WTS_} ${localClientDir}")
            }


//            println(msg)

        }
    }
}

private val SetPty by lazy {
    /*
注意事项：

    输出混杂： 开启 setPty(true) 后，远程的输出（stdout/stderr）可能会混合在一起返回，且可能包含终端控制字符（如 \r）。如果你的目的是解析程序输出，请留意这一点。

    不要使用 &： 即使开了 PTY，如果你在命令末尾加了 &（例如 sleep 100 &），该进程会进入后台，部分 Shell 配置可能不会在退出时杀掉后台任务。

    sudo 需求： 如果你的命令需要 sudo 权限，开启 PTY 也是必须的，因为 sudo 通常要求在真实的终端环境中输入密码。
     */


    true
    false
}

/**
 * 执行远程命令（不实时输出）
 */
private fun executeRemoteCommand(
    session: Session,
    command: String
): RemoteCommandResult {
    var channel: ChannelExec? = null

    val stdoutStream = ByteArrayOutputStream()
    val stderrStream = ByteArrayOutputStream()

    try {
        channel = session.openChannel("exec") as ChannelExec
        channel.setCommand(command)
        channel.setInputStream(null)

        channel.setOutputStream(stdoutStream)
        channel.setErrStream(stderrStream)

        channel.connect()

        // 等待命令执行完成
        while (!channel.isClosed) {
            Thread.sleep(100)
        }

        val exitCode = channel.exitStatus
        return RemoteCommandResult(
            exitCode = exitCode,
            stdout = stdoutStream.toString("UTF-8"),
            stderr = stderrStream.toString("UTF-8")
        )
    } finally {
        channel?.disconnect()
        stdoutStream.close()
        stderrStream.close()
    }
}

/**
 * 智能解码字节数组为字符串
 */
private fun decodeWithCharsetUTF8(bytes: ByteArray): String {
//    val charset = detectCharset(bytes)
    return String(bytes, Charsets.UTF_8)
}


/**
 * 执行远程命令并实时回调输出 - 支持编码检测
 */
private fun executeRemoteCommandWithCallback(
    session: Session,
    command: String,
    onStdout: ((String) -> Unit)? = null,
    onStderr: ((String) -> Unit)? = null
): RemoteCommandResult {
    var channel: ChannelExec? = null

    // 使用缓冲区收集字节数据
    val stdoutBuffer = ByteArrayOutputStream()
    val stderrBuffer = ByteArrayOutputStream()

    /*
    这个stdoutstream保留了所有输出。同时也发送回去。
     */
    val stdoutStream = object : ByteArrayOutputStream() {
        override fun write(b: Int) {
            super.write(b)
            stdoutBuffer.write(b)
            // 检查是否遇到换行符，尝试解码当前行
            if (b == '\n'.code) {
                val lineBytes = stdoutBuffer.toByteArray()
                if (lineBytes.isNotEmpty()) {
                    val line = decodeWithCharsetUTF8(lineBytes).trimEnd()
                    if (line.isNotEmpty()) {
                        onStdout?.invoke(line)
                    }
                }
                stdoutBuffer.reset()
            }
        }

        override fun write(b: ByteArray, off: Int, len: Int) {
            for (i in off until off + len) {
                write(b[i].toInt())
            }
        }
    }

    val stderrStream = object : ByteArrayOutputStream() {
        override fun write(b: Int) {
            super.write(b)
            stderrBuffer.write(b)
            if (b == '\n'.code) {
                val lineBytes = stderrBuffer.toByteArray()
                if (lineBytes.isNotEmpty()) {
                    val line = decodeWithCharsetUTF8(lineBytes).trimEnd()
                    if (line.isNotEmpty()) {
                        onStderr?.invoke(line)
                    }
                }
                stderrBuffer.reset()
            }
        }

        override fun write(b: ByteArray, off: Int, len: Int) {
            for (i in off until off + len) {
                write(b[i].toInt())
            }
        }
    }

    try {
        channel = session.openChannel("exec") as ChannelExec
        channel.setCommand(command)
        channel.setInputStream(null)

        /*
        这是zqd后来加上。目的是创建伪终端，让ssh客户端终止的时候 也同时终止服务端进程。
         */
        channel.setPty(SetPty)



        channel.setOutputStream(stdoutStream)
        channel.setErrStream(stderrStream)

        channel.connect(3000)

        while (!channel.isClosed) {
            Thread.sleep(100)
        }

        // 处理剩余的缓冲内容
        val remainingStdout = stdoutBuffer.toByteArray()
        if (remainingStdout.isNotEmpty()) {
            onStdout?.invoke(decodeWithCharsetUTF8(remainingStdout))
        }

        val remainingStderr = stderrBuffer.toByteArray()
        if (remainingStderr.isNotEmpty()) {
            onStderr?.invoke(decodeWithCharsetUTF8(remainingStderr))
        }

        val exitCode = channel.exitStatus

        return RemoteCommandResult(
            exitCode = exitCode,
            stdout = stdoutStream.toString("UTF-8"),  // 完整输出用于返回
            stderr = stderrStream.toString("UTF-8")
        )
    } finally {
        channel?.disconnect()

        stdoutStream.close()
        stderrStream.close()
    }
}


/**
 * 下载远程目录中的所有文件到本地
 */
private fun downloadDirectorySFTP(
    session: Session,
    remotePath: String,
    localPath: String
): Boolean {
    var channel: ChannelSftp? = null

    try {
        channel = session.openChannel("sftp") as ChannelSftp
        channel.connect()

        @Suppress("UNCHECKED_CAST")
        val files = channel.ls(remotePath) as Vector<ChannelSftp.LsEntry>

        for (file in files) {
            val fileName = file.filename
            if (fileName == "." || fileName == "..") continue

            val remoteFile = "$remotePath/$fileName"
            val localFile = "$localPath/$fileName"

            // 如果是目录，递归下载
            if (file.attrs.isDir) {
                File(localFile).mkdirs()
                downloadDirectorySFTP(session, remoteFile, localFile)
            } else {
                channel.get(remoteFile, localFile)
            }
        }

        return true
    } catch (e: Exception) {
        appLogger.warn("err73613 download file", e)
//        log_warn("下载文件失败: ${e.message}")
        e.printStackTrace()
        return false
    } finally {
        channel?.disconnect()
    }
}

/**
 * 远程命令执行结果
 */
private data class RemoteCommandResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String
)