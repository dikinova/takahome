package com.takahome.server.p35parser

import com.dkn.jvm.bcommon.etc.DateTimeUtils
import com.takahome.server.p33download.zetc.getTodayHour_epoch
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.days


val alphabet: String = ('a'..'z').joinToString("")

fun f_neardays_str(
    n: Int,
    formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
): List<String> {
    /*
    比如 返回最近15天的日期的字符串
    20260101 20260102 ... 直到今天为止
     */
    assert(n > 0) { "err88702" }

    // 1. 定义格式化器，模式为 "yyyyMMdd"
//    val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
    val today = getTodayHour_epoch(hour = 1)
    val dtstrs = (-n..0).map { today + 1.days.inWholeMilliseconds * it }
        .map {
            val ldt = DateTimeUtils.epochMillisToLocalDateTime(it)
            ldt.format(formatter)
        }

    return dtstrs
}

val _yvid_match_char_regex = Regex("[a-zA-Z]")

fun ytbid_findLeftmostAndRightmostMatches_lower(s: String): Pair<Char, Char> {

    val leftmost = _yvid_match_char_regex.find(s)!!.value.first()
    val rightmost = _yvid_match_char_regex.findAll(s).lastOrNull()!!.value.first()

    return Pair(leftmost.lowercaseChar(), rightmost.lowercaseChar())
}


/*

生成的脚本可以在142上直接运行（因为ln并不会检查目标文件是否存在) 目录路径拷贝过去
cd /mnt/s/_DISC_S_/2025etc/prod_v100/etc/
export LinksDir="/media/d/ytb_video"
bash create-links-v2-4619.txt

删除目录下的所有文件 包括软链接的安全方式
find . -mindepth 1 -delete

    具体行为取决于 find 遇到的是软链接本身还是软链接指向的目录：

    如果 find 匹配到的是一个软链接文件（无论指向文件还是目录）

    -delete 会只删除这个软链接文件本身，而不会删除它所指向的原始文件或目录。

    这是最安全、最常见的情况。

    如果 find 匹配到的是一个目录，且该目录是通过软链接进入的

    这需要特别小心。

    如果你使用了 find -L 选项（follow symlinks），find 会跟踪软链接进入其指向的目录。然后 -delete 会删除该目录下的原始文件。

    但 find 默认（不使用 -L）不会跟踪链接进入目录，所以不会发生这种事。




    视频基于mtime 最近日期的展示（最近15天）
        这个要依赖于dir-name-ct字段的数值来进行 而不是文件的mtime


    视频基于utime 最近日期的展示（最近15天）
        ud-20260402

    应用启动 则进行刷新。
        后续一周之后 可以升级为自动周期执行。

    视频展示的目录下增加同名的webp文件。

        方便在jellyfin中设置封面。
        同时创建一个 folder.webp文件。（满足jellyfin的规则）
        可以在alist手动设置隐藏webp


 */