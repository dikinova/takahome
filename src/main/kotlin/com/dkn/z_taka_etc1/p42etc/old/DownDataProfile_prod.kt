package com.dkn.z_taka_etc1.p42etc.old

import java.io.File

val PMODE_fixtime = 1
val PMODE_instant = 2
val prod_mode: Int
    get() {
        /*
        定时间启动是1
        周期T=6小时启动是2 但是会在首次运行app的时候也直接启动。
        //val prod_version = 1
        //2是用于调试prod profile

        这个模式已经暂时弃用。
         */
        return PMODE_instant
    }


val prod_S_prod_v100 by lazy {
    File("${path_mnt_s}/_DISC_S_/2025etc/prod_v100/")
}
val sdir_S_server_sdownload by lazy {
    File("${path_mnt_s}/_DISC_S_/ytb_download_server/sdownload")
}

val sdir_S_server_sdownload2 by lazy {
    File("${path_mnt_s}/_DISC_S_/ytb_download_server/sdownload2")
}

val sdir_H_ytb_H_download by lazy {
    File("${path_mnt_w_hot}/_DISC_H_BAK/ytb_h_download")
}

val sdir_R_ytb_download by lazy {
    File("${path_mnt_s_hot}/_DISC_R_BAK/ytb_download")
}

val sdirs_prod_simple2025_a by lazy {
    listOf(
//        sdir_prod_s_ytb_scan_videos,
        sdir_S_server_sdownload,
        sdir_S_server_sdownload2,
        sdir_H_ytb_H_download,
        sdir_R_ytb_download,
    )
}



