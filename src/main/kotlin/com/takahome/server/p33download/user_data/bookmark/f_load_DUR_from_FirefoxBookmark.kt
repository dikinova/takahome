package com.takahome.server.p33download.user_data.bookmark

import com.dkn.common.acommon.AtLogger
import com.dkn.jvm.server.ssh.L
import com.takahome.server.p30service.bookmark.FirefoxBKServiceBIfc
import com.takahome.server.p33download.DownUrlsRes
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType
import java.io.File


fun loadDurListFromFirefoxJsonFile(): Pair<List<DownUrlsRes>, File?> {

    /*
要确保顺序按照 优先级从高到底的排序
所以必须提前将yvid拆开成单个对象？

首先可以防止yvid重复。
确保每个yvid只会有一个res数值。

     */
//    val us = app_ctx.userdata_service
    val logger = L.logger_download_user
//    logger.debug("step25031 begin parse bookmark file $file")
    val ffbk_serv: FirefoxBKServiceBIfc = FirefoxBKServiceBIfc.curr

    val userResDefault: VideoResolutionType = appPara.videoResType()!!

    val durList = ffbk_serv.ytbIds
        .asSequence()
        .map { yvid ->
            DownUrlsRes(
                urls = yvid.to_ytb_https_video_url(),
                res = (yvid.folderResolution ?: userResDefault).res,
                tagAudio = ffbk_serv.checkTagAudio(yvid)
            )
        }.toList()

    AtLogger.debug { ("step25031 end parse bookmark file:${ffbk_serv.file}") }
    return Pair(durList, ffbk_serv.file)

}