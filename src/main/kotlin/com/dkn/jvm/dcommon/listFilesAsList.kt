package com.dkn.jvm.dcommon

import java.io.File

fun File.listFilesAsList(): List<File> {
    //不会递归子目录。
    return this.listFiles()?.asList() ?: emptyList()
}

fun File.listFilesAsSequence(): Sequence<File> {
    //不会递归子目录。
    return this.listFilesAsList().asSequence()
}