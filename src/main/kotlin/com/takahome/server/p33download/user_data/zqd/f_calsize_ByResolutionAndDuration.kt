package com.takahome.server.p33download.user_data.zqd

import com.dkn.jvm.dcommon.AT3
import com.dkn.z_taka_etc1.p42etc.old.Res1080
import com.dkn.z_taka_etc1.p42etc.old.Res360
import com.dkn.z_taka_etc1.p42etc.old.Res480
import com.dkn.z_taka_etc1.p42etc.old.Res720

fun f_calsize_通过分辨率和时间长度进行估算(res: Int, secs: Int): Long {
    /*
    1080p 3分钟 60MB 参考 用 40MB/分钟 计算
    720p 每分钟 20MB
    480p 每分钟 15MB/分钟
    360p 10MB/分钟

     */
    assert(res in listOf(Res1080, Res720, Res480, Res360))
    val r = when (res) {
        Res1080 -> 40.0
        Res720 -> 20.0
        Res480 -> 15.0
        Res360 -> 10.0
        else -> AT3.never()
    } * secs / 60
    return r.toLong()

}