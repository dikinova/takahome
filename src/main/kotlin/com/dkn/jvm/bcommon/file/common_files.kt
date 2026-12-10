package com.dkn.jvm.bcommon.file

import com.dkn.common.acommon.AtLogger
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.dk_retry_catch_exception
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.download.cmdRunnerDefault
import org.apache.commons.io.FileUtils
import java.io.File
import java.util.concurrent.atomic.AtomicLong


private val _cleanid = AtomicLong(1000)
private val _cmdrunner = object : com.dkn.jvm.server.process.CmdRunnerIfc {}


fun delete_directory_quietyly(d: File) {
    /*
    ??why?
    如果目录不存在 直接返回
    目录本身，以及目录下的内容都会删除。

     */
    dk_retry_catch_exception(n = 3, wait_ms = 1000) {
        AtLogger.trace { "step15708 delete dir:$d" }
        assert(d.isDirectory)
        FileUtils.deleteDirectory(d)
    }
}

class DkFileUtils {
    companion object {

        fun syncDirectory(
            src: File,
            dst: File,
            size_only: Boolean = false,
            excludes: String? = "--exclude 'tmp' --exclude '_tmp_' --exclude '_tmp_*' ",
        ) {
            assert(AT3.isLinux)
            assert(src.isDirectory && src.exists())
            assert(dst.isDirectory && dst.exists())

            assert(size_only)

            val cmd_sizeonly = """
                rsync -r --size-only --delete \
                ${excludes ?: ""} \
                "${src.absolutePath}/" "${dst.absolutePath}"    
                        """.trimIndent()

            val cmd_t = """
                rsync -rt --delete \
                --exclude 'tmp' --exclude '_tmp_' \
                "${src.absolutePath}/" "${dst.absolutePath}"
            """.trimIndent()

            val cmd = cmd_sizeonly

            cmdRunnerDefault.run_process_b(cmd = cmd, onNonZeroRetCodeThrowExp = true)


        }

        fun copyDirectory(src: File, dst: File, preserveDate: Boolean = false) {
            /*
            src dst必须存在 都是目录
            dst最好是空目录。如果不是空目录，将发生目录合并，src下的内容可能覆盖dst目录下的内容。

            如果设置 保持日期，那么在设置失败的时候可能会抛出IOException异常（有些系统不支持这种操作）。

             */

            assert(src.exists() && src.isDirectory)
            assert(dst.exists() && dst.isDirectory)

            assert(listOf(src, dst).all { it.absolutePath.contains('"').not() }) { "err14243 $src $dst" }

            val version = 1
            when (version) {
                0 -> {
                    //这个函数似乎存在问题。经常执行失败。比如访问nas目录 samba目录的时候。
                    //这个执行失败，是否真是java函数的问题？值得思考和再次验证！！是否文件名称本身存在问题的可能？
                    FileUtils.copyDirectory(src, dst, preserveDate)

                }

                1 -> {

                    /*
                    // 这个只能在linux中有效。

                    cp -r --preserve=timestamps src dst
                    只要求保持 timestamps，不要求 ownership / mode。


                    //cp -r -- "a/b/"* "d/e/"

                    */

                    val cmd =
                        """  cp -r --preserve=timestamps -- "${src.absolutePath}/"* "${dst.absolutePath}/" """.trim()
                    _cmdrunner.run_process_b(cmd = cmd, onNonZeroRetCodeThrowExp = true)
                }
            }


        }

        fun cleanDirectory(dst: File) {
            f_my_cleandir(dst)
        }

        fun moveDirectory(src: File, dst: File) {
            /*
            注意事项

            目标目录 b 必须不存在，否则会抛出 FileExistsException。

            如果你想覆盖已有的目录，需要先 FileUtils.deleteDirectory(destDir)，但要小心数据丢失。

            如果只是简单的“改名字”，并且在同一个文件系统上，moveDirectory 实际上调用的是 文件系统级的 rename（性能很高）。

            如果跨磁盘卷（比如 C: → D:），它会复制所有内容到目标，然后删除源目录。

            如果你只是要 改目录名字（而不是移动位置），目标目录和源目录要在同一级目录下，比如 new File("a") → new File("b")。
            */
            assert(src.exists() && src.isDirectory)
            assert(dst.exists().not())

            FileUtils.moveDirectory(src, dst)


        }


    }
}

fun f_my_cleandir(dir: File) {
    /*
    清空目录下的所有文件。目录应该存在。
    清空后，目录依然存在。但是目录内的数据全部删除。
     */

    //这个clean可能失败 需要ignore并反复执行的能力 因为网络的延迟等等
    val msg = "start clean file ${dir} cid:${_cleanid.getAndIncrement()}"
    appLogger.debug(msg)
    assert(dir.isDirectory && dir.exists()) { "err58209 dir error. dir:$dir" }

    dk_retry_catch_exception(
        3,
        wait_ms = 1000,
        log_msg = "error777 $msg"
    ) {
        val version = 1
        when (version) {
            0 -> {
                //这个函数似乎存在问题。经常执行失败。比如访问nas目录的时候。
                FileUtils.cleanDirectory(dir)
            }

            1 -> {
                //                这个只能在linux中有效。
                assert(dir.absolutePath.contains('"').not()) { "err334" }
                val cmd = """  cd "${dir.absolutePath}" && rm ./* -rf   """.trim()
                _cmdrunner.run_process_b(cmd, onNonZeroRetCodeThrowExp = true)
            }
        }
    }
}

fun File.child_file(fname: String): File {
    return File(this, fname)
}

fun File.deleteIgnoreError(msg: String = ""): File {
    assert(!this.isDirectory) { "err76014 $this" }
    val delete_msg = "$msg delete file"
    try {
        AtLogger.trace { "delete file start file:$this $delete_msg" }
        val _exists = this.exists()
        val r = if (_exists) {
            this.delete()
        } else {
            false
        }

        if (r.not()) {
            AtLogger.trace { "step68843 err $delete_msg. exists:$_exists file:$this" }
        }
        return this
    } catch (t: Exception) {
        AtLogger.trace(t) { ("err56592 $delete_msg. file:$this") }
        return this
    }
}

class MyFileUtil {
    companion object {

        val cr = cmdRunnerDefault

        fun moveFile(src: File, dest: File) {
            AtLogger.trace { "step7745 move file $src to $dest" }
//            val cr = ICmdRunner.Companion.defaultCmdRunner
            FileUtils.moveFile(src, dest)
        }

        fun moveDirectory(src: File, dest: File) {
            AtLogger.trace { "step7752 move dir $src to $dest" }
//            val cr = ICmdRunner.Companion.defaultCmdRunner
            assert(dest.exists().not()) { "err7754 $dest" }
            FileUtils.moveDirectory(src, dest)
        }

        fun mergeDirectory(src: File, dest: File) {
            AtLogger.trace { "step7752 move directory $src to $dest" }
//            val cr = ICmdRunner.Companion.defaultCmdRunner
            dest.mkdirs()
            src.listFiles().forEach { ef -> FileUtils.moveToDirectory(ef, dest, false) }
            //            FileUtils.moveDirectory(src, dest)

        }
    }
}