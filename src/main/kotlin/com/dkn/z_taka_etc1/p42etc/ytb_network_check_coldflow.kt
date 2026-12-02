package com.dkn.z_taka_etc1.p42etc

import com.dkn.dkmp.etc.WebsiteUrlItem
import com.dkn.jvm.bcommon.NetworkUtil
import com.dkn.jvm.bcommon.log2_debug
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

fun ytb_network_check_coldflow(websites: List<WebsiteUrlItem>, delayms: Long): Flow<Pair<Boolean, String?>> =
    flow {
        /*
        返回null表示正常
        返回其他值都是错误信息
         */



        assert(delayms >= 0 && websites.isNotEmpty())

        while (true) {
            val ctt = NetworkUtil.check_url_items(websites)
            if (ctt.size == websites.size) {
                log2_debug("step98452 emit network ok")
                emit(Pair(true, null))
            } else {
                val msg = websites.map { it.urlstr to ctt.containsKey(it.urlstr) }
                    .map { kv -> "${kv.first}:${if (kv.second) "ok" else "broken"}" }
                    .joinToString("\n")
                log2_debug("step44154 emit network bad $msg")
                emit(Pair(false, msg))
            }
            delay(delayms)
        }
    }