package com.dkn.z_taka_etc1.p80ui_kmp.demo01

import com.dkn.dkmp.ytb.UserResItem
import kotlinx.serialization.Serializable

typealias MyItem = UserResItem

@Serializable
data class MyItemOLD(
    val id: Int,
    val title: String,
    val date: String,  // 可以用 String，或者使用 kotlinx.datetime 的 LocalDateTime
    val description: String? = null
)