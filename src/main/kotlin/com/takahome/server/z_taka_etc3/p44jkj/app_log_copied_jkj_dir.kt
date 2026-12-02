package com.takahome.server.z_taka_etc3.p44jkj

import com.dkn.jvm.bcommon.makedirsIfNotExist
import java.io.File

val app_log_copied_jkj_dir: File
    get() {
        val r = File(app_jkj_target_dir(), "log")
            .makedirsIfNotExist()
            .also { assert(it.exists()) { "err93019" } }
//        .makedirs_if_not_exists()
        return r
    }