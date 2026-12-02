package com.takahome.server.p30service.web.etc


/*

 kotlin写一个函数，传入参加是目录a 文件个数限制b 文件字节限制c 单个文件最久保存时间d

 在目录a内 递归子目录的方式查找所有文件 按照文件mtime降序排列
 如果文件个数超过b 或者 文件字节汇总超过c 或者某个单个文件的创建时间超过限制d
 则将多余的文件删除

 每小时循环检查。

 */

import com.dkn.common.acommon.size_1GB
import com.dkn.jvm.dcommon.AT3
//import com.dkn.common.acommon.ytb.bitesReversal
import java.io.File
import java.time.Duration

fun cleanDirectoryFiles(
    directory: File,
    maxTotalBytes: Long = size_1GB * 1000,
    maxFileCount: Int = Int.MAX_VALUE,
    maxFileAge: Duration = Duration.ofDays(400),
    delEmptyDir: Boolean = false,
) {
    require(directory.isDirectory) {
        "err95299 不是有效目录: ${directory.absolutePath}"
    }

    require(maxFileCount >= 0) {
        "maxFileCount 不能小于 0"
    }

    require(maxTotalBytes >= 0) {
        "maxTotalBytes 不能小于 0"
    }

    val now = System.currentTimeMillis()
    val maxAgeMillis = maxFileAge.toMillis()

    // 递归获取所有普通文件
    val files = directory
        .walkTopDown()
        .filter { it.isFile }
        .toList()
        .sortedByDescending { it.lastModified() } // mtime 新 -> 旧

    var totalBytes = 0L
    var keptFileCount = 0

    fun println(s: String) {}

    for (file in files) {

        val fileAge = now - file.lastModified()

        // 单个文件超过最大保存时间
        if (fileAge > maxAgeMillis) {
            println("删除过期文件: ${file.absolutePath}")
            file.delete()
            continue
        }

        // 超过文件数量限制
        if (keptFileCount >= maxFileCount) {
            println("删除超出数量限制的文件: ${file.absolutePath}")
            file.delete()
            continue
        }

        // 超过总字节限制
        if (totalBytes + file.length() > maxTotalBytes) {
            println("删除超出总大小限制的文件: ${file.absolutePath}")
            file.delete()
            continue
        }

        // 保留
        totalBytes += file.length()
        keptFileCount++
    }

    if (delEmptyDir) {
        // 删除已经变空的子目录
        directory
            .walkBottomUp()
            .filter { it.isDirectory && it != directory }
            .forEach { dir ->
                if (dir.listFiles()?.isEmpty() == true) {
                    dir.delete()
                }
            }
    }
}

fun reverseBitsFile(inputFile: File, outputFile: File) {
    inputFile.inputStream().use { input ->
        outputFile.outputStream().use { output ->

            val buffer = ByteArray(8192)
            var bytesRead: Int

            while (input.read(buffer).also { bytesRead = it } != -1) {
                for (i in 0 until bytesRead) {
                    AT3.unsupported()
//                    buffer[i] = bitesReversal(buffer[i])
                }

                output.write(buffer, 0, bytesRead)
            }
        }
    }
}


