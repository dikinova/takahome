@file:Suppress("SpellCheckingInspection", "KotlinConstantConditions", "IfThenToElvis")

package com.takahome.server.p30service.bookmark

import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.jvm.ytbtool.toYtbIdSimple


enum class FFBkTypeCode {
    FFBkTypeCode_url,
    FFBkTypeCode_folder,
    FFBkTypeCode_separator
    ;

    companion object {
        fun fromIndex(index: Int): FFBkTypeCode? {
            return entries.getOrNull(index - 1)
        }
    }
}


fun FFBookMarkItem.parse_yvid(): YtbIdSimple? {
    val ele = this
    val ytbid: YtbIdSimple? by lazy {
        parseYtbItemFromStrLine(ele.uri ?: "")
            ?.ytbid?.toYtbIdSimple()
    }
    return ytbid

}


fun filter_tag_start(obj: FFBookMarkItem, tag: String): Boolean {
    return obj.split_tag_tokens().any { it.startsWith(tag) }
}

val test_yvid by lazy { "ncmYqND278Q".toYtbIdJava() }


/*

这些类型标注很多都有问题？
https://github.com/json-path/JsonPath

You can use && and || to combine multiple predicates [?(@.price < 10 && @.category == 'fiction')] , [?(@.category == 'reference' || @.price > 10)].
You can use ! to negate a predicate [?(!(@.price < 10 && @.category == 'fiction'))].


 */