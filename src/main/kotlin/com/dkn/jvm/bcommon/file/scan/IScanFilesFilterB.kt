package com.dkn.jvm.bcommon.file.scan

import com.dkn.jvm.bcommon.old.app_loggerOLD
import org.slf4j.Logger
import java.io.File
import java.time.Duration

interface IScanFilesFilterB {

    val scan_dir: File

    val find_cmd_cons: String get() = ""
    val timeoutMillis: Long get() = Duration.ofMinutes(60).toMillis()

    fun file_filter(item: SimpleFileItemJava): Boolean = true

    val log: Logger get() = app_loggerOLD

    /*
    仅仅用于记录日志使用，控制记录日志的频次。
     */
    val dev_log_base: Int get() = 10000


    companion object {
        fun build_simple_filter(dir: File): IScanFilesFilterB {

            return object : IScanFilesFilterB {
                override val scan_dir
                    get() = dir

            }
        }
    }


}