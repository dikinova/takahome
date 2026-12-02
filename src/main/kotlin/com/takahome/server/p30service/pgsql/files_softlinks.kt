package com.takahome.server.p30service.pgsql

import java.io.File
import java.nio.file.Files
import java.nio.file.Path

/**
 * 列举当前目录下的所有 symbolic link
 *
 * @return symlink 的 Path 列表
 */
fun Path.listSoftLinks(): List<Path> {
    if (!Files.isDirectory(this)) {
        return emptyList()
    }

    val result = ArrayList<Path>()

    Files.newDirectoryStream(this).use { stream ->
        for (path in stream) {
            if (Files.isSymbolicLink(path)) {
                result.add(path)
            }
        }
    }

    return result
}

fun File.toAbsolutePathAndNormalize() = this.toPath().toAbsolutePath().normalize()


