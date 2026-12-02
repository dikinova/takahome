package com.dkn.jvm.ytbtool

import kotlin.concurrent.atomics.ExperimentalAtomicApi


@OptIn(ExperimentalAtomicApi::class)
fun String.trim_right_by_bytes_limit(n: Int): String {
    /*
    将字符串从right截断 确保其字节个数最多不超过n个字节

    我自己写了一个简单版本。似乎有问题。
    ai给了一个版本 非常复杂。但是运行得更正常。

     */
    lateinit var r: String

    if (true) {
        //这是ai给的版本 是最正确的版本。

        /*

        Linux 限制的是 UTF-8 bytes，而不是 code point 数，也不是用户看到的字符数。

        因此对于你的场景，最准确的处理顺序其实是：

        String
         ↓
        Unicode code point / grapheme cluster 边界
         ↓
        UTF-8 编码
         ↓
        ≤ 255 bytes

        如果只是为了避免 emoji 被截断，按 code point 已经足够；
        如果还希望连 👨‍👩‍👧‍👦 这种组合 emoji 都绝对不能从中间截断，则应该进一步按 Unicode grapheme cluster 截断。
        Java 本身也有相应的 BreakIterator 可以做这个事情。


         */
        r = truncateUtf8(this, n)
    }

    L这是简单循环的版本但是计算char字节的地方有严重问题@ if (false) {
        when {
            this.isEmpty() -> return this
            n == 0 -> return ""
        }

        var acc = 0
        var badIdx = 0
        for ((i, c) in this.withIndex()) {
            val bs = c.toString().toByteArray().size
            //加上当前c绝对不行
            if (acc <= n && acc + bs > n) {
                badIdx = i
            }
        }

        val chars = if (badIdx == 0) 0 else badIdx
        r = this.take(chars)


    }

    L这是我实现的一个尾递归版本@ if (false) {
        /*
        写这个代码 只是为了练习递归如何改动为迭代的过程。

        这个版本在划分字符方面 有bug 对emoji字符并不兼容 会将emoji字符划分为2个字符。
        这是java string char本身的问题造成的。
        不是我代码的问题。
         */

        var _result = 0

        tailrec fun ftrim(strData: String, n: Int, _roffset: Int): Int {
            /*

            返回值是 右侧 需要 截断的 char个数
            确保截断之后 字节个数 <=n


             */
            val str = strData.substring(0, strData.length - _roffset)

            val str_chars = str.length
            val str_bs = str.toByteArray().size

            require(str_chars >= 0 && n >= 0)

            when {
                str_chars == 0 -> {
                    _result += 0
                    return _result
                }

                n == 0 -> {
                    _result += str_chars
                    return _result
                }

                str_bs <= n -> {
//                    return 0

                    _result += 0
                    return _result
                }

                else -> {
                    require(str_bs > n && n >= 1)

                    val last_bs = str.takeLast(1).toByteArray().size
                    val remain_bs = str_bs - last_bs

                    when {
                        remain_bs <= n -> {
//                            return 1

                            _result += 1
                            return _result
                        }

                        else -> {
                            require(remain_bs > n)

//                            return 1 + ftrim(str.dropLast(1), n)

                            _result += 1
                            ftrim(strData, n, _roffset = _roffset + 1)
                            return _result
                        }


                    }
                }

            }


        }

        val rcn = ftrim(this, n, _roffset = 0)
        r = this.dropLast(rcn)

    }

    if (false) {
        println("input:$this n:$n out:$r")
    }

    return r
}

fun main() {

    val str = "hello大\uD83D\uDE00家好"

    "hello".trim_right_by_bytes_limit(2)
    "hello".trim_right_by_bytes_limit(5)

    str.trim_right_by_bytes_limit(4)
    str.trim_right_by_bytes_limit(5)
    str.trim_right_by_bytes_limit(6)
    str.trim_right_by_bytes_limit(7)
    str.trim_right_by_bytes_limit(8)
    str.trim_right_by_bytes_limit(9)
    str.trim_right_by_bytes_limit(10)
    str.trim_right_by_bytes_limit(11)
    str.trim_right_by_bytes_limit(12)
    str.trim_right_by_bytes_limit(13)


    /*

    A       → 1 byte
中      → 3 bytes
😀      → 4 bytes

input:hello大😀家好 n:4 out:hell
input:hello大😀家好 n:5 out:hello
input:hello大😀家好 n:6 out:hello
input:hello大😀家好 n:7 out:hello
input:hello大😀家好 n:8 out:hello大
input:hello大😀家好 n:9 out:hello大
input:hello大😀家好 n:10 out:hello大
input:hello大😀家好 n:11 out:hello大
input:hello大😀家好 n:12 out:hello大😀
input:hello大😀家好 n:13 out:hello大😀


     */


}


private fun truncateUtf8(str: String, maxBytes: Int = 255): String {
    require(maxBytes >= 0)

    var bytes = 0
    var end = 0

    for (i in str.indices) {
        val c = str[i]

        // 一个 Unicode code point 可能由两个 UTF-16 Char 组成
        val codePoint: Int
        val charCount: Int

        if (c.isHighSurrogate() && i + 1 < str.length && str[i + 1].isLowSurrogate()) {
            codePoint = Character.toCodePoint(c, str[i + 1])
            charCount = 2
        } else {
            codePoint = c.code
            charCount = 1
        }

        val byteCount = when {
            codePoint <= 0x7F -> 1
            codePoint <= 0x7FF -> 2
            codePoint <= 0xFFFF -> 3
            else -> 4
        }

        if (bytes + byteCount > maxBytes) {
            break
        }

        bytes += byteCount
        end += charCount
    }

    return str.substring(0, end)
}




