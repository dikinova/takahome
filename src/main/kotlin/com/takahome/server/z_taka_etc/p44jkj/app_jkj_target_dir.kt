package com.takahome.server.z_taka_etc.p44jkj

import com.dkn.jvm.bcommon.appIsProd
import com.dkn.z_taka_etc.p42etc.old.path_mnt_q
import java.io.File

fun app_jkj_target_dir(): File {
    val file = if (appIsProd) {
        File("/mnt/jkj_incoming/YT_EVERYDAY/")
//        File("${prod_ss_base}/_DISC_S_/2025etc/jkj_tmp/")
    } else {
        File("${path_mnt_q}/_tmp_/_ytb_dev/")
    }
    assert(file.isDirectory && file.exists()) { "err20362 not exists. file:$file" }

    return file
}