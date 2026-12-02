@file:Suppress("FunctionName")

package com.dkn.common.acommon

import kotlinx.io.files.Path
import kotlinx.serialization.json.Json

inline fun String.trimToNull(): String? {
    if (this.trim().isBlank()) {
        return null
    }
    return this.trim()
}

// only idea, may not work yet.
fun String.trimToSingleLine(sep: String = " "): String {
    /*
    https://youtrack.jetbrains.com/issue/KT-56865
     */
    return trim().splitToSequence("""\s*[\n\r]+\s*""".toRegex())
        .filter(String::isNotBlank)
        .joinToString(sep)
}

fun <T> T?.call_on_null(cb: () -> T?): T? {
    if (this == null) {
        return cb()
    }
    return this
}


inline fun AT_fail(msg: Any? = null): Nothing = AtSys.fail(msg)

inline fun <T> T?.NN(msg: String? = null): T {
    if (this == null) {
        AT_fail(msg ?: "err53871 NN ERROR")
    }
    return this
}

inline fun <T> T?.NN(cb: (() -> String)): T {
    if (this == null) {
        return this.NN(cb())
    }
    return this
}

inline val <T> T?.NN get() = this.NN()

inline fun String.removeDoubleQuotes(): String {
    return this.replace("\"", "")
}

inline fun String.is_all_lowercase(): Boolean {
    return this.lowercase() == this
}

inline fun String.wrapDoubleQuotes(): String {
    return '"' + this + '"' //""" "$this"  """.trim()
}

val String.WDQ_ get() = this.wrapDoubleQuotes()

inline fun String.toKPath(): Path {
    return kotlinx.io.files.Path(this)
}


val ktx_json_oneline = Json {
    /*
    这个json生成的是单行json 没有换行符号
     */
    explicitNulls = false  // 字段缺失视为 null。json中如果某字段缺失 则作为null处理。
    ignoreUnknownKeys = true
    //有时候字段在kt中有缺省值 而json中是null值。此时需要该字段进行自动适配。
    coerceInputValues = true
    //无论是否缺省值 都输出该字段
    encodeDefaults = true
    allowTrailingComma = true

    //为了保证一行的数据
    prettyPrint = false

    /*
    如何让kotlinx.serialization.json.JsonKt.Json支持一些json5的特性呢 比如注释 多行文本等
     */

}

val ktx_json_pretty = Json(ktx_json_oneline) {
    //为什么以前不加入这个配置？
    prettyPrint = true


}