package com.takahome.server.p33download.user_data.bookmark.etc

import com.dkn.dkmp.etc.BmkTag
import com.dkn.dkmp.etc.FFBookMarkItem
import com.takahome.server.jcommon.UserResItemJava

interface OLDFirefoxBookmarkServiceIfc {

    fun getitem(yvid: String): FFBookMarkItem?

    val all_url_items: List<UserResItemJava>

    val all_tags: List<BmkTag>

    val L5bks: Set<FFBookMarkItem>
    val L4bks: Set<FFBookMarkItem>
    val L3bks: Set<FFBookMarkItem>
    val L2bks: Set<FFBookMarkItem>

}