package com.takahome.server.p33download.ytdlp.video

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.size_1GB
import com.dkn.dkmp.ytb.YtbCtt
import com.dkn.dkmp.ytb.YtbCtt.ytb_url_demo_moyun
import com.dkn.dkmp.ytb.YtbCtt.ytb_url_demo_music_guoqin
import com.dkn.dkmp.ytb.YtbCtt.ytb_url_demo_see_you_again2024
import com.dkn.jvm.bcommon.wrapAsList
import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.download.VideoParaIfc
import com.dkn.jvm.ytbtool.download.VideoParaSimpleA
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.takahome.server.p30service.etc.app_work_save_dir
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import java.io.File

fun YtdlpDownloaderIfc.videoDownloadSingleSimpleA(
    yvid: String,
    ytb_resolution: String = "480",
    dest_dir: File = app_work_save_dir(),
//    autoCleanDownloadedAfter: Boolean,
): DownResult {
    val sap = VideoParaSimpleA(
        yvid = yvid,
        dest_dir = dest_dir,//app_download_save_dir(),
        channel_id = "NA",
        ytb_resolution = ytb_resolution,
        maxsize = VideoParaIfc.maxsize_default_3G,
//        localCacheDir = work_cache_dir(),
//        remote_dir = app_ssh_params.remoteDataDir,
        ignore_msg_dir = true,

    )
    log_info("step23297 testurl download start. url:${sap.url}")

    val dres: DownResult = YtdlpDownloaderIfc.default().downloadVideoBatch(
        paras = sap.wrapAsList(),
        v下载总字节额度 = size_1GB,
//        _autoCleanAfterDownloaded = autoCleanDownloadedAfter,
//        nhandler = object : IVNameHandler {},
    ).getOrNull(0).NN("err65872")
    val dresok = dres.ok
    return dres

}

val Demo_PList: String
    get() {
        return "PLQOa26lW-uI81v3bYDjmahPluc8Sx6qjv"
    }

fun ytb_yid_autotest_yid_random(n: Int): List<String> {
    /*
        val ytb_url_demo_moyun = "https://www.youtube.com/watch?v=gf6v59c5yuY"
val ytb_url_demo_see_you_again2024 = "https://www.youtube.com/watch?v=8ezhD4uLRQY"
val ytb_url_demo_guoqin = "https://www.youtube.com/watch?v=IJqR_9GXDR4"
     */
//        val a = AT.fepochSecs_double().toInt() % 3
    val ids = listOf(
        *YtbCtt.ytb_yid_ppps.toTypedArray(),
        *YtbCtt.yid_test_2026.toTypedArray(),
        ytb_url_demo_moyun,
        ytb_url_demo_see_you_again2024,
        ytb_url_demo_music_guoqin,

    ).shuffled()
        .map {
            parseYtbItemFromStrLine(it)!!.ytbid!!
        }
    return ids.take(n)
}


/*



        val yij = YtbInfoJson.parse_from_infojson_file(infofile)





yt-dlp \
    --no-progress --ignore-config --continue --no-cache-dir --windows-filenames  --cookies-from-browser firefox --socket-timeout 120 --limit-rate 204K --retries 20  \
     --proxy "socks5://192.168.0.80:7890"  \
     \ \
            --part --max-filesize 5000M --write-description --write-info-json   \
--write-thumbnail   \
 --output "/mnt/ss/_DISC_S_/2025etc/prod_v100/%(id)s/[%(playlist_index)s]-%(title).120B.[%(id)s].%(ext)s"   \
--format "bestvideo*[ext=mp4][filesize<=5000M]+bestaudio[ext=m4a][filesize<=5000M]/best[ext=mp4][filesize<=5000M]"  \
 --format-sort "res:480" \
            "https://www.youtube.com/watch?v=GPiB9Z8izQE"

-------------------------------

yt-dlp -j --write-info-json --skip-download "https://www.youtube.com/watch?v=xxxx"


-j
write* 都关掉
--skip-download
output format format-sort都关掉

yt-dlp \
    --no-progress --ignore-config --continue --no-cache-dir --windows-filenames  --cookies-from-browser firefox --socket-timeout 120 --limit-rate 204K --retries 20  \
     --proxy "socks5://192.168.0.80:7890"  \
     \ \
            --part --max-filesize 5000M    \
   \
 -j --skip-download \
 \
            "https://www.youtube.com/watch?v=GPiB9Z8izQE"


yt-dlp使用 -j skip-download参数打印的数据太多了 我希望打印一些简单的重要数据 有什么命令吗



 */