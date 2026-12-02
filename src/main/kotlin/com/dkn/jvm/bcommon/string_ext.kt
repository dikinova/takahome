package com.dkn.jvm.bcommon

import ch.qos.logback.core.util.MD5Util
import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONWriter
import java.io.File
import java.net.URL

fun <T> T.toJsonStringPretty_fastjson2(prettyFormat: Boolean = true): String {
    /*
    这个跟kotlinx-serilization的兼容性如何？

     */
    val json = JSON.toJSONString(
        this,
        if (prettyFormat)
            JSONWriter.Feature.PrettyFormat else JSONWriter.Feature.LargeObject,
        JSONWriter.Feature.LargeObject,
        //避免将某些字段的首字母大小写转换的问题
        JSONWriter.Feature.FieldBased,
    )
    return json
}



fun <T> List<T>.toJavaArrayList(): ArrayList<T> {
    return ArrayList<T>(this).apply {
    }
}






fun String.toURL(): URL? {
    fun parse(s: String): URL? {
        try {
            val url: URL = URL(s)
            log2_trace(url.getPath() + "?" + url.getQuery())
            return url
        } catch (e: Exception) {
            return null
        }
    }

    return parse(this)

}

fun String.toMd5HexStringLower(): String {
    val mu = MD5Util()
    return mu.asHexString(mu.md5Hash(this)).lowercase()
}




fun String.toFile() = File(this)