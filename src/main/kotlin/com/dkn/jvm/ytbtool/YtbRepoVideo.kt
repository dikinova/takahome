package com.dkn.jvm.ytbtool

import java.io.Serializable

data class YtbRepoVideo(
    val yid: String,
    val src目录: YtbRepoDItem?,
//    ?是什么内容
    val src文件: List<YtbRepoDItem>,
    var metajson: YtbMetaJson? = null,
): Serializable {

}