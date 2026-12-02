package com.takahome.server.p35parser

import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.bcommon.toMd5HexStringLower
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.p30service.etc.app_work_save_tmp_dir
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import java.io.File
import kotlin.time.Duration


enum class RulesType {
    ruleA,
    ruleB,
    ruleALL,
}

data class DirRepoMeta(
    val file: File,
    val name: String,
    val expiration: Duration = Duration.ZERO
)


interface BuildRepoCoreParaIfc : ConfigUnknownCIfc {

    /*
    如果是readonly 则不会删除文件，修改文件内容。
    可以创建空目录。可以创建日志文件，记录文件，等等不会影响逻辑的文件。
     */

    val rulesType: RulesType get() = RulesType.ruleALL
    val readonly_mode: Boolean// get() = true

    val v允许对文件名称进行规范化: Boolean get() = false

    val scan_dirs: List<File> get() = listOf()
    fun fs_cachefile(scan_dir: File): File? = null


    val ytb_dir_header_CT20 get() = com.dkn.dkmp.ytb.ytb_dir_header_CT20

    /*
    plists 目录内的数据没有处理干净。有些冲突。暂时忽略其中数据。
     */
//    val tmp暂时忽略plists目录 get() = true

    val read_core_cache_file get() = false

    fun fetch_all_sfis(): List<SimpleFileItemJava>? = null

    fun log_info(s: Any) {
        if (verbose >= 50) {
            logOLD.info(s.toString())
        } else {
            AT3.do_nothing()
        }
    }

    fun app_download_dest_tmp_dir_(): File = app_work_save_tmp_dir()

    fun scan_dirs_namekey(): String {
        assert(scan_dirs.isEmpty() || scan_dirs.isNotEmpty())
        return scan_dirs.map { it.name.toMd5HexStringLower().take(6) }.joinToString(separator = "_")
    }

    val verbose get() = 50


    override val repo_dir: File
        get() = AT3.never()

    companion object {

    }
}

