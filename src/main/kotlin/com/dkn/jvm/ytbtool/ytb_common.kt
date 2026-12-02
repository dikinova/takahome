package com.dkn.jvm.ytbtool

//import org.example.project.etc.old.log

import com.dkn.common.acommon.reg_dashes
import com.dkn.common.acommon.reg_spaces
import com.dkn.common.acommon.remove_all_puncts
import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import com.dkn.dkmp.ytb.Yvid_demo
import com.dkn.dkmp.ytb.ytb_mp4_name_regex_a
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import java.io.File


class YtbRepoUtil {
    companion object {

        fun f_filename_title格式整理(s: String): String {
            /*
              这只是用作文件名称的局部。

                字符替换
                    多个空白符号合并为1个
                    ._替换为-
                    多个-合并为1个
                    双引号替换为单引号'

              可能存在有些符号需要去掉
                    目前明确的是#符号 比如 #一个小说.mp4 这种文件名写在 m3u8中是不能正常播放的。
              #在m3u8中是特殊字符

             */
            val regb = Regex("""[\.\_]+""")

            return s.trim()
                .replace(reg_spaces, " ")
                .replace(regb, "-")
                .replace(reg_dashes, "-")
                .replace('"', '\'')
                .let {
                    var t = it
                    while (t.startsWith("#"))
                        t = t.drop(1)
                    t
                }
        }


        fun f_filename_长度限制计算(
            base_part: String,
            var_part: String,
            lmt_chars: Int = 110,
            lmt_bytes: Int = 200,
            lmt_screen_varpart: Int = 60,
        ): String {
            /*
            base_part 已经有的固定部分 不可变动的部分
            varpart 是变动部分 需要计算截取位置的部分
            lmtbytes 字节上限
            lmtpoint 字符上限

            还有一个屏幕宽度的计算 ascii=1 other=2的计算方式
             */
            assert(base_part.length > 0)
            fun f_len(c: Char) = 1
            fun f_bytes(c: Char) = c.toString().toByteArray(Charsets.UTF_8).size
            fun f_screen(c: Char) = if (f_bytes(c) == 1) 1 else 2

            val lmt_screen = lmt_screen_varpart + base_part.map { f_screen(it) }.sum()

            val dummystr = base_part + var_part

            fun List<Int>.accu(): Array<Int> {
                val bs = this
                return bs.mapIndexed { idx, i -> bs.take(idx + 1).sum() }.toTypedArray()
                //[1,3,6,8,9]
            }

            val accu_chars = dummystr.map { f_len(it) }.accu()
            var accu_bytes = dummystr.map { f_bytes(it) }.accu() //[1,2,3,2,1]
            var accu_screen = dummystr.map { f_screen(it) }.accu()

            assert(accu_chars.size == accu_bytes.size && accu_chars.size == accu_screen.size)

            for (idx in 0 until accu_chars.size) {
                val ok = accu_chars[idx] <= lmt_chars
                        && accu_bytes[idx] <= lmt_bytes
                        && accu_screen[idx] <= lmt_screen
                if (!ok) {
                    val n = idx - base_part.length
                    assert(n >= 1)
                    val r = var_part.take(n)
                    return r
                }
            }
            return var_part

        }


    }
}


fun ytb_file_filter_RB_某种request文件(it: SimpleFileItemJava): Boolean {

    val reqjson = it.name.startsWith("_request")
            && it.name.endsWith("json")
//            && it.name==""
//    val resjson = it.name.startsWith("_request") && it.name.endsWith("json")
    if (it.name in listOf("request.json", "_result.json", "result.json") || reqjson) {
        return true
    }
    return false
//        return it.ext in listOf(ext_jpg, ext_webp, ext_mp4)
//                || it.name.endsWith(".info.json")
}


fun ftest_parseurl() {
    val fastr = "/mnt/ss/_DISC_S_/ytb_download_server/sdownload/化论与伪科学[e-fuO-GjTA8].mp4"
    val faurl = File(fastr).toURI().toURL()
    assert(parseYtbItemFromStrLine(fastr)!!.ytbid == "e-fuO-GjTA8")
    assert(parseYtbItemFromStrLine(("https://www.youtube.com/watch?v=JnJMZII-KX0&list=123"))!!.ytbid == "JnJMZII-KX0")
    assert(parseYtbItemFromStrLine(("https://www.youtube.com/watch?v=x_WiuxYq-Io"))!!.ytbid == "x_WiuxYq-Io")
    assert(parseYtbItemFromStrLine(("https://www.youtube.com/watch?v=JnJMZII-KX0&list=PLpr1zUR-_qIMyts2vzs7KnaeQxHHJmVEZ&index=1"))!!.ytbip == "PLpr1zUR-_qIMyts2vzs7KnaeQxHHJmVEZ")


}


data class DGroupKey(val p_ip: String?, val id: String?)


fun ftest_filename_trim_part() {
    val r = YtbRepoUtil.f_filename_长度限制计算("abcdefg", "abc大家好defg", lmt_chars = 15, lmt_bytes = 19)
//    logmsg()

    val r2 = YtbRepoUtil.f_filename_title格式整理("""    大家   好abc'..__"xyz._---def """)


    val ytbid = Yvid_demo
    assert(ytb_mp4_name_regex_a.matches("abddd[$ytbid].f123.mp4"))
    assert(ytb_mp4_name_regex_a.matches("ab大家好ddd[$ytbid].mp4"))


    val raa = parse_mp4_fname_yvid("sfsfsfsf[$ytbid].f123.mp4")
    val rab = parse_mp4_fname_yvid("ab大家好ddd[$ytbid].mp4")
    val rabc = parse_mp4_fname_yvid("逐个点评那些挺“亿人”的大V。有[488BzFKr96E].mp4")
    val rabcd = parse_mp4_fname_yvid("#逐个点评那些挺“亿人”的大V。有[488BzFKr96E].mp4")

//    logmsg()

}


fun String.to_chaids_simple_map_a(): LinkedHashMap<String, String> {
    return this.to_chaid_pairs_simple_a()
        .associateTo(LinkedHashMap<String, String>()) { it }
}

fun String.to_chaid_pairs_simple_a(): List<Pair<String, String>> {
    val r = this.trimIndent()
        .splitLinesSimple2025aTextPreprocessor()
        .map { ln ->
            val sp = ln.split(",", limit = 2).map { it.trim() }
            val cname: String = if (sp.size == 1) "" else {
                sp[1].replace(reg_spaces, "")
                    .remove_all_puncts()
            }
            Pair(sp[0], cname)
        }
    return r

}


fun f_cal_trim_计算最大左侧子串(s: String, maxbytes: Int, maxchars: Int): String {
    /*
    求解一个最大子串，从右侧截断，满足最大字节数和最大字符数的上限限制。
     */

    assert(maxbytes >= 0 && maxchars >= 0)
    return when {
        s.isEmpty() || maxbytes == 0 || maxchars == 0 -> ""

        s.length <= maxchars && s.toByteArray().size <= maxbytes -> s

        else -> f_cal_trim_计算最大左侧子串(s.dropLast(1), maxbytes, maxchars)

    }

}


val appYtdlpCmd: String
    get() {
        return "yt-dlp"
    }

