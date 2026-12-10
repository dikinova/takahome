@file:Suppress("FunctionName")

package com.takahome.server.p33download.ytdlp.list

//import com.takahome.server.p33download.user_data.zqd.app_ssh_params_NN
import com.dkn.common.acommon.AtLogger
import com.dkn.common.acommon.call_on_null
import com.dkn.common.acommon.log_debug
import com.dkn.common.acommon.trimToNull
import com.dkn.common.acommon.wrapDoubleQuotes
import com.dkn.jvm.bcommon.log2_trace
import com.dkn.jvm.server.ssh.ProcessResultIfc
import com.dkn.jvm.server.ssh.SSHCommandParamsIfc
import com.dkn.jvm.server.ssh.SSHExecutor
import com.dkn.jvm.server.ssh.bashScriptSshKillProcess
import com.dkn.jvm.ytbtool.download.PListParaIfc
import com.dkn.jvm.ytbtool.download.PQueryListItem
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.service.YtdlpService
import com.takahome.server.p33download.user_data.zdkn.appSshParams
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.video.f_trim_NoNeedHeadLines
import com.takahome.server.p33download.ytdlp.video.toProcessResult

fun YtdlpDownloaderIfc.plistListVideos(
    freq: PListParaIfc
): Result<List<PQueryListItem>> {
    /*


     */

    val cmd = with(freq) {
        """
        $bashScriptSshKillProcess
        $base_cmd_ \
            $plist_cmd_ \
            ${url.wrapDoubleQuotes()}
            
        """.trimIndent().trim()

    }

    val prcs: ProcessResultIfc = YtdlpService.curr.ytdlpRunWithRedisLock(
        rdsClient = appCtx,
//        hostKey = appCtx.redisHostKey,
        info = ""
    ) {
        val sshParams = appSshParams
        when {
            sshParams != null -> {
                SSHExecutor.execute(
                    object : SSHCommandParamsIfc by sshParams {
                        override val command: String
                            get() = cmd

                    })
                    .toProcessResult()
            }

            else -> {
                appCtx.cmdRunner.run_process_b(cmd = cmd, verbose = false)
            }
        }

    }

    val jstr = f_trim_NoNeedHeadLines(prcs)

    val vits: List<PQueryListItem> = jstr.trim()
        .lineSequence()
        .mapNotNull { line ->
            val ln = line.trimToNull().call_on_null {
                log_debug("warn77650 bad line ${freq.url} ln:$line")
                null
            }
            ln
        }
        .map { ln -> PQueryListItem.parse_item(ln) }
        .filterNotNull()
        .toList()

    AtLogger.trace { "step70659 out: ${prcs.stdout} $vits" }
//    log2_trace()

    return Result.success(vits)


}