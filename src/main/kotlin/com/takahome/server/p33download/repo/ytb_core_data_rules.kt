@file:Suppress("ReplaceSizeCheckWithIsNotEmpty")

package com.takahome.server.p33download.repo

import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONWriter
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.YtbRepoDItem
import java.io.File


fun f_infojson_metafile(infoj_pri: YtbRepoDItem): File {
    val metajsonname = "_simple_[${infoj_pri.iv}].meta.json"
    val mf = File(infoj_pri.file.parentFile, metajsonname)
    return mf
}

fun f_infojson_write_metafile(infoj_pri: YtbRepoDItem) {
    val ytbinfojson: YtbInfoJsonJava = YtbInfoJsonJava.parse_from_ytb_infojson_file(infoj_pri.file)
    val ymj = YtbMetaJson(
        yvid = infoj_pri.iv,
        ypid = null,
        name = ytbinfojson.title,
        has_playlist_idx = null,
        ytb_info_json = ytbinfojson
    )

    val jsonstr = JSON.toJSONString(
        ymj,
        JSONWriter.Feature.PrettyFormat
    )

    f_infojson_metafile(infoj_pri).writeText(jsonstr)
}


