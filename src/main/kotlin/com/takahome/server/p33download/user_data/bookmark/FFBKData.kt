package com.takahome.server.p33download.user_data.bookmark

import com.dkn.dkmp.etc.FFBookMarkItem


class FFBKData(
    val all: List<FFBookMarkItem>,
    val L5bks: Set<FFBookMarkItem>,
    val L4bks: Set<FFBookMarkItem>,
    val L3bks: Set<FFBookMarkItem>,
    val L2bks: Set<FFBookMarkItem>,
    val L1bks: Set<FFBookMarkItem> = emptySet(),
    val nonebks: Set<FFBookMarkItem> = emptySet(),
    val Res480bks: Set<FFBookMarkItem>,
    val Res720bks: Set<FFBookMarkItem>,
    val Res1080bks: Set<FFBookMarkItem>,

    ) {

    val L5yidset = fidset(L5bks)
    val L4yidset = fidset(L4bks)
    val L3yidset = fidset(L3bks)
    val L2yidset = fidset(L2bks)


    private fun fidset(a: Set<FFBookMarkItem>): Set<String> {
        return a.map { it.tmpYtbItem!!.ytbid!! }.toSet()
    }

    var ResEtcbks: Set<FFBookMarkItem> = setOf()


    /*

all是全集。
    全部都是能解析出 ytbid 的元素
    uri 都是https开头




     */

    /*

     */
    companion object {
        val YtbRes_tag = "_res"
    }

}