package com.takahome.server.p33download.zetc.channel_tool

import com.dkn.common.acommon.*
import com.dkn.dkmp.ytb.https_youtube_com_watch
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.download.ChannelVideoReqIfc
import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.download.PQueryListItem
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.takahome.server.p33download.AppContext
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.channel.channelListVideos
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleJson
import kotlin.system.exitProcess


/*
可以直接在IDEA IDE中启动。


 */
suspend fun main() {


    try {

        appPrepareForTest()

        f_DemoChannelTool_run()


//        ftest001()

        println("step28375 end ok")
//
        //该函数永远不会返回。
        exitProcess(0)

    } catch (e: Exception) {

        appLogger.error(null, e)


    } finally {

        println("step28375 step finally")

//        app_ctx.stop_all_schedulers()

        println("step28375 test end error")

        exitProcess(-333)

    }

}


val rate_limit_default_300KB = size_1KB * 300
val rate_limit_default_500KB = size_1KB * 500


fun AppContext.proxyOptStr(): String {
    val proxyOpt = when {
        appPara.http_proxy?.urlReplaceEnv() == null -> ""
        else -> "https_proxy=${appPara.http_proxy?.urlReplaceEnv()}"
    }
    return proxyOpt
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


@VintageByJim-MY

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
            val downloader = YtdlpDownloaderIfc.default()

            when (cmd) {
                is VideoCmd -> {
                    runCatching {
                        val dr = downloader.videoDownloadSingleJson(cmd.yvid)!!
                        Pair(cmd, dr)
                    }.getOrThrow()
                }

                is AtIdCmd -> {
                    val channel_url = cmd.atid
                    runCatching {
                        val dr = downloader.downloadChannelVideoJsonData(channel_url)
                            .NN("err36138")
                        Pair(cmd, dr)
                    }.getOrThrow()
                }

            }


        }

    val lns = drs//.mapNotNull { it.getOrNull() }
        .map { it.second.print_channelinfo() + ",${it.first}" }
        .printLines()

    log_info(lns)


}


fun YtdlpDownloaderIfc.downloadChannelVideoJsonData(channelAtId: String): DownResult? {
    ATAssert(channelAtId.startsWith("@")) { "err11348 bad AtId:$channelAtId" }
    val downloader = YtdlpDownloaderIfc.default()
    val dr: DownResult? = downloader.channelListVideos(
        object : ChannelVideoReqIfc {
            override val maxItems: Int = 11
            override val dateAfterNowDays: Int = 1000 * 1000
            override val channelId: String = channelAtId
            override var _rate_limit: Long
                get() = rate_limit_default_300KB
                set(value) {}
        })
        .getOrThrow()
        .shuffled()
        .take(10)
        .let { pits: List<PQueryListItem> ->
            ATAssert(pits.isNotEmpty()) { "err79035 $channelAtId" }
            var ok = false
            val dr = pits
                .mapNotNull { pit: PQueryListItem ->
                    //只要找到一个即可
                    if (ok) {
                        return@mapNotNull null
                    }
                    val dr = downloader.videoDownloadSingleJson(pit.id)
                    if (dr.ytb_channel_id != null) {
                        ok = true
                    }
                    dr
                }
                .sortedBy { it.ytb_channel_id?.length ?: 0 }
                .reversed()
                .firstOrNull()

            log_info(dr?.print_channelinfo() ?: "")
            dr


        }
    return dr
}