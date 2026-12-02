package com.takahome.server.p33download.repo

import com.takahome.server.p30service.etc.appDirLayout
import java.io.File

interface IBuildRepoCorePara2026 {
    val scan_dirs: List<File> //get() = listOf()
    fun fs_cachefile(scan_dir: File): File =
        File(appDirLayout.work_cache_dir, cache30_fname(scan_dir))

    fun log_info(s: Any) = com.dkn.common.acommon.log_info(s)
}