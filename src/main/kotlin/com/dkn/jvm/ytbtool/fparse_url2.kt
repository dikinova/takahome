package com.dkn.jvm.ytbtool

import com.dkn.jvm.dcommon.AT3
import java.net.URL

fun parseUrlParasB(ctt: String): List<Pair<String, String>>? {
    /*
    todo 为什么自己写？没有标准的函数做这个吗？

     */
    return URL(ctt).query
        ?.split("&")
        ?.map {
            val ss = it.split("=");
            if (ss.size != 2) AT3.never("err27029 $ss $ctt");
            Pair(ss[0], ss[1])
        }
}

fun fparse_url_query(ctt: String): Map<String, String> {
    return URL(ctt).query
        ?.split("&")
        ?.map {
            val ss = it.split("=");
            if (ss.size != 2) AT3.never("err27029 $ss $ctt");
            Pair(ss[0], ss[1])
        }?.toMap() ?: emptyMap()
}