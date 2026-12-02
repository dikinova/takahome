package com.takahome.server.p30service.pgsql

import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.bcommon.file.scan.ScanFilesFilterDIfc
import java.io.File

fun filesSeqSimple202609(vararg dirs: File): Sequence<Pair<File, SimpleFileItem>> {
    /*
    这个大型目录的扫描过程，很可能抛出IO exception
    此时就直接退出整个流程。如此处理是安全的 并没有明显的后果。
     */
    require(dirs.isNotEmpty()) { "err28243" }
    val scaner = ScanFilesFilterDIfc.build_simple_filter(*dirs)
    return scaner.walk_files()
        .filter() { (file, sfi) ->
            FileFilterMySimple202609.filter_sfi(file, sfi)
        }

}