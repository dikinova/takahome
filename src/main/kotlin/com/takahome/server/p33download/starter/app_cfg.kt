@file:Suppress("FunctionName", "PropertyName", "SpellCheckingInspection", "LocalVariableName")

package com.takahome.server.p33download.starter


import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.bcommon.appIsProd
import com.takahome.server.p33download.appCtx


val cache30_file_version: String
    get() {
        /*
         //有时候cache文件格式变动 可以修改v1版本号，重新生成文件。
         */
        return "V5"
    }


val _dev_tmp_bad_keywords:List<String> by lazy {
    val r = """

TXCaOWI
wB2YdQAxRNpJ
Q2Lx6Xt17l2aE
78T0dMO6VP9Z      
1OzfhOtzln3t
9VITajuRJZSoHo
4fnoqv9t2fmPcikPS7
3wTOHjt7Efh
0I6naJ6ACVGI0
29WppyhWO5c

    """.trimIndent().trim().lines()
        .mapNotNull { it.trimToNull() }
        .filter { it.isNotBlank() }
        .filter { !it.startsWith("#") && !it.startsWith("//") }
        .take(0)
        .toList()



     emptyList<String>()


}


fun user_fulldownload_视频数量限制_全量下载频道内视频时的限制(): Int {
    return if (appIsProd) {
        appCtx.userdata_service.user_config().downloadPhrases.first { it.name == "M" }
            .v_count!!

    } else {
        1
    }
}


val full_download_maxfilesize = "500M"
val full_download_dateafter_days = 365 * 3

val UC_油管学英语 = "UCw_v6pn-tQxBwATFjlv7FiQ"
val UC_看美剧学英文 = "UCpdvrVa9kXAfZ1x5ttFNt0g"



