package com.dkn.jvm.ytbtool

//import com.dkn.bcommon.old.logOLD
import com.dkn.common.acommon.SysBaseIfc
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.reg_spaces
import com.dkn.common.acommon.ytb.is_yid_original
import com.dkn.common.acommon.ytb.to_yid_original
import com.dkn.dkmp.ytb.*
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.file.MyFileUtil
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava.Companion.to_simple_line
import com.dkn.jvm.bcommon.isAscii
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.build_atsys_demo_jvm
import com.dkn.jvm.dcommon.listFilesAsList
import java.io.File

fun ytb_file_filter_RA_类似mp4文件的名称格式(it: SimpleFileItemJava): Boolean {
    return it.ext in listOf(ext_jpg, ext_webp, ext_mp4)
            || it.name.endsWith(".info.json")
}

fun parse_mp4_fname_yvid(name: String): ParseResMp4? {


    /*
    m3u8文件的规范似乎有bug 要求文件名称的第一个字符不能是#符号。

    注意 matchEntire 与 find之类的逻辑是有巨大差别的。不要用错。

     */

//    ytb_mp4_name_regex_a.matchEntire()
    val mgv = ytb_mp4_name_regex_a.matchEntire(name)?.groupValues ?: return null

    val titlep = mgv[1]
    val idp = mgv[2]
    val f2p = if (mgv.size > 3) mgv[3] else null

    return ParseResMp4(titlep, idp, f2p)


}

fun parse_yid(sfi: SimpleFileItemJava, pit: SimpleFileItemJava?): String? {
    /*
    非常关键的一个函数。

    试图从文件名称或者目录名称中计算出匹配的yvid or ypid

    sfi可能是目录 也可能是普通文件。sfi的目录可能是video 也可能是plist
    pit是父目录对应的元素（如果存在父目录的话。本程序中，父目录一般总是存在的）。

    这些格式，规则可能是不明确的，只能逐步试探。而且可能发生增加或者变动。

    好解析的格式
        mp4
        info.json

        md5


    todo
        写一个程序，将repo中的所有jpg都转换为webp格式



     */

    val yids = listOf("ytbid", "ytbip")

    when {
        (sfi.isDir) -> {
            val m = parse_map_from_dirlike_name(sfi.name)
            val yidkey = m.keys.firstOrNull { it in yids }

            val r3 = if (yidkey == null) null else (m[yidkey!!]!!.to_yid_original())
            return r3
        }

        else -> {
            assert(sfi.isNormalFile) { "err64120 ${to_simple_line(sfi)}" }

            when {
                ytb_file_filter_RA_类似mp4文件的名称格式(sfi) -> {
                    val yid = parse_yid_from_filename_by_最后一个正则匹配区域_old(sfi.name)
                    if (yid == null) {
                        appLogger.warn("warn72962 parse_yid ${sfi.path} $yid")
                    }
                    return yid //?: throw NullPointerException("err662 ${s.path} $yid")
                }

                ytb_file_filter_RB_某种request文件(sfi) -> {
                    assert(pit != null && pit.isDir) { "err229" }
                    return parse_yid(pit!!, null)
                }

                else -> {
                    val yid = parse_yid_from_filename_by_最后一个正则匹配区域_old(sfi.name)
                    if (yid != null) {
                        return yid
                    } else {
                        assert(pit != null && pit.isDir) { "err229" }
                        return parse_yid(pit!!, null)
                    }
                }
            }
        }
    }
}


fun parse_yvid(s: SimpleFileItemJava, pit: SimpleFileItemJava?): String? {
    val yid = parse_yid(s, pit)
    return if (yid == null) yid else if (yid.length == YvidLen) yid else null
}

fun parse_ypip(s: SimpleFileItemJava, pit: SimpleFileItemJava?): String? {
    val yid = parse_yid(s, pit)
    return if (yid == null) null else if (yid.length == YvidLen) null else yid

}

fun parse_map_from_dirlike_name(dname: String): Map<String, String?> {
    /*
    如果传入普通文件的名称，那么需要提前去掉扩展名。
     */
    val ass = dname.split("_")
    val r = ass.associate { a ->
        val ai = a.indexOf("-")
        if (ai < 0) Pair(a, null) else Pair(a.take(ai), a.drop(ai + 1))
    }
    return r
}

fun parse_yid_from_filename_by_最后一个正则匹配区域_old(fname: String): String? {
    /*
    比如从mp4文件名称中提取。
    从文件名称中找出最后一个匹配 [2342432]的匹配内容。
    返回值已经去掉两端括号。
    不能支持目录名称的。
     */
    val mvs = reg_yvid_or_ypid_original_bracket_b.findAll(fname).toList()
    val ok = mvs.isNotEmpty()
    if (!ok) {
        return null
    }
    //去掉两个方括号 []
    val yid = mvs.last().value.drop(1).dropLast(1)

    if (!yid.is_yid_original()) {
        return null
    }
    return yid
}


fun parse_yid_from_filename_by_最后一个正则匹配区域(fname: String): YtbIdJava? {
    /*
    比如从mp4文件名称中提取。
    从文件名称中找出最后一个匹配 [2342432]的匹配内容。
    返回值已经去掉两端括号。
    不能支持目录名称的。
     */
    return parse_yid_from_filename_by_最后一个正则匹配区域_old(fname)?.toYtbIdJava()?.also {
        AT2.assert_(it.is_yvid || it.is_ypid) { "err64479 $it" }
    }
}

fun parse_yid_from_filename_202509标准(file: File, yvid: String): Boolean {
    /*

    这个函数不应该抛出异常。数据不正常返回null。

     简单原则，用 [yvid] 正则表达式匹配 最后一个匹配项目返回即可。
     理论上，可以匹配 yvid or ypid


DV目录之下的
 request-json
 	_request_dddd_[yvid].json

 result-json
 	_result_dddd_[yvid].json

 md5
 	_gen_dddd_[yvid].md5

 ffpg-json
 	_gen_dddd_[yvid].ffpg.json

 mp4
 info.json
 webp
 description


     */

    fun _fsingle(f: File): String? {
        val is_request_json by lazy {
            f.extension == ext_json && f.name.startsWith("_request_")
        }
        val is_result_json by lazy {
            f.extension == ext_json && f.name.startsWith("_result_")
        }
        val is_md5 by lazy {
            f.extension == ext_md5 && f.name.startsWith("_gen_")

        }
        val is_ffpg_json by lazy {
            f.extension == ext_json && f.name.startsWith("_gen_")
        }
        return null

    }

    when {
        file.extension == ext_mp4 -> {
            val r = parse_mp4_fname_yvid(file.name)!!.is_normal_规范的mp4名称()
            if (!r) {
                log2_debug("err38220 bad mp4 filename. $file ${parse_mp4_fname_yvid(file.name)}")
                return false
            }
        }
    }

    return parse_yid_from_filename_2025OLDA标准(file.name, yvid)

}


fun parse_yid_from_filename_2025OLDA标准(fname: String, yvid: String): Boolean {
    if (fname == "checksum.md5") {
        return true
    }
    if (fname.to_normalize_fname_规范化文件名称中的字符2025() != fname) {
        log2_debug("err16777 bad fname. file:$fname")
        return false
    }

    return parse_yid_from_filename_by_最后一个正则匹配区域(fname)?.let { ytbid ->
        ytbid.yvid == yvid
    } ?: false
}


fun f_normalize_name_所有文件名称规范化(
    sfis: Collection<SimpleFileItemJava>,
    auto_rename: Boolean = false,
    handler: (String) -> String = ::normalize_fname_规范化文件名称中的字符_2026,
): Int {

    var cnt = 0
    L对文件名称进行规范化@ run {
        sfis.asSequence()
            .filter { it.isNormalFile }
            .forEach {
                val tname = handler(it.name)
                if (tname != it.name) {
                    cnt += 1
                    if (auto_rename) {
                        val tfile = File(it.file.parentFile, tname)
                        ATAssert(tfile.exists().not()) { "err7785 $tfile" }
                        MyFileUtil.moveFile(it.file, tfile)
                        log2_debug("step25090 from:${it.file} to:${tfile}")

                    }
                }
            }
        //    assert(cnt == 0) { "err7788 bad names. need restart. $cnt" }
    }


    sfis.asSequence()
        .filter { it.isDir }
        .forEach {
            val tname = handler(it.name)
            if (tname != it.name) {
                cnt += 1
                if (auto_rename) {
                    val tfile = File(it.file.parentFile, tname)
                    ATAssert(tfile.exists().not()) { "err7798 $tfile" }
                    MyFileUtil.moveDirectory(it.file, tfile)
                    log2_debug("step36905 from:${it.file} to:${tfile}")
                }
            }
        }

    return cnt

}

class YtbRepoUtil2 {
    companion object {
        /*

windows文件名称

# 禁止使用的字符
< > : " / \ | ? *

# 允许使用的主要标点符号
! @ # $ % ^ & ( ) - _ = + [ ] { } ; ' , . ~ `


!@$%^&()-_=+[]{};,.

长度限制
最大路径长度: 260字符（Windows 10之前）
最大路径长度: 32,767字符（Windows 10+，需要启用长路径支持）
实际建议: 保持文件名在100字符以内

linux

单个文件名的长度限制很长（通常 255 个字节），整个路径名的限制更长（通常 4096 个字节），对于绝大多数情况都足够用了。


         */


        val good_puns: List<Char> = run {

            // 必须允许空格 方括号等基本符号 必须包括yvid ypid之中的所有字符。
            // 单引号 双引号 绝对不能有。
            // fuck 为什么会允许逗号？ 应该去掉！！

            """.-_+[ ]!%""".toList()
        }
        val good_puns_code: List<Int> by lazy { good_puns.map { it.code } }

        @Deprecated("")
        fun f_is_good_char(c: Char): Boolean {
            return !c.isAscii()
                    || c.isLetterOrDigit()
                    || c in good_puns
        }

    }
}

@Deprecated("")
fun normalize_fname_规范化文件名称中的字符_2025(name: String): String {
    //注意 不能随便改动 letter,digit and -_+[]符号 这些符号出现在yid中 如果修改 肯定会出错
    var nname = name.asSequence()
        .map { c: Char -> if (YtbRepoUtil2.f_is_good_char(c)) c else ' ' }
        .joinToString(separator = "")
//          //多个连续s符号转换为1个空格
    nname = nname.replace(reg_spaces, " ")
    // 将两端的空白去掉
    nname = nname.trim()
    return nname
}

fun normalize_fname_规范化文件名称中的字符_2026(name: String): String {
    /*

    //注意 不能随便改动 letter,digit and -_+[]符号 这些符号出现在yid中 如果修改 肯定会出错
     */
    var nname = cleanFileName(name)
    //多个连续s符号转换为1个空格
    nname = nname.replace(reg_spaces, " ")
    // 将两端的空白去掉
    nname = nname.trim()
    return nname
}

private fun cleanFileName(filename: String): String {
    /*
    这个版本 不再是使用char 而是CodePoint

    比2025版本更严格。会去掉所有的emoji 还有各种符号，unicode之中的符号。

     */
    val good_puns = YtbRepoUtil2.good_puns_code
    val blank_code = ' '.code
    return filename.codePoints()
        .map { cp: Int ->
            val ok = Character.isLetterOrDigit(cp) ||
                    Character.isWhitespace(cp) ||
                    cp in good_puns
            if (ok) cp else blank_code
        }
//        .filter { cp: Int ->
//
////                    cp == '.'.code ||
////                    cp == '_'.code ||
////                    cp == '-'.code ||
////                    cp == '('.code ||
////                    cp == ')'.code
//        }
        .collect(
            { StringBuilder() },
            { sb, cp -> sb.appendCodePoint(cp) },
            { a, b -> a.append(b) }
        )
        .toString()
}


fun String.all_is_ascii(): Boolean {
    return this.all { it.isAscii() }
}

@Deprecated("")
fun String.to_normalize_fname_规范化文件名称中的字符2025(): String {
    return normalize_fname_规范化文件名称中的字符_2025(this)
}

fun String.to_normalized_filename_v2026(): String {
    return normalize_fname_规范化文件名称中的字符_2026(this)
}

class DirNameParts(
    val dirname: String,
    var ct: String,
    var r: Long?,
    var ok: Boolean?,
    var tt: String?,
    var ytbid_encoded: String?,
    var ytbip_encoded: String?,
) {
    var m: Map<String, String?>? = null
    fun to_filename_a(): String {
        val yidpart = if (ytbid_encoded != null) "ytbid-$ytbid_encoded" else "ytbip-$ytbip_encoded"
        val a = "ct-%s_r-%s_ok-%s_tt-%s_%s".format(ct, r, if (ok == true) "yes" else "no", tt, yidpart)
        return a
    }

    val ok_really get() = ok ?: true
    val ok_not get() = !ok_really

    companion object {
        val CTHeader_ = CTHeader
        val CTBegin_ = CTBegin
        val _ok_value = listOf("yes", "y", "ok")//实际真实使用的仅仅是 yes 其他单词都没有使用。
        fun parse_dir_name(dir_name: String): DirNameParts? {
            if (dir_name.startsWith(CTBegin_).not()) {
                return null
            }
            val m = parse_map_from_dirlike_name(dir_name)
            if (!m.containsKey(CTHeader_)) {
                return null
            }
            return DirNameParts(
                dirname = dir_name,
                ct = m[CTHeader_]!!,
                r = m["r"]?.toLong(),
                ok = if ("ok" in m) {
                    if (m["ok"] in _ok_value) true else false
                } else null,
                tt = m["tt"],
                ytbid_encoded = m["ytbid"],
                ytbip_encoded = m["ytbip"],
            ).apply {
                this.m = m
            }
        }
    }


}

fun parse_dir_parts_from_dir_name(dirname: String): DirNameParts? {
    return DirNameParts.parse_dir_name(dirname)
}

val CTHeader = "ct"// "ct"
val CTBegin = "ct-"


fun main22() {

    SysBaseIfc.curr = SysBaseIfc.build_atsys_demo_jvm()

    var dir =
        "/mnt/s_hot/_DISC_R_BAK/ytb_download/202412/ct-2024-11-06_r-10000306_ok-yes_tt-[NA]-“北静-对话-格雷老师”：作为所谓的外国人，我_ytbid-UMS1w+BJNuE/"

    dir =
        "/mnt/s/_DISC_S_/ytb_download_server/sdownload/2025-11/ct-2025-11-21_r-0708098_ok-no-ErrEtc-EOF-occurred_tt-DW Travel_ytbid-yADcXJXbGyY/"
    dir.toFile().listFilesAsList()
        .forEach {
            parse_yid_from_filename_2025OLDA标准(it.name, "abc").NN("err50633 $it")
        }

    val fname =
        "202412/ct-2024-11-06_r-10000306_ok-yes_tt-[NA]-“北静-对话-格雷老师”：作为所谓的外国人，我_ytbid-UMS1w+BJNuE, /takahome/repo/ytb_download/202412/ct-2024-11-06_r-10000306_ok-yes_tt-[NA]-“北静-对话-格雷老师”：作为所谓的外国人，我_ytbid-UMS1w+BJNuE"


    println("all ok")
}