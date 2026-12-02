@file:Suppress("KotlinConstantConditions")

package com.dkn.jvm.bcommon.file.scan

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.dkn_log_info
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import java.io.File
import kotlin.time.Duration.Companion.seconds


fun f_扫描多文件的目录常用模式C_linux(
    scanFilter: IScanFilesFilterB,
    cacheFilter: IScanCacheDataFilterC,
): Sequence<SimpleFileItemJava> {
    /*
    返回普通文件和目录等等。
     */
    TmpTest@ if (!app_is_prod) {
        val a = demo2.trim().lines().map { f_parse_find_output_line(it) }
    }

    val cache_file: File = cacheFilter.cache_file
    val startMs = AtSys.fepochMS()

    fun f_cache_outdated(): Boolean {
        ATAssert(cache_file.exists()) { "err95209" }
        //等于也算作过期。适用于expiration=zero的情况。
        return cache_file.lastModified() <= startMs - cacheFilter.catchfile_expiration.inWholeMilliseconds
    }

    when {
        LA@ cache_file.exists() && !f_cache_outdated() -> {
            log2_info("step86738 hit cachefile. size:${cache_file.length().WTS_} ${cache_file}")
            return f_read_cache_file(cache_file, scanFilter.scan_dir)
        }

        LB@ (cache_file.exists() && f_cache_outdated()) || !cache_file.exists() -> {
            log2_info("step61307 read filesystem. cache-file:${cache_file}")

            /*

            即便是缓存时间过期了，缓存文件的部分内容还是极大可能有用的。

            最好将seq转换为集合 A （或者至少构思的时候使用 虚拟集合的概念）

                A中不需要file-ctt的子集A1
                    需要file-ctt的子集 A2

                cache中的集合为C
                    C中没有file-ctt的子集C1
                    C中有file-ctt的子集C2

                集合B
                    A2与C2的交集，并且mtime没有变化的
                    只有集合B的file-ctt可以直接从C中读取。因此，C中只有集合B的内容需要保留。

                集合D
                    A2-B
                    需要file-ctt但是只能从文件系统中读取

                最后的缓存文件
                    B + D + A1

             */

            //如果cache-file不存在 创建一个空文件
            if (!cache_file.exists()) {
                cache_file.writeText("")
                ATAssert(cache_file.exists()) { "err37909" }
            }

            //将cache-file rename 到tmp文件
            val cfile_tmp_a = File(cache_file.parentFile, "${cache_file.name}_a.tmp")
            cfile_tmp_a.deleteIgnoreError()
            cache_file.renameTo(cfile_tmp_a)
            ATAssert(!cache_file.exists())

            val cache_C2_map: Map<File, SimpleFileItemJava> = run {
                val cache_sfis: Sequence<SimpleFileItemJava> =
                    f_read_cache_file(cfile_tmp_a, scanFilter.scan_dir)
                        //后面仅仅使用 file-ctt数据 故此可以提前过滤掉不需要的数据。
                        // 在某些不需要ctt的情况下将返回空集，可以减小内存占用。
                        .mapNotNull {
                            if (it.file_ctt != null) {
                                //真正的内容将从文件中直接读取。此处内存中不需要该数据。
                                it.file_ctt = null
                                it
                            } else {
                                null
                            }
                        }
                cache_sfis.associateBy { it.file }
            }

            var sfis: Sequence<SimpleFileItemJava> = f_find_files_C(scanFilter)

            val BSet = mutableSetOf<File>()

            sfis = sfis.mapNotNull { sfi ->
                val need_file_ctt = sfi.isNormalFile
                        && cacheFilter.auto_load_file_content_filter(sfi)

                when {
                    L_A1@ !need_file_ctt -> {
                        AT3.do_nothing()
                        sfi
                    }

                    L_B@ need_file_ctt && cache_C2_map.containsKey(sfi.file) && cache_C2_map[sfi.file]!!.mtime == sfi.mtime -> {
                        BSet.add(sfi.file)
                        null
                    }

                    L_D@ need_file_ctt -> {
                        sfi.file_ctt = sfi.file.readBytes()
                        sfi
                    }

                    else -> AT3.never()
                }
            }

            val seqB = f_read_cache_file(cfile_tmp_a, scanFilter.scan_dir)
                .filter { it.file in BSet }

            /*
            千万注意！！！
            此处使用seq 都是惰性求值
            seqB的正常工作 依赖于集合B 而集合B是在sfis求值的过程中产生的。所以两个Seq顺序是非常关键的，绝对不能颠倒。
             */
            val cfile_tmp_b = File(cache_file.parentFile, "${cache_file.name}_b.tmp")
            cfile_tmp_b.deleteIgnoreError()
            f_write_cache_file2(cfile_tmp_b, sequenceOf(sfis, seqB).flatten())
            thread_sleep(1.seconds)
            cfile_tmp_b.renameTo(cache_file)

            cfile_tmp_a.deleteIgnoreError()
            cfile_tmp_b.deleteIgnoreError()

            dkn_log_info("step66827")

            return f_read_cache_file(cache_file, scanFilter.scan_dir)

        }

        else -> AT3.never()
    }


}


private fun f_read_cache_file(cache_file: File, root_dir: File?): Sequence<SimpleFileItemJava> {

    val cache_sfis = myLineSequence(cache_file)
        .mapNotNull { ln ->
            val ln = ln.trim()
            if (ln.isEmpty()) return@mapNotNull null
            val cache_sfi = ktx_json_oneline.decodeFromString<SimpleFileItemJava>(ln)
            cache_sfi.root_dir = root_dir
            cache_sfi
        }

    return cache_sfis
}

