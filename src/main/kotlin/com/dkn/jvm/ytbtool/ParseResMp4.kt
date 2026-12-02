@file:Suppress("NullChecksToSafeCall")

package com.dkn.jvm.ytbtool


import com.dkn.common.acommon.trimToNull


data class ParseResMp4(val title: String, val yvid: String, val ext2: String?) {

    fun base_part(): String {
        assert(!yvid.startsWith("["))
        return "${title}[$yvid]"
    }

    fun is_normal_规范的mp4名称(): Boolean {
        return title.trim().isNotEmpty() && yvid.toYtbIdJava().is_yvid
                && (ext2 == null || ext2.trimToNull() == null)
    }
}