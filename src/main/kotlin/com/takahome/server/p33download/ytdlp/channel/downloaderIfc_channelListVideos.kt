package com.takahome.server.p33download.ytdlp.channel

import com.dkn.common.acommon.log_trace
import com.dkn.common.acommon.wrapDoubleQuotes
import com.dkn.dkmp.ytb.IYtbChannelInfo
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.server.ssh.ProcessResultIfc
import com.dkn.jvm.server.ssh.SSHCommandParamsIfc
import com.dkn.jvm.server.ssh.SSHExecutor
import com.dkn.jvm.server.ssh.bashScriptSshKillProcess
import com.dkn.jvm.ytbtool.download.ChannelVideoReqIfc
import com.dkn.jvm.ytbtool.download.PQueryListItem
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.pojo.ChanId.Companion.toChanId
import com.takahome.server.p33download.service.YtdlpService
import com.takahome.server.p33download.user_data.zdkn.appSshParams
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.video.f_trim_NoNeedHeadLines
import com.takahome.server.p33download.ytdlp.video.toProcessResult

fun YtdlpDownloaderIfc.channelListVideos(
    req: ChannelVideoReqIfc
): Result<List<PQueryListItem>> {

    log_trace("step40085 24")
//        val cha: YtbChannelInfo? = chalib_2025.all_channels[req.channel_id]
    val cha: IYtbChannelInfo? = appCtx.userdata_service.channel_lib()[req.channel_id.toChanId()]
    val cmd: String = with(req) {
        """
# ${cha?.toSimpleStr()}
${bashScriptSshKillProcess}
$base_cmd_ \
    $channel_cmd_ \
    ${url.wrapDoubleQuotes()} 
            
        """.trimIndent().trim()

    }

    log_trace("step40085 37")

    val prcs: ProcessResultIfc = YtdlpService.curr.ytdlpRunWithRedisLock(
        rdsClient = appCtx,
//        hostKey = appCtx.redisHostKey,
        info = ""
    ) {

        val sshParams = appSshParams
        when {
            sshParams != null -> {
                val rp = SSHExecutor.execute(
                    object : SSHCommandParamsIfc by sshParams {
                        override val command: String
                            get() = cmd

                    })
                val prcs = rp.toProcessResult()

                prcs
            }

            else -> {
                appCtx.cmdRunner.run_process_b(cmd = cmd, verbose = false)

            }
        }


    }

    log_trace("step40085 52")
    val jstr = f_trim_NoNeedHeadLines(prcs)
    val vits: List<PQueryListItem> = jstr.trim()
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { PQueryListItem.parse_item(it) }
        .filterNotNull()
        .toList()

    appLogger.trace("step40085 out: {} {}", prcs.stdout, vits)

    vits.forEach { it.channel_id = req.channel_id }

    //log item
    AT2.recordCnt(TakaServerLogEvent.v2167_ChannelSearchVideoOk)

    return Result.success(vits)

}