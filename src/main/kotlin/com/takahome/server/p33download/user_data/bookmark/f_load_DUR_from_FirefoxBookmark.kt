package com.takahome.server.p33download.user_data.bookmark

import com.dkn.jvm.server.ssh.L
import com.takahome.server.p30service.bookmark.FFBKServiceBIfc
import com.takahome.server.p33download.DownUrlsRes
import com.takahome.server.p33download.appPara


fun f_load_DUR_from_Firefox书签文件(): Pair<List<DownUrlsRes>, FFBKServiceBIfc> {

    /*
要确保顺序按照 优先级从高到底的排序
所以必须提前将yvid拆开成单个对象？

首先可以防止yvid重复。
确保每个yvid只会有一个res数值。

     */
//    val us = app_ctx.userdata_service
    val logger = L.logger_download_user
//    logger.debug("step25031 begin parse bookmark file $file")
    val ffbk_serv: FFBKServiceBIfc = FFBKServiceBIfc.curr

    val userResDefault = appPara.resType()!!

    val vrlist = ffbk_serv.ytbIds
        .asSequence()
        .map { yvid ->
            DownUrlsRes(
                urls = yvid.to_ytb_https_video_url(),
                res = (yvid.folder_resolution ?: userResDefault).res,
                tagAudio = ffbk_serv.checkTagAudio(yvid)
            )
        }.toList()

    logger.debug("step25031 end parse bookmark file:${ffbk_serv.file}")
    return Pair(vrlist, ffbk_serv)

}