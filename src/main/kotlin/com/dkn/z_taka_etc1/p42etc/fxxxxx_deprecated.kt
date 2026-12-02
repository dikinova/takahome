package com.dkn.z_taka_etc1.p42etc

import com.dkn.jvm.bcommon.log2_info
import com.dkn.z_taka_etc1.p42etc.old.chalib_2025
import com.takahome.server.p33download.pojo.ChanId
import com.takahome.server.p33download.user_data.para_down100_chanid_lmt

@Deprecated("")
fun fxxxxx_deprecated() {
    val cids: List<ChanId> = chalib_2025.cids_cats_map202509a.keys
        .shuffled()
        .let {
            assert(it.isNotEmpty()) { "err33047" }
            //目前的channel太多 很多数据都浪费了 可以考虑在此截取一部分 节省带宽。
//            it.take((it.size / 3).coerceAtLeast(1))
            it

        }
        //这个take 主要是临时使用的。
        .take(para_down100_chanid_lmt())
        .map { ChanId(it) }


    val plids: List<String> = listOf(
        chalib_2025.plistids_202509_news_plist
    )
        .flatMap { it.keys }
        .shuffled()
        .take(para_down100_chanid_lmt())

    log2_info("step13479 实际使用数量 cids:${cids.size} plids:${plids.size}")
}