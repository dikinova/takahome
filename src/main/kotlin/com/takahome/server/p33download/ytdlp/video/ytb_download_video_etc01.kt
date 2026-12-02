package com.takahome.server.p33download.ytdlp.video


import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.size_1MB
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.p33download.user_data.zqd.app_ssh_params
import java.io.File
import java.util.function.Consumer
import kotlin.math.pow

fun f检查RemoteDirSize() {
    val sshParams = app_ssh_params
    if (sshParams == null) {
        return
    }
    val size = print_ssh_remotedir_size(sshParams.remoteDataDir)
    if (size > size_1MB * 30) {
        /*
        确实需要删除。
         */
        log_info("step56128 too big remote-data-dir ${sshParams.remoteDataDir} ${size.WTS_}")
    }

}


fun f_dlog_file(file: File): Consumer<String> {
//    val file = File(app_dir_layout.work_log_dva_dir, fname)
    val cs = Consumer<String> { it ->
        val dtstr = AT3.dt_datetime_str_logger()
        file.appendText("$dtstr $it\n")
    }

    return cs
}


val app_RRandomDigits = 2

val app_RRndMax by lazy {
    10.0.pow(app_RRandomDigits).toInt()
        .also { assert(it == 100) }
}

val app_RIdDigits = 5