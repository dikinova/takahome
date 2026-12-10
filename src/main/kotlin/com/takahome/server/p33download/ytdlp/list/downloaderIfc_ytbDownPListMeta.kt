package com.takahome.server.p33download.ytdlp.list

import com.dkn.common.acommon.NN
import com.dkn.jvm.bcommon.appIsProd
import com.dkn.jvm.bcommon.assure_dir_exists
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.user_data.parser.fdown_plist
import com.takahome.server.p33download.user_data.zxxx.asFilenameDropLastNExts
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType.Companion.toVideoResType
import com.takahome.server.p33download.ytdlp.YtdlpDownloaderIfc
import java.io.File

fun YtdlpDownloaderIfc.ytb_down_PListMeta() {
    /*
    因为用户的文件可能存在格式错误，而这个函数执行并不会特别耗时间，故放在最前面执行 便于尽早发现问题。
    避免在程序运行期间出现问题而影响执行。

    遍历用户List目录 获取 plist.md文件数据
     */
    val limit = when {
        appIsProd -> Int.MAX_VALUE
        else -> 1
    }


    val dir_lista = AppDirLayout.curr.list_user_dir_last()
        .let { File(it, "zetc/cat_list_a") }

    val lista_files: List<File> = if (dir_lista.exists()) {
        dir_lista.assure_dir_exists()
            .listSequence_WalkAllFilesAndDirs()
            .filter { it.isFile && it.name.endsWith("plist.md") }
            .toList()
    } else {
        emptyList<File>()
    }


    val files = appCtx.userdata_service.plist_files() + lista_files

    files.forEach { plist_file: File ->
        val res: Int =
            parse_map_from_dirlike_name(
                plist_file.name.asFilenameDropLastNExts(2)
            )["r"]?.toInt() ?: (appPara.resolution)

        val rese = res.toVideoResType().NN("err20523 $res").res

        fdown_plist(file = plist_file, res = rese, limit = limit)

    }

}