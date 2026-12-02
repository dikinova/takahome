package com.takahome.server.p33download.user_data.bookmark

import com.dkn.jvm.ytbtool.YtbIdJava
import com.takahome.server.p30service.bookmark.FFBKServiceBIfc


typealias YvidTagMap = Map<YtbIdJava, Set<String>>

fun f_parse_ffbk_tags_map(): YvidTagMap {
    /*
    运行过程会占用较多内存，但运行结果的内存占用较小。
     */
    val ffbk_servb = FFBKServiceBIfc.curr// get_FFBKServiceB()
    val tkmap = ffbk_servb.ytbIds.map { yvid ->
        yvid to ffbk_servb.getTags(yvid).toSet()
    }.toMap()

    return tkmap
}


/*
kotlin中 某个Set<MyObj> 现在希望取出Set中的特定obj 可以直接取出吗

 */