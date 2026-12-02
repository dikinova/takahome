package com.dkn.jvm.ccommon.etc

import com.takahome.server.p33download.zetc.ConfigUnknownCIfc

fun f_linux_7zcmd(cfg: ConfigUnknownCIfc, iv: String): String {
    val d = cfg.workdir_subdir_tmp
    val z7name = cfg.s_name_meta7z(iv)
//                            todo 目录应该使用双引号 防止空白字符?
//    return """ 7z a -bd -mx0 -t7z $d/${z7name} $d/*.webp $d/*.jpg   """.trim()
//    return """ 7z a -xr"!.7z" -bd -mx0 -t7z $d/${z7name}   """.trim()
//    return """ 7z a -bd -mx0 -t7z $d/${z7name} $d -xr"!*.7z"    """.trim()
//    return """ 7z a -bd -mx0 -t7z $d/${z7name} $d -xr!*.7z    """.trim()
    return """ 7z a -xr!*.7z -bd -mx3 -t7z $d/${z7name} $d/*     """.trim()

    /*
    -xr"!descript.ion"

4.2 排除 后缀 多个文件
不打包 txt 和 exe 后缀的文件

"C:\Program Files\7-Zip\7z.exe" a t1.zip p95test -xr!*.txt -xr!*.exe


     */
}