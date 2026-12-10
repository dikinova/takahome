package com.takahome.server.p33download.user_data.parser

import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p33download.DownUrlsRes
import com.takahome.server.p33download.user_data.zxxx.asFilenameDropLastNExts
import java.io.File

fun vlistLoadDurList(us: UserDataServiceIfc): List<DownUrlsRes> {
    /*
     按照文件名称的自然顺序排序
     */
    val user_dir = (us).curr_user_dir()

    var fs = File(user_dir, "Video")
        .listFilesAsList()

    return fs.sortedBy { it.name }
        .filter { it.name.endsWith("vlist.md") }
        .map { file ->
            DownUrlsRes(
                urls = file.readText(Charsets.UTF_8),
                res = parse_map_from_dirlike_name(
                    file.name.asFilenameDropLastNExts(2)
                )["r"]!!.toInt()
            )
        }

}