package com.takahome.server.z_taka_etc3.deprecated

//import org.example.project.common.*
//import org.example.project.etc.old.log

import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.dkmp.ytb.ytb_idchars_my
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.bcommon.to_editor_lines_c
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.dkn.jvm.ytbtool.parse_mp4_fname_yvid
import com.dkn.z_taka_etc1.p42etc.ExtCloc
import com.dkn.z_taka_etc1.p42etc.YtbRepoBag
import java.io.File


fun f_calc_文件数量基本统计(fa: Sequence<SimpleFileItemJava>): Pair<List<ExtCloc>, String> {
    val r = mutableMapOf<String, ExtCloc>()
    fa.forEach { dfi ->
        val ext = dfi.ext!!
        val c = r.getOrPut(ext) { ExtCloc(ext = ext, 0, 0) }
        c.fcnt += 1
        c.lencnt += dfi.length
    }
    val rs = r.values.sortedBy { -it.lencnt }
    val rss =
        rs.joinToString("\n") {
            "${"%22s".format(it.ext)} ${"%22d".format(it.fcnt) + " 文件"} ${"%,28d".format(it.lencnt) + " 字节"}"
        }
    return Pair(rs, rss)
}

fun f_calc_重复多余的文件个数(cc文件FA: Set<YtbRepoDItem>): Pair<Int, Long> {
    /*
    所有的文件中 FA
    用fname key
    返回 文件数量 文件字节汇总
     */

    val r =
        cc文件FA.asSequence()
            .filter { it.sfi.name.startsWith("_").not() }
            .groupBy({ it.file.name }, { it })
            .values
            .map { it.drop(1) }
            .flatten()
            .fold(Pair(0, 0L)) { acc, e -> Pair(acc.first + 1, acc.second + e.sfi.length) }

    return r
}

fun f_查询mp4文件格式的异常(core: YtbRepoBag): List<YtbRepoDItem> {
    // mp4文件名称
    log2_debug("step6600")
    val mps =
        core.cc文件FA
            .asSequence()
            .filter { it.ext == ext_mp4 }
            .map { dit ->
                val mr = parse_mp4_fname_yvid(dit.file.name)
                //                val mat = ytb_mp4_name_regex_a.matches(dit.file.name)
                if (mr == null) dit else null
            }
            .filterNotNull()
            .toList()
            //            .takeIf { it.isNotEmpty() }
            .let {
                //                it.takeIf { it.isNotEmpty() }
                it
            }

    mps.takeIf { it.isNotEmpty() }
        ?.let {
            logOLD.warn("err2262 ${it.asSequence().map { it.sfi }.to_editor_lines_c()}")

            val sm =
                it.map {
                    assert(it.file.name.startsWith("#"))
                    """  mv "${it.file.absolutePath}" "${it.file.parent}/${it.file.name.drop(1)}" """
                }
                    .joinToString("\n")

            logOLD.warn("\n$sm\n")

            assert(false)
        }

    return mps
}


val reg1001 = Regex("""[`$#@&]+""")
val reg1002 = Regex("""[`$#@&']+""")

fun replace_file_name1002(s: String): String {
    return s.replace(reg1002, "")
}


fun testreg1001() {

    // assert(false) { "9914" }

//    log_info("dt epoch secs: ${datetime_local_20200101.toEpochSecond(ZoneOffset.UTC)}")

    assert("abc$#@&d".replace(reg1001, "") == "abcd")
}


fun f_checkdirname(d: File): Boolean {
    val m = parse_map_from_dirlike_name(d.name)
    //        有些名称没有tt
    val ks2 = listOf("ct", "r", "ok", "tt")
    val ks = listOf("ct" /*, "r", "ok"*/)
    val yids = listOf("ytbid", "ytbip")
    assert(m.keys.containsAll(ks)) { "err1136 $d" }
    assert(m.keys.count { k -> k in yids } == 1) { "err1137 $d" }
    val yidkey = m.keys.first { it in yids }
    val ykv = m[yidkey]!!
    assert(ytb_idchars_my.containsAll(m[yidkey]!!.toSet())) { "err1147 $yidkey ${m[yidkey]}" }
    assert(ykv.length.let { it == 11 || it >= 13 }) { "err1149 $yidkey $ykv" }

    return true
}