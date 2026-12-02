package org.example.project.p50view_model

import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.file.name_match_exts
import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域_old
import java.io.File

fun mp4file_base_title(f: File): String {
    assert(f.name_match_exts(ext_mp4))
    val yvid = parse_yid_from_filename_by_最后一个正则匹配区域_old(f.name)!!
    return f.name.take(f.name.indexOf(yvid) - 1)
}