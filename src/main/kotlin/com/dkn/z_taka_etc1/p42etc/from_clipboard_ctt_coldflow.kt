package com.dkn.z_taka_etc1.p42etc

import com.dkn.dkmp.ytb.YtbUrlItem
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.ccommon.etc.GetClipboard
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

fun from_clipboard_ctt_coldflow(): Flow<YtbUrlItem> = flow {
    /*
    create a cold flow.
    从粘贴板获取文本。
    从浏览器拷贝的url是没有空格的 所以 如果内容两端有空格 则不发送数据

     */


    fun get_ctt() = GetClipboard.gettext()

    var lastctt: String = ""
    while (true) {
        delay(500L)
        var ctt = get_ctt()
        if (ctt.trim().isEmpty()) continue
        if (ctt.trim() != ctt) continue
        if (ctt == lastctt) {
//            去掉重复读取的内容
            continue
        } else {
            lastctt = ctt
        }
//        parse(ctt) ?: continue
        val item = parseYtbItemFromStrLine(ctt) ?: continue
        if (item.ytbid == null) continue

        log2_debug("emite clipboard get item: ${item.urlstr}")
        emit(item)

    }

}