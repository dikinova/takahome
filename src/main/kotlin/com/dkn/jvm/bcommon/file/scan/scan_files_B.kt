@file:Suppress("SpellCheckingInspection")

package com.dkn.jvm.bcommon.file.scan

import com.dkn.common.acommon.dkn_log_info
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.size_1KB
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import kotlin.math.roundToLong


fun f_parse_find_output_line(ln: String): _LItem? {
    /*

输入的示范数据

d 2024-07-28+22:24:51.0000000000 1722176691.0000000000 secs 0 bytes ./__pycache__

    mtime是epoch毫秒值。输入值是秒？时间精度丢失了？ todo

    20260325
        以前的mtime丢失了秒的小数部分。
            mtime = lnps[2].split(".")[0].toLong() * 1000L,
        今天做了修改，保留了毫秒值的精度部分。这种处理其实存在偏差。并不是完全准确的。（完全精确需要BigDecimal）


    path是不定长的 放在最后面

     */
    if (false) {
        logOLD.debug("parse line $ln")
    }
    val lnt = ln.trim()

    if (lnt.isEmpty()) {
        /*
        这种情况按逻辑说 是不会出现的。但是偶尔在笔记本上会遇到这个错误，无法复现。
        也许跟find和文件系统的权限有关。
        此处作为简单忽略处理。
         */
        return null
    }

    val version = 0
    when (version) {
        0 -> {
            try {
                val lnps = lnt.split(" ")
                return _LItem(
                    bytes = lnps[4].toLong(),
                    mtime = (lnps[2].toDouble() * 1000).roundToLong(),// lnps[2].split(".")[0].toLong() * 1000L,
                    path = lnt.indexOf("bytes")
                        .let { idx -> lnt.drop(idx + "bytes".length).trim() },
                    isdir = lnps[0] == "d"
                )
            } catch (e: Exception) {
                logOLD.error("parse line $lnt failed", e)
                throw RuntimeException(e.message)
            }


        }

        else -> throw RuntimeException()
    }

    /*


     */

}


class _LItem(
    val bytes: Long,
    val mtime: Long, // epoch ms
    val path: String,
    val isdir: Boolean,
) {

    fun to_SimpleFileItemJava(idx: Int): SimpleFileItemJava {

        val file = File(path)
        val flen = bytes
        val isfile = if (isdir) false else true
        val ext = file.extension
        val mtime = mtime
        val di = SimpleFileItemJava(
            name = file.name,
            idx = idx,
            length = flen,
            isNormalFile = isfile,
//            isDir = if (isfile) false else true,
            ext = ext,// if (isfile) ext else null,
            mtime = mtime,
            path = file.path
        )

        return di

    }

}

val demo2 = """
        
            d 2024-07-28+22:24:51.0000000000 1722176691.0000000000 secs 0 bytes ./__pycache__
            f 2023-12-31+22:37:08.0000000000 1704033428.0000000000 secs 14171 bytes ./_pye_/common.c
        
    """.trimIndent().trim()

@Deprecated("")
fun f_扫描多文件的目录常用模式B_linux_2025OLD(
    scanFilter: IScanFilesFilterA,
): List<SimpleFileItemJava> {
    /*
    返回普通文件和目录等等。
     */
    val log = scanFilter.log
    TmpTest@ run {
        val a = demo2.trim().lines().map { f_parse_find_output_line(it) }
    }


    val v需要处理CacheFile = scanFilter.cache_file != null

    when {
        !v需要处理CacheFile -> {
            return f_list_files_2025OLD(scanFilter)
        }

        v需要处理CacheFile -> {
            val cache_file: File = scanFilter.cache_file!!

            when {

                !cache_file.exists() || scanFilter.catchfile_force_update -> {
                    val alins = f_list_files_2025OLD(scanFilter)
                    f_write_cache_file(cache_file, alins.iterator())
                    return alins

                }

                else -> {

                    val cache_sfis: List<SimpleFileItemJava> = run {
                        val cache_sfis = cache_file.inputStream().use { fis ->
                            val cache_sfis = f_read_cache_fileOLD(fis).toList()
                            cache_sfis
//                            cache_sfis.onEach { it.root_dir = scanFilter.scan_dir }
                        }.onEach {
                            it.root_dir = scanFilter.scan_dir
                        }

                        scanFilter.log.info(
                            "step32789 read cachefile. " +
                                    "bytes:${
                                        scanFilter.cache_file!!.length().WTS_
                                    } " +
                                    "items:${cache_sfis.size.WTS_} " +
                                    "file:${scanFilter.cache_file}"
                        )
                        cache_sfis
                    }

                    val version = 1

                    val r = when (version) {
                        0 -> {
                            cache_sfis.toList()
                        }

                        1 -> {

                            /*

                            需要从文件系统中读取的情况
                                条件A
                                    普通文件
                                    根据文件名称判断，需要读取
                                条件B
                                    缓存不存在 or 缓存过期


                             */
                            val cache_df_file_map: Map<File, SimpleFileItemJava> =
                                cache_sfis.associateBy { it.file }
                            var need_write_cnt = 0

                            fun check_缓存不存在Or缓存过期(nsfi: SimpleFileItemJava): Boolean {
                                val cf = cache_df_file_map[nsfi.file]
                                val ok缓存不存在 = (cf == null) || (cf.file_ctt == null)
                                val ok缓存过期 = !ok缓存不存在 && nsfi.mtime > cf.mtime
                                val r = ok缓存不存在 || ok缓存过期
                                if (r) {
                                    need_write_cnt += 1
                                }
                                return r
                            }

                            val sfis = f_list_files_2025OLD(
                                object : IScanFilesFilterA by scanFilter {
                                    override fun auto_load_file_content_filter(item: SimpleFileItemJava): Boolean {
                                        return scanFilter.auto_load_file_content_filter(item)
                                                && check_缓存不存在Or缓存过期(item)
                                    }
                                })

                            log2_info("step61307 cal sfis. ${sfis.size}")

                            sfis.forEach { sfi ->
                                if (scanFilter.auto_load_file_content_filter(sfi)
                                    && !check_缓存不存在Or缓存过期(sfi)
                                ) {
                                    sfi.file_ctt = cache_df_file_map[sfi.file]!!.file_ctt!!
                                }
                            }
                            dkn_log_info("step66827")

                            if (need_write_cnt > 0) {
                                f_write_cache_file(cache_file, sfis.iterator())
                            }
                            dkn_log_info("step91688")

                            sfis
                        }

                        else -> AT3.never()
                    }

                    return r
                }
            }

        }

        else -> AT3.never()
    }
}

fun f_read_cache_fileOLD(fis: FileInputStream): Sequence<SimpleFileItemJava> {
    val reader = BufferedReader(InputStreamReader(fis))
    /*
    ??
    注意，这里使用sequence实际上是错误的语义 是kotlin-api设计的失误。因为返回内容只能遍历一次。
    最好使用iterator接口。

    File.lineSequence()函数返回每一行 但是如何关闭文件输入流呢？
    如果一个函数，返回值是这个Sequence
    因为FileInputStream在函数内部，是否意味着无法有效关闭？或者在gc的时候会关闭？
     */
    val seq = reader.lineSequence()
    val r = seq.map { ln ->
        val cache_sfi = ktx_json_oneline.decodeFromString<SimpleFileItemJava>(ln)
        cache_sfi
//        val cache_sfis: SimpleFileItemJava = JSON.parseObject(
//            ln, SimpleFileItemJava::class.java
//        )
//        cache_sfis
    }
    return r

}


fun f_write_cache_file(cachefile: File, sfis: Iterator<SimpleFileItemJava>) {
    /*

// 如果你需要频繁处理大对象，可以配置默认特性
JSON.config(JSONWriter.Feature.LargeObject);

这里写入的是json-lines文件

     */
    var bytes = 0L
    val nln = "\n".toByteArray()
    cachefile.outputStream()
        .buffered(size_1KB.toInt() * 256)
        .use { os ->
            sfis.forEach { sfItem ->
                val jsonstr = ktx_json_oneline.encodeToString(sfItem)

                val jb = jsonstr.toByteArray()
                AT2.assert_(jsonstr.lines().size == 1) { "err40232" }
                os.write(jb)
                os.write(nln)
                bytes += (jb.size + 1)
            }

            log2_info(
                "step97834 write bytes cachefile. " +
                        "bytes:${bytes.WTS_} " +
                        "file:${cachefile}"
            )
        }
}


fun f_write_cache_file2(cachefile: File, sfis: Sequence<SimpleFileItemJava>) {
    /*

// 如果你需要频繁处理大对象，可以配置默认特性
JSON.config(JSONWriter.Feature.LargeObject);

这里写入的是json-lines文件

kotin中 如果一个对象中有各种数据 包括string bytearray
然后生成json str
如何确保str没有换行符号 只有一行的文本？


     */
    var bytes = 0L
    val nln = "\n".toByteArray()
    cachefile.outputStream()
        .buffered(size_1KB.toInt() * 256)
        .use { os ->
            sfis.forEach { sfi ->
                val jsonstr = ktx_json_oneline.encodeToString(sfi)
                check('\n' !in jsonstr && '\r' !in jsonstr) {
                    "err40232 [$jsonstr]"
                }
//                assert(jsonstr.lines().size == 1) { "err40232" }
                val jb = jsonstr.toByteArray()
                os.write(jb)
                os.write(nln)
                bytes += (jb.size + 1)
            }

            log2_info(
                "step97834 write bytes cachefile end. " +
                        "bytes:${bytes.WTS_} " +
                        "file:${cachefile}"
            )
        }
}

