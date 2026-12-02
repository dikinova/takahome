@file:Suppress("FunctionName")

package com.takahome.server.z_taka_etc3.p44jkj

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.printLines
import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.bcommon.dk_ignore_exception
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.dcommon.AT3
import java.io.File

data class PubJkjEntry(
    val version: String = EntryDefaultVersion,
    //最开始的数据没有这个字段。后续解决数据问题之后 可以将null去掉。
    val day: String? = null,
    val epoch: Long,
    val yvid: String,
    val fname: String,
    val info: String = "",
    val jkj_dur: Long = -1,
    val jkj_dur_clip: Long = -1,
    val jkj_ratio: Double = -1.0,
) {

    fun to_linestr(): String {
        val version = "1.0"
        when (version) {
            "0.1" -> AT3.never()//return to_linestr_v01_old()
            else -> {
                val jsonstr = JSON.toJSONString(this)
                return jsonstr

            }
        }

    }


    companion object {

        val sug_txt_ext = "sug.txt"

        val EntryDefaultVersion = "0.2"

        fun write_entries(dir: File, entries: List<PubJkjEntry>) {
            val daystr = daystr_get_current_day()
            val fname = "$daystr.$sug_txt_ext"
            val tfile = File(dir, fname)

            val ctt = entries.map { it.to_linestr() }.printLines()
            val allctt = "$ctt\n#allok"
            tfile.writeText(allctt)
        }

        fun load_entries(dir: File): Iterator<PubJkjEntry> = iterator {
            /*
            Iterator 是“读数据的人”。
            Sequence 是“按需生产数据的工厂”，每次遍历时给你一个新的 Iterator 来消费。
                差别可能不是仅仅这些。
                Seq似乎可以close？

             */
            val efile: File? = dir
                .listFiles { f, fname -> fname.endsWith(sug_txt_ext) }
                .maxByOrNull { it.lastModified() }

            when {
                efile == null -> {}
                else -> {
                    efile.readLines()
                        .mapNotNull { it.trimToNull() }
                        .filter { !(it.startsWith("#")) }
                        .forEach { ln ->
                            yield(parse_linesstr(ln)!!)
                        }

                    //该目录最多保留10份文件 多余文件进行删除
                    val N = 10
                    dir.listFiles { f, fname -> fname.endsWith(sug_txt_ext) }
                        .sortedBy { it.lastModified() }
                        .dropLast(N)
                        .forEach { f ->
                            f.deleteIgnoreError()
                        }
                }
            }

        }

        fun parse_linesstr(s: String): PubJkjEntry? {
            return when {
                s.startsWith("version=0.0") -> {
                    parse_linesstr_v00_old(s)//?.copy(version = EntryDefaultVersion)
                }

                else -> {
                    val (pj, err) = dk_ignore_exception {
                        JSON.parseObject(s, PubJkjEntry::class.java)
                        //.copy(version = EntryDefaultVersion)
                    }
                    pj
                }
            }

        }


        private fun parse_linesstr_v00_old(s: String): PubJkjEntry? {
            val m: Map<String, String> = s.split(",")
                .associate { val (k, v) = it.split("="); k to v }
            val jsonstr = JSON.toJSONString(m)

            val (pj, err) = dk_ignore_exception {
                JSON.parseObject(jsonstr, PubJkjEntry::class.java)
            }
            return pj

        }
    }


}