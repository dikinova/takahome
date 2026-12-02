package com.takahome.server.p33download.starter

import com.dkn.common.acommon.log_debug
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.scan.IScanCacheDataFilterC
import com.dkn.jvm.bcommon.file.scan.IScanFilesFilterB
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.f_扫描多文件的目录常用模式C_linux
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.CT20Prefix
import com.takahome.server.app_Cache110_version
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.etc.zipDirectory
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p30service.etc.work_dir
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.msg.renameToNameDropFirstChars
import com.takahome.server.p35parser.log_parser_a
import java.io.File
import kotlin.time.Duration


val app_gen_t110_dir by lazy {
    val inst = appCtx.envInstance
    val dirname = "t110_${app_Cache110_version}"
    File(work_dir(), "etc/$inst/$dirname").makedirsIfNotExist()
}

fun ytb_generate_t110_sfijszip_files_heavy(): File? {
    log_parser_a.log("step28702 ytb_generate_t110_sfijszip_files begin")
    AT2.recordCnt(TakaServerLogEvent.v2330_Cache110Begin, msg = AT3.dt_datetime_str_logger())

    val inst = appCtx.envInstance
    val wetc = File(work_dir(), "etc")
    if (!wetc.exists() || !wetc.isDirectory) {
//        log_debug("step10210 etc not exists")
        return null
    }

    val scan_dirs = AppDirLayout.curr.repos_dirs + listOf(AppDirLayout.curr.work_save_dir)

    val all_sfis: Sequence<SimpleFileItemJava> = scan_dirs.asSequence()
        .map { scan_dir ->
            val cache_file = File(
                app_gen_t110_dir,
                "${scan_dir.name}.jsln"
            )
            cache_file.parentFile.mkdirs()
            val CT_20 = CT20Prefix

            val scanFilterB = object : IScanFilesFilterB {
                override val scan_dir: File = scan_dir
                override val find_cmd_cons: String
                    get() {
                        return """ \( -type d -name "${CT_20}*" -o -type f -name "*.*" \)  """.trim()
                    }

                override fun file_filter(sfi: SimpleFileItemJava): Boolean = true
            }

            val scanCacheC = object : IScanCacheDataFilterC {
                override val catchfile_expiration: Duration = Duration.ZERO

                override fun auto_load_file_content_filter(item: SimpleFileItemJava): Boolean {
                    /*
                    读取 metajson 和 md5文件的内容到缓存文件之中。
                     */
                    val metaJson = item.name.endsWith(".meta.json")
                    val md5 = item.name.endsWith(".md5")
                    return metaJson || md5
                }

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

    val fsa = app_gen_t110_dir.listFilesAsList()

    //不要删除 这些缓存文件后续还会用到
    if (false) {
        fsa.forEach { it.deleteIgnoreError() }
    }

    //将目录打包到文件中 文件名称中有时间戳部分。
    val dtStr = AT3.dt_datetime_str_logger(noColon = true)
    val cacheDirName = app_gen_t110_dir.name
    val targetZipFile = File(work_dir(), "etc/$inst/__ct-${dtStr}_$cacheDirName.sfijs.zip")
    zipDirectory(app_gen_t110_dir, targetZipFile)
    targetZipFile.renameToNameDropFirstChars(2)

    log_parser_a.log("step28702 targetfile: ${targetZipFile.absolutePath}")


    AT2.recordCnt(TakaServerLogEvent.v2330_Cache110End, msg = AT3.dt_datetime_str_logger())


    return app_gen_t110_dir

}