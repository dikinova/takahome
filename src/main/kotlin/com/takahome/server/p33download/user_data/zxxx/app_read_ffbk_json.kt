package com.takahome.server.p33download.user_data.zxxx

import com.dkn.common.acommon.log_warn
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.dcommon.listFilesAsSequence
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p33download.AppContext
import java.io.File

fun AppContext.app_read_ffbk_json(): String {
    val ffbkfile: File? = UserDataServiceIfc.app_read_ffbk_file()
    if (null == ffbkfile) {
        log_warn("warn31533 find not firefox-bookmarks")
        return "{}"
    }
    val ctt = ffbkfile.readText()
    return ctt
}

fun UserDataServiceIfc.Companion.app_read_ffbk_file(): File? {
    /*

     */
    val us = UserDataServiceIfc._curr
//    val userDir = AppDirLayout.curr.list_user_dir_last()
    val bkDir = File(us.curr_user_dir(), "Bookmark").makedirsIfNotExist()
    val datadir = bkDir// File(app_download_save_dir(), "data").makedirs_if_not_exists()
    val ffbkFile: File? = datadir
        .listFilesAsList()
        .filter { f ->
            f.name.startsWith("firefox-")
                    && f.extension == "json"
        }
        .sortedWith(
            compareBy<File> { it.name }
                .thenBy { it.lastModified() }
        )
        //获取最新的json文件
        .lastOrNull()

    if (null == ffbkFile) {
        log_warn("warn31533 find not firefox bookmarks json file")
        return null
    }
    return ffbkFile
}
