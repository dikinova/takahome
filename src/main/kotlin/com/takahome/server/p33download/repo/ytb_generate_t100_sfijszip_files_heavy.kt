package com.takahome.server.p33download.repo

import com.dkn.common.acommon.log_debug
import com.dkn.jvm.bcommon.file.DkFileUtils
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.scan.IScanCacheDataFilterC
import com.dkn.jvm.bcommon.file.scan.IScanFilesFilterB
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.f_扫描多文件的目录常用模式C_linux
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.CT20Prefix
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.etc.zipDirectory
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p30service.etc.work_dir
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.msg.renameToNameDropFirstChars
import org.apache.commons.io.IOUtils
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds


val cache_t100_dir: File
    get() {
        val inst = appCtx.envInstance
        return File(work_dir(), "etc/$inst/t100").makedirsIfNotExist()
    }


fun ytb_generate_t100_sfijszip_files_heavy() {
    log_debug("step93200 begin")
    AT2.recordCnt(TakaServerLogEvent.v2320_Cache100Begin, msg = AT3.dt_datetime_str_logger())

    val inst = appCtx.envInstance

    DkFileUtils.cleanDirectory(cache_t100_dir)

    val scan_dirs = AppDirLayout.curr.repos_dirs + listOf(AppDirLayout.curr.work_save_dir)

    /*
从文件系统中加载文件元数据，以及部分json等文本文件的文件数据。

 */
    val all_sfis: Sequence<SimpleFileItemJava> = scan_dirs.asSequence()
        .map { scan_dir ->

            val cache_file = File(
                cache_t100_dir,
                "t100_${scan_dir.name}.jsln"
            )
            cache_file.parentFile.mkdirs()

            val scanFilterB = object : IScanFilesFilterB {
                override val scan_dir: File = scan_dir
                override val find_cmd_cons: String
                    get() {
                        /*
                        find . \( -type d -name "ct-20*" -o -type f -name "*.mp4" \)  -printf "%M %TF %TT %s bytes %p\n" | head 10
                         */
                        val CT20 = CT20Prefix
                        return """ \( -type d -name "${CT20}*" -o -type f -name "*.*" \)  """.trim()
                    }

                override fun file_filter(sfi: SimpleFileItemJava): Boolean = true
            }

            val scanCacheC = object : IScanCacheDataFilterC {
                override val catchfile_expiration: Duration = Duration.ZERO
                override val cache_file: File = cache_file
            }

            val dir_sfis: Sequence<SimpleFileItemJava> =
                f_扫描多文件的目录常用模式C_linux(scanFilter = scanFilterB, cacheFilter = scanCacheC)

            dir_sfis.onEach {
                assert(it.root_dir == scan_dir) { "err97127" }
            }

        }
        .flatten()

    log_debug("step93200")
    val allsize = all_sfis.count()
    log_debug("step93200 size: ${allsize}")

    run {
        val delete_cache_file = true
        //将所有文件合并成一个文件 all.jsln 并删除原来的文件
        val files = cache_t100_dir.listFilesAsList()
        File(cache_t100_dir, "all.jsln")
            .bufferedWriter().use { os ->
                files.forEach { f ->
                    f.bufferedReader().use { ins ->
                        IOUtils.copy(ins, os)
                        os.write("\n")
                    }
                }
            }

        if (delete_cache_file) {
            files.forEach { it.deleteIgnoreError() }
        }
        thread_sleep(3.seconds)
    }


    //将目录打包到文件中
    val dtStr = AT3.dt_datetime_str_logger(noColon = true)
    val targetFile = File(work_dir(), "etc/$inst/__ct-${dtStr}_t100.sfijs.zip")
    zipDirectory(cache_t100_dir, targetFile)
    targetFile.renameToNameDropFirstChars(2)
    log_debug("step93200 targetfile: ${targetFile.absolutePath}")

    AT2.recordCnt(TakaServerLogEvent.v2320_Cache100End, msg = AT3.dt_datetime_str_logger())

}