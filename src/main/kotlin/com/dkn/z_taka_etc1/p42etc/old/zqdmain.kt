package com.dkn.z_taka_etc1.p42etc.old

import com.dkn.common.acommon.ISysBase
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.dcommon.build_atsys_demo1
import com.dkn.jvm.ytbtool.parse_CListMD_to_channel_pairs_simple_b
import com.takahome.server.p33download.load_resfile_as_str
import com.takahome.server.p33download.user_data.zqd.f_calsize_通过分辨率和时间长度进行估算


private val cids_202509_AI美图_1080_BB: Map<String, YtbChannelInfo> by lazy {

    load_resfile_as_str("testa/channels_beauty2.adoc").parse_CListMD_to_channel_pairs_simple_b()
        .associateBy { it.id }
        .also {
            it.values.forEach {
                it.resolution = Res1080
                it.maxFilesize = f_calsize_通过分辨率和时间长度进行估算(res = Res1080, secs = 60 * 6) //size_1MB * 200
            }
        }

}


fun main2() {

    ISysBase.curr = ISysBase.build_atsys_demo1()


    val tss = cids_202509_AI美图_1080_BB



    println("大家好 ${tss.size}")


}
