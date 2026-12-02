package com.dkn.jvm.ccommon

import com.dkn.common.acommon.accumulateSum
import com.dkn.jvm.bcommon.isAscii
import com.dkn.jvm.bcommon.old.iprint_debug

import kotlinx.serialization.Serializable
typealias KxSerializable = Serializable
fun f_trim_by_accumulate(
    s: String, mlmt: Int,
    acc_len: (String) -> Int,
): String {
    assert(mlmt > 0)
    val sa: List<Int> = s.map { acc_len(it.toString()) }
    val b1: List<Int> = sa.accumulateSum()
    val b2: List<Int> = b1.mapIndexedNotNull { i, ac -> if (ac > mlmt) i else null }
    val b3: List<Int> = b2.drop(1)
    val i = if (b3.isNotEmpty()) b3[0] else null
    if (i == null) {
        return s
    } else {
        return s.take(i)
    }


}

fun f_cal_chinese_parts_for_directory(
    name_part2: String,
    lmt_bytes: Int,
    max_screen_width: Int = 25 * 2,
): String {

    /*
            lmt_bytes 上限字节数量
        有完善空间。是否改动 进一步再看。
        考虑方案一 最大字节140 最大字符110 ?
        name_part = name_part.replace(".", "-").replace(  # 替换掉点好 跟文件名好区别
            "_", "-"
        )  # 目录名中不能出现下划线
     */

    var name_part = name_part2.replace(".", "-")
        .replace("_", "-")

    iprint_debug("step65880 ${name_part}")


    /*

        # 为什么没有使用utf8的计算bytes的方式？当然 lmt_bytes基本是定长的 大概是一个常量。这里使用的50 也许是接近实际的 lmtbytes这个常量的？
        # 没有使用 lmtbytes 原因大概是这样计算出来太长了 超出屏幕显示范围 不方便操作 所以进行了限制。限制更短了。大概实际的字节总量在190个字节以内。
        # 汉字和ascii字符在屏幕上的宽度占比大概是2:1 这个算法体现了这个限制。英文不会太长。后面有断言确保正确，总之这样是没有问题。
        # 跟标准方法比较，相当于汉字越多，字节上限越高。字母越多上限越低。
     */

    name_part = f_trim_by_accumulate(
        name_part, lmt_bytes, acc_len = { s -> s.toByteArray().size } //lambda c: len(c.encode("utf-8"))
    )

    name_part = f_trim_by_accumulate(
        name_part,
        max_screen_width,
        acc_len = { s -> val c = s.get(0); if (c.isAscii()) 1 else 2 } //lambda c: len(c.encode("utf-8"))
    )
    assert(name_part.toByteArray().size <= lmt_bytes) { "err57430" }
//    assert len(r.encode("utf-8")) <= lmt_bytes, "err57430"
    return name_part


}