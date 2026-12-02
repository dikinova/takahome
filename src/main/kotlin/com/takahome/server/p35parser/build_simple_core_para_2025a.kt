package com.takahome.server.p35parser

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.EStartLevel
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.ccommon.learn_java.KryoFileItemListExample
import com.dkn.jvm.dcommon.AT3
import com.dkn.z_taka_etc1.p42etc.WebClient
import com.fasterxml.jackson.databind.ObjectMapper
import com.takahome.server.p30service.etc.work_cache_dir
import com.takahome.server.p33download.app_ctx_parse_repo_level
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.starter.cache30_file_version
import org.msgpack.jackson.dataformat.MessagePackFactory
import java.io.File

fun BuildRepoCoreParaIfc.Companion.build_simple_core_para_2025a(
    scan_dirs: List<File>,
    fetch_files_url: String? = null,
    verbose: Int,
): BuildRepoCoreParaIfc {

    val core_cfg = object : BuildRepoCoreParaIfc {
        override val v允许对文件名称进行规范化: Boolean = true
        override val dev_cachefile_force_update: Boolean = false
        override val run_level: EStartLevel = app_ctx_parse_repo_level
        override val readonly_mode: Boolean = true
        override val verbose: Int = verbose
        override val scan_dirs: List<File> = scan_dirs
        override val read_core_cache_file: Boolean = appPara.read_core_cache

        override fun fetch_all_sfis(): List<SimpleFileItemJava>? {
            if (fetch_files_url != null) {
                val file = WebClient.f_fetch_simple_files(fetch_files_url)
                assert(file.length() > 0) { "err63051" }
                val start = AT3.fepochMS()

                val sfis: List<SimpleFileItemJava> = when {
                    true -> {
                        val r = KryoFileItemListExample.fromfile(file)
                        return r

                    }

                    false -> {
                        val msgpackMapper = ObjectMapper(MessagePackFactory())
//                        val r=msgpackMapper.readValue(file, ArrayList<SimpleFileItem>::class)!!
//                        r
                        listOf()
                    }

                    false -> {
                        file.useLines { lns ->
                            lns.map { ln ->
                                val sfi = JSON.parseObject(ln, SimpleFileItemJava::class.java)
                                sfi
                            }.toList()
                        }
                    }

                    else -> {
                        AT3.never()
                    }
                }
                val end = AT3.fepochMS()
                log_info("step46837 parse sfi time:${end - start}")
                return sfis

            } else {
                return null
            }
        }

        override fun fs_cachefile(scandir: File): File? {
            //有时候cache文件格式变动 可以修改v1版本号，重新生成文件。
//            val version = "V3"
            val cfile = File(
                work_cache_dir(),
                "cache30-${cache30_file_version}-${scandir.name}.tmp"
            )
            return when {
                app_is_prod -> cfile
                !app_is_prod -> cfile
                else -> AT3.never()
            }
        }

    }

    return core_cfg
}