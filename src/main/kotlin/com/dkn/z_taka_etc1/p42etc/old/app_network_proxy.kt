package com.dkn.z_taka_etc1.p42etc.old

import java.io.File

val path_mnt_q = "/mnt/q"
val path_mnt_s by lazy { "/mnt/s" }
val path_mnt_s_hot by lazy { "/mnt/s_hot" }
val path_mnt_w_hot by lazy { "/mnt/w_hot" }

@Deprecated("")
val _dir_s_ytbscan get() = File("/mnt/s/_DISC_S_/ytb_scan")

