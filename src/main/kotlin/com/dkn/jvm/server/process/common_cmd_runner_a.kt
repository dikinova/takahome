@file:Suppress("IfThenToSafeAccess")

package com.dkn.jvm.server.process

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.random_number_str
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.listFilesAsSequence
import com.github.houbb.heaven.util.util.RandomUtil
import com.takahome.server.p33download.jobs.inMillis
import org.buildobjects.process.ProcBuilder
import java.io.File
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration.Companion.hours

private val _cmdid_tmp = AtomicLong(0)

private val _cmdid_runner = AtomicLong(1000)


interface CmdRunnerIfc {

    fun run_process_b(
        cmd: String,
        verbose: Boolean = true,
        encoding: String? = null,
        timeoutMillis: Long = Long.MAX_VALUE,
        onNonZeroRetCodeThrowExp: Boolean = false,
        logFile: File? = null,
        sleepAfter: Long = 200,

    ): ProcessResult {
        /*
        https://github.com/fleipold/jproc
       使用临时文件保存cmd 这个会更新文件，读写数据到磁盘。
       临时文件是home目录下。
       */
        var stdout: String = ""
        var stderr: String = ""
        var exitCode: Int = errcode_default

        val cmdid = _cmdid_runner.getAndIncrement()
        val uuid = "C" + RandomUtil.randomNumber(7)
        //注意！！kotlin的变量优先级细节！！ 局部变量居然可以遮盖函数变量！！非常人性化。
        val cmd = cmd.trim()

        fun String.append_log_file(): String {
            val s = this
            if (logFile != null) {
                logFile.appendText("$s\n\n")
            }
            return s
        }

        val msg10 = "step77144 start cmd $cmdid $uuid: \n$cmd".append_log_file()
        if (verbose) {
            appLogger.debug(msg10)
        }

        val cfile = getTmp_cmdfile()
        cfile.writeText(cmd)

        val procBuilder = ProcBuilder("/bin/bash")
            .withArgs(cfile.absolutePath)
            .withTimeoutMillis(timeoutMillis)

        if (!onNonZeroRetCodeThrowExp) {
            procBuilder.ignoreExitStatus()
        }

        val result = procBuilder.run()
        stdout = result.outputString
        stderr = result.errorString
        exitCode = result.exitValue

        val pr = ProcessResult(
            cmd_id = cmdid,
            command = cmd,
            uuid = uuid,
            code = exitCode,
            stdout = stdout,
            stderr = stderr
        )

        val pre = "=".repeat(10)
        val msg16 = "step51514 end cmd ${cmdid} ${uuid}: " +
                "\n${pre} rcode:\n${pr.code}" +
                "\n${pre} out:\n${pr.stdout}" +
                "\n${pre} err:\n${pr.stderr}" +
                "\n${pre}"
        msg16.append_log_file()

        if (verbose) {
            appLogger.debug(msg16)
        }

        if (sleepAfter > 0) {
            Thread.sleep(sleepAfter)
        }

        return pr
    }

    val errcode_default get() = -999

    companion object {

        val defaultCmdRunner by lazy {
            /*
            之所以必须 by lazy
            是为了方便可以进行必要的参数配置，比如tmp目录的设置
             */
            object : CmdRunnerIfc {}
        }

        fun getTmp_cmdfile(): File {
            /*
            使用 user.home/tmp 作为临时文件的目录
            并且会自动删除多余和过多的文件

             */
            val h24 = 24.hours// 1000 * 60 * 60 * 24
            val now = AtSys_now_ms//System.currentTimeMillis()
            val mss = now + h24.inMillis
            val tmpdir: File = AT3._tmp_dir//.makedirs_if_not_exists()
            val Prefix = "mycmd-dkn"

            val id = _cmdid_tmp.getAndIncrement()
            if (id % 1000 == 0L) {
                /*
                用于周期性的删除过期的多余的sh文件
                 */
                tmpdir.listFilesAsSequence()
                    .filter { f ->
                        val name = f.name
                        val oka = f.isFile && name.startsWith(Prefix)
                        val okb by lazy {
                            val delms = name.split(".")[0]
                                .split("_")[1]
                                .toLong()
                            delms < now
                        }
                        oka && okb
                    }
                    .forEach { f ->
                        f.deleteIgnoreError()
                    }
            }

            //防止多线程 意外情况下的重复
            val rndstr = random_number_str(6)
            return File(tmpdir, "${Prefix}_${mss}_${rndstr}.tmp")
        }
    }
}


/*

kotlin项目 使用三方库实现 执行系统命令启动其他工具的功能。
使用 org.buildobjects.process.ProcBuilder

要求在stdout或者stderr产生输出的时候 马上调用回调函数。
在命令执行之前，将命令全文保存到临时文件中，然后再用 /bin/bash执行这个脚本文件。

脚本的临时文件调用函数 fun getTmp_cmdfile(): File 来生成（这个函数已经完成，直接调用即可）。

data class ProcessResult2(
    val cmd_id: Long,
    val cmd_uuid: String,
    val code: Int,
)

    fun run_process_c(
        //这是命令
        cmd: String,
        //这是产生的标准输出的每一行的内容进行的回调
        onStdout: (String) -> Unit,
        onStderr: (String) -> Unit,
        verbose: Boolean = true,
        cmd_uuid: String?=null,
        encoding: String? = null,
        //这是执行的超时时间
        timeoutMillis: Long = Long.MAX_VALUE,
        //是否在执行进程退出非0的时候抛出异常
        onNonZeroRetCodeThrowExp: Boolean = false,
        //是否在执行完成之后sleep一定的时间
        sleepAfter: Long = 200,
    ): ProcessResult2 {
        //todo 实现这个函数

    }




 */


/*

java项目中
org.buildobjects.process.ProcBuilder.withOutputConsumer应该如何使用 能否给出示例代码



 */


