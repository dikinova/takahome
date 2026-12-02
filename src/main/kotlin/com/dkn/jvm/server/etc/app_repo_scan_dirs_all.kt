package com.dkn.jvm.server.etc

import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.z_taka_etc1.p42etc.old.sdir_S_server_sdownload2
import com.dkn.z_taka_etc1.p42etc.old.sdirs_dev_simple2025_all_c
import com.dkn.z_taka_etc1.p42etc.old.sdirs_prod_simple2025_a
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p30service.etc.app_work_save_dir
import java.io.File

fun app_repo_scan_dirs_all(): List<File> {

    when {
        true -> {

            val layout = AppDirLayout.curr
            return layout.repos_dirs + listOf(layout.work_save_dir)


        }

        else -> {
            return if (app_is_prod) {
                sdirs_prod_simple2025_a + listOf(app_work_save_dir())
            } else {
//        sdirs_dev_simple2025_a + listOf(download_dest_dir_v100_202509())
                val a = sdirs_dev_simple2025_all_c + listOf(app_work_save_dir())
                val b = listOf(sdir_S_server_sdownload2) + listOf(app_work_save_dir())
                b
            }.reversed()
                .also { dirs ->
                    // elements must be unique
                    assert(dirs.toSet().size == dirs.size) { "err36157 $dirs" }
                    assert(dirs.all { it.exists() }) { "err58370 $dirs" }
                }
        }
    }


}