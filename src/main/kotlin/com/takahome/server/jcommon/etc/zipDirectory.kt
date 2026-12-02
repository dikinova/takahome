package com.takahome.server.jcommon.etc

import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream


/*
kotlin中
将文件A打包成zip文件，保存到文件b.zip中。如何写

打包整个目录

 */
fun zipDirectory(sourceDir: File, targetZipFile: File) {
    ZipOutputStream(targetZipFile.outputStream()).use { zos ->
        sourceDir.walkTopDown().forEach { file ->
            if (file.isFile) {
                val relativePath = sourceDir.toURI().relativize(file.toURI()).path
                val entry = ZipEntry(relativePath)
                zos.putNextEntry(entry)
                FileInputStream(file).use { fis ->
                    fis.copyTo(zos)
                }
                zos.closeEntry()
            }
        }
    }
}

// 使用示例
fun main() {
    val sourceDir = File("path/to/directoryA")
    val targetZip = File("path/to/directoryB.zip")
    zipDirectory(sourceDir, targetZip)
    println("目录已打包到: ${targetZip.absolutePath}")
}