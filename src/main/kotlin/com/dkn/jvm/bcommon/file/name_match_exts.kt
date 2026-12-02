package com.dkn.jvm.bcommon.file

import java.io.File

/**
 * 检查文件名称是否匹配特定扩展名之一。
 * exts参数必须都是小写。
 *
 */
fun File.name_match_exts(vararg exts: String): Boolean {
    assert(!this.extension.contains("."))
    assert(exts.all { it == it.lowercase() })
    return exts.any { e -> this.extension.lowercase() == e }
}