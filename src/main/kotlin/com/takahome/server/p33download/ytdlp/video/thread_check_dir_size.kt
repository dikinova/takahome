@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.ytdlp.video

//import com.takahome.server.p33download.user_data.zqd.app_ssh_params_NN
import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.*
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.ccommon.learn_java.OpenCCExampleZqd
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT2.Companion.recordCnt
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.dkn.jvm.server.process.ProcessResult
import com.dkn.jvm.server.ssh.SSHCommandParamsIfc
import com.dkn.jvm.server.ssh.SSHExecuteResult
import com.dkn.jvm.server.ssh.SSHExecutor
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.download.*
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p33download.user_data.zqd.app_ssh_params
import com.takahome.server.p33download.ytdlp.IYtdlpDownloader
import kotlinx.coroutines.runBlocking
import java.io.File
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

fun IYtdlpDownloader.thread_周期统计检查打印目录大小(
    para: VideoParaIfc,
    downResult: DownResult,
    running_wref: WeakReference<AtomicBoolean>,
    call_back: (VideoParaIfc) -> Long
) {
    //    val logger_a = logger_a
    fun iprint_debug(s: String) = downResult.print_debug!!(s)
    fun String.also_append_dva_log(): String {
        iprint_debug(this)
        return this
    }

    data class Item(val time: Long, val dir_size: Long)

    fun job() {
        fun f_continue(): Boolean {
            val rb = running_wref.get()
            return rb != null && rb.get() && para._video_local_cache_dir.exists()
        }

        var last_size: Long = 0
        var last_time: Long = 0
        var id = 0

        val items = mutableListOf<Item>()
        val start_ms = AtSys.fepochMS()

        while (true) {
            if (!f_continue()) {
                break
            }
//            if (f_continue()) {
            thread_sleep(if (app_is_prod) 60.seconds else 20.seconds)
            val nowms = AtSys.fepochMS()
            val dir_size = call_back(para)
            ATAssert(dir_size >= 0) { "err72848" }
            if (dir_size < 1024 * 10 && nowms - start_ms > 60.seconds.inWholeMilliseconds) {
                logger_a.log("step45719 very small dir. ${para._remote_dir}".also_append_dva_log())
            }
            val netrate = ((dir_size - last_size).toDouble() / ((AT3.fepochMS() - last_time + 1).toDouble() / 1000))
                .toLong().coerceAtLeast(0)
            logger_a.log(
                ("step50851 " +
                        "th_cnt:${_th_print_cnt.get()}, " +
                        "loop:${id}, " +
                        "dirsize:${dir_size.WTS_}, " +
                        "netrate:${netrate.WTS_} byte/s, ").also_append_dva_log()
            )
            last_size = dir_size
            last_time = AT3.fepochMS()
            id += 1

            if (true) {
                val span = 5.minutes
                val now = AtSys.fepochMS()
                items.add(Item(time = now, dir_size = dir_size))
                while (true) {
                    if (items.size <= 3 || items.first().time > now - span.inWholeMilliseconds * 2) {
                        break
                    } else {
                        items.removeFirst()
                    }
                }

                val warn_文件夹数据增长太慢 = items.asSequence()
                    .filter { it.time < now - span.inWholeMilliseconds }
                    .lastOrNull()?.let {
                        val last = items.last()
                        val netrate = (last.dir_size - it.dir_size).toDouble() / (last.time - it.time) * 1000
                        netrate < 1024 / 8 //平均网速小于1kbps
                    } ?: false

                if (warn_文件夹数据增长太慢) {
                    prevent_too_often(report_last, 30.minutes) {
                        //这个原来是logwarn 但后来发现用户是无所作为的必要。应该改成info级别的日志。
                        log_info(
                            ("step79881 dir size increase too slow. " +
                                    "yvid:${para.yvid} dir:${para._remote_dir}").also_append_dva_log()
                        )
                    }
                } else {
                    log_debug("step61938 dir size checked.".also_append_dva_log())
                }
            }

        }
        _th_print_cnt.getAndAdd(-1)
    }

    _th_print_cnt.getAndAdd(1)
    thread(start = true, isDaemon = true) { job() }

}


fun String.to_simplified_chinese(): String {
    val nname = OpenCCExampleZqd.traditionalToSimplified(this)
    return nname

}


fun f_log_only_once(state: AtomicBoolean, s: Any) {
    if (state.get().not()) {
        state.set(true)
        recordCnt(s).log_info()
    } else {
        AT3.do_nothing()
    }
}

fun SSHExecuteResult.toProcessResult(): ProcessResult {
    return ProcessResult(
        cmd_id = this.commandId,
        uuid = this.commandId.toString(),
        command = this.command,
        code = when {
            this.success -> 0
            else -> this.exitCode ?: -1
        },
        stdout = this.stdout,
        stderr = this.stderr
    )
}


fun linux_local_cal_dirsize(ddir: File): Long {
    /*
    linux系统中 通过 du命令 获取目录的size大小
     */
    val cr = CmdRunnerIfc.defaultCmdRunner
    val pr = cr.run_process_b(cmd = cal_dir_size_cmd(ddir.toString()))
    AT2.assert_(pr.code_ok)
    return pr.stdout.cal_dir_size_parse()

}

fun String.cal_dir_size_parse() = this.trim().split("""\s""".toRegex()).first().toLongOrNull() ?: 0

fun cal_dir_size_cmd(dir: String): String {
    /*
    缺省输出是 1M这样的 或者是 1234 其实单位是KB
    使用-b选项是输出单位是Byte
     */
    return """ cd "$dir" && du . -d0 -b """
}

fun print_ssh_remotedir_size(dir: String): Long {

    return runBlocking {
        /*
        打印的结果示范内容
        711124  .

         */
        val sshParams = app_ssh_params
        when {
            sshParams != null -> {
                SSHExecutor.execute(object : SSHCommandParamsIfc by sshParams {
                    override val command: String
                        get() = cal_dir_size_cmd(dir)
                })
                    .stdout.cal_dir_size_parse()
            }

            else -> {
                linux_local_cal_dirsize(dir.toFile())
//                appCtx.cmdRunner.run_process_b(cmd = cal_dir_size_cmd(dir), verbose = false)
//                    .stdout.cal_dir_size_parse()
            }
        }


    }


}

suspend fun ssh_simple_run(cmd: String, params: SSHCommandParamsIfc): SSHExecuteResult {
    return SSHExecutor.execute(
        object : SSHCommandParamsIfc by params {
            override val command: String
                get() = cmd

        })
}


private val report_last = AtomicLong(0)


val Mp4HeaderSizeLmt: Int
    get() {
        //用于截取mp4文件的头部字节 用来简单验算数据的准确性
        return 1024 * 2
    }

val _th_print_cnt = AtomicInteger()//记录线程数量。核查是否存在bug。


fun prt_localdir(para: VideoParaIfc): Long {
    val allsize = para._video_local_cache_dir.listFiles()
        .filter { it.isFile }
        .sumOf { it.length() }
    return allsize
}


fun write_request_json_file(req: VideoParaIfc, cmd_ytb: String, dr: DownResult) {
//            if v创建request文件 := True:
    val id_original = req.yvid
    val json = JSON.toJSONString(req)
    val attach = """
@==@
#后面附加的cmd内容是方便使用

$cmd_ytb
            """.trimIndent().trim()
    val millis = (dr.start_epoch * 1000).toLong()
//            此处必须使用 id-original 是为了跟yt-dlp本身的下载路径的配置保持一致。
    val tf = File(req._video_local_cache_dir, "_request_${millis}_[${id_original}].json")
    tf.parentFile.mkdirs()
    tf.writeText("${json}\n\n${attach}")
}


/*
    计算 每日额度，作为此次任务的总额度。
    获得所有的vid
    根据MKK 计算new vid


总结

Kotlin 没有原生 A | B 联合类型。

可以用 Any + when（快速）

或 函数重载（更直观）

或 sealed class/interface（更类型安全，推荐做法）



 */


fun f_set_result_from_yij(result: DownResult, yij: YtbInfoJsonJava) {
    ATAssert(yij.duration >= 0) { "err80056 " }
    yij.channel = yij.channel?.trimToNull()
        ?.to_normalized_filename_v2026()
        ?.take(channel_title_lmt)

    result.ytb_channel_id = yij.channel_id
    result.ytb_channel_name = yij.channel
    result.ytb_duration = yij.duration
    result.ytb_info_json = yij
}


fun setDownResultStatusType(
    err: String,
    downResult: DownResult
): DownResultStatusType {
    return when {

        ErrAccCookiesInvalid in err -> {
            recordCnt(TakaServerLogEvent.v2230_DownErr09AccountInvalid)
            DownResultStatusType.Err09AccountInvalid
        }

        ErrSign_Keyword in err -> {
            recordCnt(TakaServerLogEvent.v2230_DownErr10SignIn)
            DownResultStatusType.Err10SignIn
        }

        ErrJoinChannel_Keyword in err -> {
            recordCnt(TakaServerLogEvent.v2230_DownErr12JoinChannel)
            DownResultStatusType.Err12JoinChannel
        }

        ErrFormatNotAvailable_Keyword in err -> {
            recordCnt(TakaServerLogEvent.v2230_DownErr14Format)
            DownResultStatusType.Err14FormatNotAvailable
        }

        ErrHttp403_Keyword in err -> {
            recordCnt(TakaServerLogEvent.v2230_DownErr16Http403)
            DownResultStatusType.Err16Http403
        }

        ErrVideoUnavailable_Keyword in err -> {
            recordCnt(TakaServerLogEvent.v2230_DownErr18VideoNotAvailable)
            DownResultStatusType.Err18VideoNotAvailable
        }

        else -> {
            recordCnt(TakaServerLogEvent.v2230_DownErr99Etc)
            f_dw_check_error_hints(err, downResult)
            DownResultStatusType.Err99Etc
        }
    }
}


