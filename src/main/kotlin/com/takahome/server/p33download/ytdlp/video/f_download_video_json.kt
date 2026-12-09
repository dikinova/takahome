package com.takahome.server.p33download.ytdlp.video

import com.dkn.jvm.ytbtool.download.DownResult
import com.dkn.jvm.ytbtool.download.VideoParaIfc
import com.dkn.jvm.ytbtool.download.VideoParaSimpleA
import com.takahome.server.p30service.etc.app_work_save_dir
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import java.io.File

fun YtdlpDownloaderIfc.videoDownloadSingleJson(yvid: String, destDir: File? = null): DownResult {
    val destDir = destDir ?: app_work_save_dir()
    //得到视频的简单信息
    val sap = VideoParaSimpleA(
        yvid = yvid,
        dest_dir = destDir,
        skip_download_video = true,
        // dump json
        dump_json = true,
        channel_id = "NA",
        ytb_resolution = "480",
        maxsize = VideoParaIfc.maxsize_default_3G,
        ignore_msg_dir = true,
    )

    val dres: DownResult = YtdlpDownloaderIfc.default().videoDownloadSingle(
        para = sap,
    )

    return dres
}