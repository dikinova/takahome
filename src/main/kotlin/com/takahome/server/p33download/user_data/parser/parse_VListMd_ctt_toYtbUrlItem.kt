package com.takahome.server.p33download.user_data.parser

import com.dkn.common.acommon.trimToNull
import com.dkn.dkmp.ytb.YtbUrlItem
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType

fun parse_VListMd_ctt_toYtbUrlItem(
    ctt: String,
    res: VideoResolutionType?,
    log_msg: String? = ""
): List<YtbUrlItem> {
    /*

     */
    val lines: List<String> = ctt//.readText(Charsets.UTF_8)
        .lines()
        .mapNotNull { it.trimToNull() }
        .filter { parseYtbItemFromStrLine(it)?.ytbid != null }

    val vids: List<YtbUrlItem> = lines.mapNotNull { line ->
        /*
            此处 各种外部文件的读取 都要考虑到格式错误，并且进行适当的兼容和错误忽略
            包容一些外部错误 可以进行提醒和警告。
             */
        val r = parseYtbItemFromStrLine(line)
        val ok = (r != null && !r.ytbid.isNullOrEmpty())
        if (!ok) {
            AT2.log_warn("step92920 ignore bad url. ln:$line ${log_msg}")
        }
        if (ok) {
            r.folder_res = res
            r
        } else {
            null
        }
    }
    return vids
}