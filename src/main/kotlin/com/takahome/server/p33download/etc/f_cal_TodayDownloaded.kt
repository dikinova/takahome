package com.takahome.server.p33download.etc

import com.dkn.common.acommon.NN
import com.dkn.jvm.bcommon.file.scan.fetchMetadataIntoSFI
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.dkn.jvm.ytbtool.parse_dir_parts_from_dir_name
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.pgsql.FileFilterMySimple202609
import com.takahome.server.p33download.repo.IBagHasSomeMp4
import com.takahome.server.p35parser.etc.etc03.f_time_TodayZero_EpochMillis
import java.io.File

fun f_cal_TodayDownloaded(todayStart: Long): Long {
    return f_cal_Downloaded_fromSaveDir(todayStart)


    //    val (_, todaystart, todayend) = f_最近N天估算epochms数值(1, offset = offset).last()
    fun f_download_bytes(core: IBagHasSomeMp4): Long {
        return core.cc文件FAmp4.asSequence()
            .filter { it.sfi.mtime >= todayStart }
            .filter { f_cal_node_instanceOfFile(it.file) == appEnvInstance }
            .sumOf { it.length }
    }

//    val alldown = cores.sumOf { f_download_bytes(it) }
//    return alldown
}


fun f_cal_Downloaded_fromSaveDir(todayStart: Long? = null): Long {
    /*
    todayStart缺省值是自然日的起点时刻。

    原理是扫描 save-dir 从其中统计今日所下载的数据大小

    每隔10分钟扫描一次即可 固定间隔的执行即可



     */
    val todayStart = todayStart ?: f_time_TodayZero_EpochMillis()

    val suma = appDirLayout.work_save_dir
        .listSequence_WalkAllFilesAndDirs()
        .map { it.fetchMetadataIntoSFI() }
        .filter { (f, sfi) -> FileFilterMySimple202609.filter_sfi(f, sfi) }
        .filter { (it, sfi) -> f_cal_node_instanceOfFile(it) == appEnvInstance }
        .map { it.second }
        .filter { it.mtime >= todayStart }
        .sumOf { it.length }

    return suma


}

private fun f_cal_node_instanceOfFile(f: File): String? {
    return parse_dir_parts_from_dir_name(f.parentFile.name)
        .NN("err96827").m!!["i"]
}