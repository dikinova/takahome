package com.takahome.server.jcommon

import com.dkn.dkmp.ytb.*
import com.dkn.jvm.bcommon.all_parent_dirs
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域_old
import java.io.File

fun f_文件名称是md5sums_txt(fn: String) = fn == "md5sums.txt"
fun f_文件名称是_Checksum_md5(fn: String) = fn == "checksum.md5"
fun f_绝对路径包含字符串hashpower(fpath: String) = "/hashpower/" in fpath || fpath.endsWith("/hashpower")
fun f_文件名称是否hashw开头(fn: String) = fn.startsWith("hashw.")
fun f_绝对路径包含字符串plists(fpath: String) = "/plists/" in fpath


fun pd_文件扩展名是mp4(f: File) = f.extension == ext_mp4
fun pd_文件扩展名是infojson(f: File) = f.name.endsWith(".info.json")

val exts_videodir =
    listOf(ext_mp4, ext_json, ext_jpg, ext_webp, ext_description, ext_md5, ext_txt, ext_7z)

fun pd_断言R30_文件扩展名在清单范围内(sfi: File): Boolean {
    return sfi.extension in exts_videodir
}


object FnPD {

    /*
    目录名称断言 PD10
    名称 ct-20 开头
     */
    inline fun PD10_目录名称CT20开头(pdir: File): Boolean {
        return pdir.name.startsWith(ytb_dir_header_CT20)

    }

    /*
    函数参数是一个目录的绝对路径。

    路径断言 PD15
    路径中的目录名称，不存在 _tmp_ 之类的目录 也不存在 __开头的目录
    f是一段相对路径。
    比如文件 /a/b/c/_tmp_/d/e/f 但是root-dir=/a/b/c/_tmp_/d 那么也是满足该条件的。
    所以不能使用绝对路径，而是只能使用相对路径.现在已经改为绝对路径。不再是相对路径。
     */
    private val _tmp_dname_exclude = listOf("_tmp_", "tmp", "_tmp")
    fun PD15_目录路径中不存在_tmp_之类的目录(f: String): Boolean {
        val oka = f.splitToSequence(File.separator)
            .all { dirname ->
                !dirname.startsWith("__")
                        && dirname !in _tmp_dname_exclude
            }

        return oka
    }

    /*

文件名称断言 PDmp4
    文件扩展名为 mp4
 */
    fun f_PDmp4_文件扩展名为mp4(f: SimpleFileItemJava): Boolean {
        val ok = f.isNormalFile && f.ext == "mp4"
        return ok
    }

    /*

文件断言 PD50
    至少有一个上级目录 满足 目录名称断言PD10
*/
    fun f_PD50(f: File): Boolean {
        val ok = f.all_parent_dirs()
            .any { PD10_目录名称CT20开头(it) }
        return ok
    }


    /*




文件名称断言 PD55
    解析文件名，可以获得一定的格式和基本数据，返回 id
    （常见的mp4文件往往是这种格式的名称 如果格式不符合则返回null）

        Learn-English-through-story-🍀-level-3-🍀-The-Ghost-Lover[C6kwoMHPiJ0].mp4
        parse_yid_from_filename


*/
    fun parse_yid_from_filename_(fn: String): String? {
        val yid = parse_yid_from_filename_by_最后一个正则匹配区域_old(fn)
        return yid
    }


}