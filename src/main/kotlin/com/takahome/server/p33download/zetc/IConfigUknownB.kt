package com.takahome.server.p33download.zetc

import com.dkn.common.acommon.EStartLevel
import com.dkn.z_taka_etc1.p42etc.old._dir_s_ytbscan

interface IConfigUknownB {
    val dev_cachefile_force_update get() = false

    val tmp_自动删除有问题文件 get() = false

    @Deprecated("")
    val repo_dir get() = _dir_s_ytbscan

    val run_level get() = EStartLevel.level200_normal
}