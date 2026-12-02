package com.takahome.server.p30service.pgsql

import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.bcommon.file.scan.IScanCacheDataFilterC
import com.dkn.jvm.bcommon.file.scan.IScanFilesFilterB
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.f_扫描多文件的目录常用模式C_linux
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.jcommon.FnPD.PD10_目录名称CT20开头
import com.takahome.server.jcommon.FnPD.PD15_目录路径中不存在_tmp_之类的目录
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p35parser.search.hash_md5hex
import java.io.File
import kotlin.time.Duration

fun f_listfiles_202609(): Sequence<SimpleFileItem> {
    /*

从repo save两个目录之中加载。
从文件系统中加载文件元数据，以及部分json等文本文件的文件数据。使用了缓存文件cache30文件。
所有相关的普通文件。
都是有扩展名的。
不读取任何文件的内容。
不使用缓存文件中的数据。


 */
    val scan_dirs = listOf(
        appDirLayout.app_repo_base,
        appDirLayout.work_save_dir,
    )

    val all_sfis: Sequence<SimpleFileItemJava> = scan_dirs.asSequence()
        .map { scan_dir ->

            val cache_file = appDirLayout.work_tmp_tmp_dir.let {
                File(it, scan_dir.path.hash_md5hex())
            }

            val scanFilterB = object : IScanFilesFilterB {
                override val scan_dir: File = scan_dir
                override val find_cmd_cons: String
                    get() {
                        /*
                        find . \( -type d -name "ct-20*" -o -type f -name "*.mp4" \)  -printf "%M %TF %TT %s bytes %p\n" | head 10
                        文件列表包括
                            CT20目标
                            mp4文件
                            json文件
                                严格来说 *.json是超出需求的。仅仅需要 meta.json 但是此处也读入其他json文件 尤其是error目录下的result.json文件 方便增加其他功能。
                                比如，可以考虑增加，对于CT20目录，如果该目录是空目录，则直接忽略该目录。
                                或者根据目录下的文件结构，来分别的目录进行处理（比如删除，修改等等）。

                            此处不需要目录 仅仅需要文件。
                                """-type d -name "${CT_20}*" -o """ +
                                """-type f -name "*.mp4" -o """ +

                         */
                        return """\( """ +
                                """-type f -name "*.*" """ +
                                """\)  """
                    }

                override fun file_filter(sfi: SimpleFileItemJava): Boolean {
                    ATAssert(sfi.isNormalFile) { "err48155" }
                    val file = sfi.file

                    var ok = PD10_目录名称CT20开头(file.parentFile) &&
                            PD15_目录路径中不存在_tmp_之类的目录(file.parentFile!!.absolutePath)

                    return ok
                }
            }

            val scanCacheC = object : IScanCacheDataFilterC {
                //配置为zero则缓存文件会马上过期，文件元数据不会发生作用。
                override val catchfile_expiration: Duration = Duration.ZERO
                override val cache_file: File = cache_file
                override fun auto_load_file_content_filter(item: SimpleFileItemJava): Boolean = false
            }

            val dir_sfis: Sequence<SimpleFileItemJava> =
                f_扫描多文件的目录常用模式C_linux(scanFilter = scanFilterB, cacheFilter = scanCacheC)

            dir_sfis.onEach {
                assert(it.root_dir == scan_dir) { "err97127" }
            }

        }
        .flatten()


    val r = all_sfis.map { it.toSFI() }

    return r
}