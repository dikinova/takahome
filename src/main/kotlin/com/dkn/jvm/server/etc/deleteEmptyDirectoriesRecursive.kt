package com.dkn.jvm.server.etc

import java.io.File

fun deleteEmptyDirectoriesRecursive(root: File) {

    assert(root.exists() && root.isDirectory) { "err75437" }

    // 从最深层的目录开始处理
    root.walkBottomUp()
        .filter { it.isDirectory }  // 只处理目录
        .forEach { dir ->
            if (dir == root) {
                return@forEach
            }
            // 检查目录是否为空（排除 . 和 ..）
            val fs = dir.listFiles()
            if (fs == null || fs.isEmpty()) {
//                println("删除空目录: ${dir.absolutePath}")
                dir.delete()
            }
        }
}