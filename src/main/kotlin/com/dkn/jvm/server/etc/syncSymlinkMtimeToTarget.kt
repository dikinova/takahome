package com.dkn.jvm.server.etc

import com.dkn.jvm.server.process.CmdRunnerIfc
import java.nio.file.Files
import java.nio.file.Paths

/*
# 将软链接的时间戳设置为与目标文件一致

 */
fun syncSymlinkMtimeToTarget(symlinkPath: String, targetPath: String) {
    val symlink = Paths.get(symlinkPath)
    val target = Paths.get(targetPath)

    // 获取目标文件的mtime
    val targetMtime = Files.getLastModifiedTime(target)

    // 设置软链接的mtime（使用支持符号链接的API）
    // 注意：标准Java NIO的setLastModifiedTime默认跟随软链接
    // 需要使用特定于平台的调用或外部工具

    // 方案A：调用系统命令（简单但依赖外部）

    val cmd = """
        touch -h -r "$targetPath" "$symlinkPath"
        
    """.trimIndent()

    val cr = CmdRunnerIfc.defaultCmdRunner
    val prcs = cr.run_process_b(
        cmd = cmd,
    )

    if (false) {
        Runtime.getRuntime().exec(
            arrayOf(
                "touch", "-h", "-r", targetPath, symlinkPath
            )
        )
    }

    // 方案B：使用JNI/JNA调用C库的lutimes（更复杂但纯Java）
    // 需要自己封装native调用
}