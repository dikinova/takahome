package com.takahome.server.p33download.service

import com.dkn.common.acommon.log_debug
import com.dkn.common.acommon.log_info
import com.dkn.jvm.ytbtool.DirNameParts
import com.dkn.jvm.ytbtool.parse_dir_parts_from_dir_name
import com.github.houbb.heaven.util.util.RandomUtil
import com.takahome.server.p33download.ytdlp.video.app_RIdDigits
import com.takahome.server.p33download.ytdlp.video.app_RRndMax
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.pow

fun mp4_r_para_init(dirnameList: Sequence<String>): Long {
    /*
    搜索最近30天内创建的目录。

     */
//    val lmt = AtSys_ms - 30.days.inMillis
    val rv_max = (10.0.pow(app_RIdDigits).toLong())

    var tmpV = 1000L * app_RRndMax

    val dirMax = dirnameList
        .mapNotNull { parse_dir_parts_from_dir_name(it) }
        .sortedBy { it.ct }
        .toList()
        .takeLast(3000)
        .mapIndexed { idx, it: DirNameParts ->
            val dir = it
            if (idx <= 3) {
                log_debug("step14109 dir: ${it.dirname}")
            }
            val dp: DirNameParts = it//= parse_dir_parts_from_dir_name(dir.name)

            (dp.r?.absoluteValue ?: 0)

        }.maxOrNull() ?: 0

    tmpV = max(tmpV, dirMax)

    val r = (tmpV / app_RRndMax).let {
        if (it > rv_max / 2) {
            RandomUtil.random(1000, 3000).toLong()
        } else {
            it
        }
    }

//    parse_yid_from_filename_by_最后一个正则匹配区域()

    log_info("step14109 tmpV:$tmpV dirMax:$dirMax r:$r")
    return r + 1

}