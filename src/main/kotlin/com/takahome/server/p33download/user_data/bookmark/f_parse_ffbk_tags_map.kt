package com.takahome.server.p33download.user_data.bookmark

import com.dkn.jvm.ytbtool.YtbIdJava
import com.takahome.server.p30service.bookmark.FirefoxBKServiceBIfc


typealias YvidTagMap = Map<YtbIdJava, Set<String>>

fun f_parse_ffbk_tags_map(): YvidTagMap {
    /*
    运行过程会占用较多内存，但运行结果的内存占用较小。
     */
    val ffbk_servb = FirefoxBKServiceBIfc.curr// get_FFBKServiceB()
    val tkmap = ffbk_servb.ytbIds.map { yvid ->
        yvid to ffbk_servb.getTags(yvid).toSet()
    }.toMap()

    return tkmap
}


/*


 */