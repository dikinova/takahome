package com.takahome.server.p33download.zetc.channel_tool

import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.printLines
import com.dkn.common.acommon.size_1KB
import com.dkn.common.acommon.trimToNull
import com.dkn.dkmp.ytb.https_youtube_com_watch
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.download.ChannelVideoReqIfc
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.takahome.server.p33download.AppContext
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.channel.channelListVideos
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleJson

val rate_limit_default_300KB = size_1KB * 300
val rate_limit_default_500KB = size_1KB * 500


fun AppContext.proxyOptStr(): String {
    val proxyOpt = when {
        appPara.http_proxy?.urlReplaceEnv() == null -> ""
        else -> "https_proxy=${appPara.http_proxy?.urlReplaceEnv()}"
    }
    return proxyOpt
}

suspend fun main() {

    app_prepare_for_test()

    f_DemoChannelTool_run()

}

sealed interface InfoCmd

data class AtIdCmd(val atid: String) : InfoCmd {

    override fun toString(): String {
        return "atid=$atid"
    }
}

data class VideoCmd(val yvid: String) : InfoCmd {
    override fun toString(): String {

        return "yvid=$yvid"
    }
}

fun f_DemoChannelTool_run() {

    /*
    todo 应该将结果保存到一个临时数据文件中。
    dest-save-dir之中。
    这种临时保存目录， 也需要进行数据大小的维护。过期的删除。

     */

    var urls_a: List<String> = """
        

//-----------------------------------------------------------//



//--------------------------
 





        
        
    """.trimIndent()
        .lines()
        .mapNotNull { it.trimToNull() }
        .filter { !(it.startsWith("//")) }
        .filter { !it.startsWith("cid=") }
        .filter { !it.startsWith("UC") }
        .toList()


    val urls2: List<InfoCmd> = urls_a.map { ln ->

        when {
            ln.startsWith(https_youtube_com_watch) -> {
                val pr = parseYtbItemFromStrLine(ln)!!
                VideoCmd(pr.ytbid!!)

            }

            ln.startsWith("@") -> AtIdCmd(ln)
            ln.startsWith("https://") && "@" in ln -> {
                AtIdCmd("@" + ln.split("@")[1])
            }

            else -> AT3.never("err20376 $ln")
        }

    }


    val drs: List<Pair<InfoCmd, DownResult>> = urls2
        .mapIndexedNotNull { idx, cmd: InfoCmd ->

            log_info("step95594 $idx/${urls2.size} cmdobj:$cmd")

            when (cmd) {
                is VideoCmd -> {
                    runCatching {
                        val dr = YtdlpDownloaderIfc.default().videoDownloadSingleJson(cmd.yvid)!!
                        Pair(cmd, dr)
                    }.getOrNull()
                }

                is AtIdCmd -> {
                    val channel_url = cmd.atid
                    runCatching {
                        val dr = f_test_download_channel_video_json_data(channel_url)
                        Pair(cmd, dr)
                    }.getOrNull()
                }

            }


        }

    val lns = drs//.mapNotNull { it.getOrNull() }
        .map { it.second.print_channelinfo() + ",${it.first}" }
        .printLines()

    log_info(lns)


}


fun f_test_download_channel_video_json_data(channel_AtId: String): DownResult {
    assert(channel_AtId.startsWith("@"))
    val dr = YtdlpDownloaderIfc.default().channelListVideos(
        object : ChannelVideoReqIfc {
            override val channel_id: String
                get() = channel_AtId
            override var _rate_limit: Long
                get() = rate_limit_default_300KB
                set(value) {}
        })
        .getOrThrow()
        .shuffled()
        .take(10)
        .let { pits ->
            assert(pits.isNotEmpty()) { "err79035 $channel_AtId" }
            var ok = false
            val dr = pits
                .mapNotNull { pit ->
                    if (ok) {
                        return@mapNotNull null
                    }
                    val dr = YtdlpDownloaderIfc.default().videoDownloadSingleJson(pit.id)!!
                    if (dr.ytb_channel_id != null) {
                        ok = true
                    }
                    dr
                }
                .sortedBy { it.ytb_channel_id?.length ?: 0 }
                .reversed()
                .first()

            log_info(dr.print_channelinfo())
            dr


        }
    return dr
}