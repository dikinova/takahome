package com.dkn.jvm.server.etc

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.log_warn
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.toFile
import com.takahome.server.jcommon.symlinks.isSymbolicLink
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.io.path.readSymbolicLink

/**
 * 在目标目录 ddir 下维护软链接，使其与 lks 集合完全一致。
 *
 * @param ddir 目标目录，函数将在此目录下遍历和操作软链接
 * @param lks 期望的软链接配置列表
 */

private fun println(s: Any) = AtSys.log_debug(s)

data class SoftLinkInfo(
    /*
    软链接的文件本身
     */
    val file: File,
    /*
    相对于某个父目录的相对路径
     */
    val relativePath: String,
    /*
    真实文件的绝对路径
     */
    val targetPath: String
)

fun dir_walkTopDown_softlinks(ddir: File): Sequence<SoftLinkInfo> {
    require(ddir.isDirectory) { "ddir must be a directory" }

    return ddir.walkTopDown()
        .filter { it.isSymbolicLink() }
        .map {
            val linkPath = it.relativeTo(ddir).path
            SoftLinkInfo(
                file = it,
                relativePath = linkPath,
                targetPath = it.toPath().readSymbolicLink().toAbsolutePath().toString()
            )
        }

}

fun f_build_softlinks(ddir: File, lks: List<SoftLinkCmd>) {
    require(ddir.isDirectory) { "ddir must be a directory" }

    // 第一步：将 lks 转换为 Map，方便查找
    val linkMap = lks.associateBy { it.linkPath }
    log_info("step33606")

    // 第二步：遍历目标目录，处理现有软链接
    if (ddir.exists()) {
        ddir.walkTopDown()
            .filter { it.isSymbolicLink() } // 只处理软链接
            .forEach { linkFile ->
                val linkPath = linkFile.relativeTo(ddir).path

                fun delete_linkfile() = Files.delete(linkFile.toPath())

                when {
                    // 情况1：不在 lks 集合中 -> 删除
                    !linkMap.containsKey(linkPath) -> {
                        println("Removing extra symlink: $linkPath")
                        delete_linkfile()
//                        Files.delete(linkFile.toPath())
                    }

                    // 情况2：在 lks 集合中，但 target 不一致 -> 删除
                    else -> {
                        val expected = linkMap[linkPath]!!
                        val actualTarget = linkFile.toPath().readSymbolicLink().toString()

                        // 检查实际目标路径是否等于期望的目标路径
                        if (actualTarget != expected.targetPath) {
                            println("Removing symlink with wrong target: $linkPath")
                            println("  Expected: ${expected.targetPath}")
                            println("  Actual: $actualTarget")
                            delete_linkfile()
//                            Files.delete(linkFile.toPath())
                        }
                        // 注意：正确的链接我们会保留，不删除
                    }
                }
            }
    }

    log_info("step48705")

    // 第三步：处理需要创建的软链接
    linkMap.forEach { (linkPath, softLink) ->
        val linkFile = File(ddir, linkPath)

        // 如果软链接不存在（可能被删除了，或者本来就没有），就创建
        if (!linkFile.exists()) {
            // 确保父目录存在
            linkFile.parentFile?.mkdirs()

            println("Creating symlink: $linkPath -> ${softLink.targetPath}")

            try {
                // 创建软链接
                Files.createSymbolicLink(
                    linkFile.toPath(),
                    Paths.get(softLink.targetPath)
                )

                if (true) {
                    // 立即同步时间戳
                    syncSymlinkMtimeToTarget(
                        linkFile.toPath().toString(),
                        softLink.targetPath
                    )
                }

                if (false) {


                    // 如果需要只读权限，设置文件权限
                    if (softLink.readOnly) {
                        linkFile.setReadable(true, false)  // 所有人可读
                        linkFile.setWritable(false, false) // 所有人不可写
                    }

                }


            } catch (e: Exception) {
                val msg =
                    "err18398 Failed to create symlink $linkPath to ${softLink.targetPath}: ${e.message}"
                System.err.println(msg)
                appLogger.warn(msg, e)
                log_warn(msg)
            }
        }
    }

    log_info("step45898")

    /*
    todo 这个过程时间5分钟以上。
     */

    //同步所有softlinks的mtime
    dir_walkTopDown_softlinks(ddir)
        .filter { it.targetPath.toFile().exists() }
        .forEach { sm ->
            // 立即同步时间戳
            syncSymlinkMtimeToTarget(
                sm.file.toPath().toString(),
                sm.targetPath,
            )

        }

    log_info("step36376")

    //删除目录之下的所有空目录
//    deleteEmptyDirectoriesRecursive(ddir)

    log_info("step35664")

}

///**
// * 扩展函数：判断 File 是否为符号链接
// */
//fun File.isSymbolicLink(): Boolean {
//    return Files.isSymbolicLink(this.toPath())
//}