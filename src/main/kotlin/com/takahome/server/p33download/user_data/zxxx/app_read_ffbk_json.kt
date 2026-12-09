package com.takahome.server.p33download.user_data.zxxx

import com.dkn.common.acommon.log_warn
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.dcommon.listFilesAsList
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p33download.AppContext
import java.io.File

fun AppContext.app_read_ffbk_json(us: UserDataServiceIfc): String {
    /*

     */
    val uds = us// (app_ctx.userdata_service as UserDataServiceImplA)
    val bkdir = File(uds.curr_user_dir(), "Bookmark").makedirsIfNotExist()
    val datadir = bkdir// File(app_download_save_dir(), "data").makedirs_if_not_exists()
    val ffbkfile: File? = datadir
        .listFiles { f -> f.name.startsWith("firefox-bookmarks") && f.extension == "json" }
        .maxByOrNull { it.name }
    if (null == ffbkfile) {
        log_warn("warn31533 find not firefox-bookmarks")
        return "{}"
    }
    assert(ffbkfile != null) { "err39559" }
    val ctt = ffbkfile!!.readText()
    return ctt
}

fun UserDataServiceIfc.Companion.app_read_ffbk_file(): File? {
    /*

     */
//    val us = this
//    val uds = us// (app_ctx.userdata_service as UserDataServiceImplA)
    val userdir = AppDirLayout.curr.list_user_dir_last()
    val bkdir = File(userdir, "Bookmark").makedirsIfNotExist()
    val datadir = bkdir// File(app_download_save_dir(), "data").makedirs_if_not_exists()
    val ffbkfile: File? = datadir
        .listFilesAsList()
        .filter { f ->
            f.name.startsWith("firefox-")
                    && f.extension == "json"
        }
        .sortedWith(
            compareBy<File> { it.name }
                .thenBy { it.lastModified() }
        )
        .lastOrNull()
    if (null == ffbkfile) {
        log_warn("warn31533 find not firefox bookmarks json file")
        return ffbkfile
    }
    return ffbkfile
}
