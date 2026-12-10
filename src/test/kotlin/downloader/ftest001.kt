package downloader

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.printLines
import com.dkn.common.acommon.trimToNull
import com.dkn.dkmp.ytb.https_youtube_com_watch
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import com.takahome.server.p33download.ytdlp.video.videoDownloadSingleJson
import com.takahome.server.p33download.zetc.channel_tool.AtIdCmd
import com.takahome.server.p33download.zetc.channel_tool.InfoCmd
import com.takahome.server.p33download.zetc.channel_tool.VideoCmd
import com.takahome.server.p33download.zetc.channel_tool.downloadChannelVideoJsonData

fun ftest001() {

    /*

    dest-save-dir之中。
    这种临时保存目录， 也需要进行数据大小的维护。过期的删除。

     */

    var urls_a: List<String> = """
        

//-----------------------------------------------------------//


https://www.youtube.com/watch?v=kTcVDOV3iV8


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

            log_info("step95594 $idx/${urls2.size} cmd:$cmd")

            val downloader = YtdlpDownloaderIfc.default()
            when (cmd) {
                is VideoCmd -> {
                    runCatching {
                        val dr = downloader.videoDownloadSingleJson(cmd.yvid)
                        Pair(cmd, dr)
                    }.getOrNull()
                }

                is AtIdCmd -> {
                    val channel_url = cmd.atid
                    runCatching {
                        val dr = downloader.downloadChannelVideoJsonData(channel_url)
                            .NN("err72044")
                        Pair(cmd, dr)
                    }.getOrNull()
                }

            }


        }

    val lns = drs//.mapNotNull { it.getOrNull() }
        .map {
            "step18908 ${it.second.print_channelinfo()},${it.first}"
        }
        .printLines()

    log_info(lns)


}