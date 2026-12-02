package com.dkn.jvm.bcommon

import java.io.File

// 如果当前file是目录，则第一个元素就是自身。直到返回最顶层目录.
fun File.all_parent_dirs(): Sequence<File> = sequence {

    val f = this@all_parent_dirs
    if (f.isDirectory) {
        yield(f)
    }

    var d = f.parentFile
    while (true) {
        if (d == null) {
            break
        }
        yield(d)
        d = d.parentFile
    }
}