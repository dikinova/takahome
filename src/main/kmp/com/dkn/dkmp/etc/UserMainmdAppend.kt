package com.dkn.dkmp.etc

import com.dkn.common.acommon.removeDoubleQuotes
import kotlinx.serialization.Serializable

@Serializable
class UserMainmdAppend(
    val version: String,
    val url: String,
    val title: String? = null,
    val tags: String? = null,
    val tags2: String? = null,
) {
//    private val parts: Set<@ValidPart String> = HashSet()


    fun totoml(): String {
        tmptest@ run {
            check("${null}" == "null")
        }

//        todo keywords需要更多处理？ 合并为一行？
        val r = """
            
version="$version"
url="${url.removeDoubleQuotes()}"
title="${title.orEmpty().removeDoubleQuotes()}"
tags="${tags.orEmpty().removeDoubleQuotes()}"            
            
        """.trimIndent().trim()

        return r

    }

}