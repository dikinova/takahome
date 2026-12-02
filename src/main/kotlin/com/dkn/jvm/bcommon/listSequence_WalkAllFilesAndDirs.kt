package com.dkn.jvm.bcommon

import java.io.File

fun File.listSequence_WalkAllFilesAndDirs(): Sequence<File> {
    /*
    返回值 包括this 目录本身
     */
    require(this.isDirectory) { "err78053 bad dir. $this " }
    val rootDir = this
    return rootDir
        .walk()
        .asSequence()// 递归遍历所有层级
}