package com.takahome.server.p30service.etc

import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.dcommon.AT2
import java.io.File


val appDirLayout get() = AppDirLayout.curr

fun work_cache_dir() = AppDirLayout.curr.work_cache_dir
fun work_dir(): File = AppDirLayout.curr.work_dir
fun app_workdir_subdir_(s: String) = File(work_dir(), s).makedirsIfNotExist()
fun app_work_tmp_dir() = app_workdir_subdir_("tmp")
fun app_work_links_dir() = app_workdir_subdir_("ytb_links")


fun app_work_data_dir(): File = app_workdir_subdir_("data")
fun app_work_report_dir(): File = app_workdir_subdir_("report")


fun app_download_save_dir_(dname: String): File {
    //            dname!!
    val d = File(app_work_save_dir(), dname).makedirsIfNotExist()
    AT2.assert_(d.exists()) { "err56681 data dir not found. $d" }
    return d

}

fun app_work_save_tmp_dir(): File = app_download_save_dir_("tmp")


fun app_work_save_dir(): File {
    return AppDirLayout.curr.work_save_dir
}

val app_work_log_dir: File by lazy {
    AppDirLayout.curr.work_log_dir
}

val app_plist_dir: File by lazy {
    File(app_work_data_dir(), "plist").makedirsIfNotExist()
}
