package com.dkn.z_taka_etc1.p42etc

import com.alibaba.fastjson2.JSON
import com.dkn.jvm.bcommon.file.name_match_exts
import com.dkn.jvm.bcommon.file.scan.IScanFilesFilterA
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.f_扫描多文件的目录常用模式B_linux_2025OLD
import com.dkn.jvm.bcommon.toJsonStringPretty_fastjson2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.MyCoreIndex
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import java.io.File


fun f_mycoreindex(cfg: ConfigUnknownCIfc): MyCoreIndex {

    /*
    检查索引文件是否过期。
    如果必要，更新索引文件

    读取索引文件，获得核心状态


     */

    val dir: File = cfg.personal_work_dir
    val index_file = File(dir, "app_index_file.json")


    val sfis: List<SimpleFileItemJava> = f_扫描多文件的目录常用模式B_linux_2025OLD(scanFilter = object :
        IScanFilesFilterA {
        override val scan_dir: File
            get() = dir

        override fun file_filter_before(sfi: SimpleFileItemJava): Boolean {
            val file = sfi.file
            val gitfile = file.path.contains(".git")
            val extok = file.name_match_exts(*arrayOf("json", "md", "txt", "html"))
            return when {
                file.isDirectory -> true
                file.isFile -> file.name != index_file.name && extok && !gitfile
                else -> AT3.never("err85380 bad file $file")
            }
        }
    })
    val max_mtime = sfis.maxOfOrNull { it.mtime } ?: 0


    if (!index_file.exists() || max_mtime > index_file.lastModified()) {
        //update file
        // todo 文件编码可能存在问题 需要妥善处理和报告错误
        val sfis2 = sfis.asSequence()
            .filter { it.isNormalFile }
            .onEach { sfi ->
                sfi.file_ctt = sfi.file.readBytes()
            }
            .toList()

        val mci = MyCoreIndex(sfs = sfis2)

        // write json file
        index_file.writeText(mci.toJsonStringPretty_fastjson2(), Charsets.UTF_8)
    }

    val mci: MyCoreIndex = JSON.parseObject(index_file.readText(), MyCoreIndex::class.java)
    return mci
}


const val fname_ends_mainmd = "com.takahome.installer.main.md"