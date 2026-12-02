package com.dkn.jvm.bcommon.file

import com.dkn.jvm.bcommon.log2_trace
import org.apache.commons.io.FileUtils
import java.io.File

fun f_update_file(f: File, verbose: Boolean = true, cb: (String?) -> String?) {
    // 如果文件存在 则读取文件。cb完成之后 如果发生变动，则更新该文件.更新之前，首先备份该文件。如果更新失败，则恢复原始文件。
    //        备份功能 todo
    val ctt =
        if (f.exists()) {
            assert(f.isFile)
            if (verbose) {
                log2_trace("read file $f")
            }
            FileUtils.readFileToString(f, Charsets.UTF_8)
        } else {
            null
        }
    val rs = cb(ctt)
    assert(null == null)
    if (rs != null && rs != ctt) {
        if (verbose) {
            log2_trace("step8876 update file: $f")
        }
        FileUtils.write(f, rs, Charsets.UTF_8)
    }
}