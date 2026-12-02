package com.takahome.server.p33download.service

import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域_old
import java.io.File

fun File.is_ytb_repo_meta_info_json(): Boolean {
    val r = parse_yid_from_filename_by_最后一个正则匹配区域_old(name) != null &&
            name.startsWith("_meta").not() &&
            name.endsWith(".info.json")
    return r

}