package com.takahome.server.p30service.pgsql.recur


import com.dkn.common.acommon.SysBaseIfc
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.build_atsys_demo_jvm
import com.github.houbb.heaven.util.util.RandomUtil
import com.takahome.server.p35parser.search.hash_md5hex
import java.io.File


inline class MTime(val t: Long)
inline class MIndex(val i: Int)

fun MIndex.add(n: Int) = MIndex(i = this.i + n)


/*

这是我用递归思路完成的正确的版本。作为初步的版本，为后续的迭代版本提供代码主干。

这已经不是最原始的形式了。最原始的形式中，没有psotA参数。为了方便改造成循环迭代形式，才增加postA参数。
在真正的循环迭代版本完成之后，反而可以去掉postA参数。

在后续修改过程中，发现最好改成尾递归的形式。就是，下面这样的语句是不行的，还会对子问题的结果进一步处理。
这种情况 应该通过增加控制变量的形式，改成尾递归。
将数据返回之后的处理，变形为，返回之前的处理。

                    return listOf(MIndex(0)) + fab23(fs.drop(1), n - 1).map { MIndex(it.i + 1) }

改造成尾递归 或者循环的方式的一些总结

-   返回结果集合result，需要增加参数

-   post处理内容，需要增加参数

-   数据的只读复制，往往改造成边界数值参数。
    （如果使用subList之类的数据视图，仍然有创建小对象的性能损耗，作为小型应用代码是没问题的，作为高强度的系统级代码是不行的）



类似kotlin tailrec 这种可以自动，保证性的，将尾递归转化为循环代码的功能 在c# swift等其他语言中有看到吗
    Scheme、Haskell、Erlang/Elixir：这些语言的运行时（如 BEAM 虚拟机）将 TCO 视为核心特性，几乎总是保证的 。
        F#：作为 .NET 平台上的函数式语言，F# 编译器会主动将尾递归编译为循环，可以可靠地使用
    C++：主流编译器（GCC、Clang、MSVC）在开启优化（如 -O2/-O3）后，通常会进行尾递归优化 。但同样没有标准保证。为了强制编译器优化，C++ 社区正在推动 [[musttail]] 属性，它可以明确要求编译器进行尾调用
    对于 C# 和 Swift，最稳妥的做法仍然是手动将深度递归改写为循环，而不是依赖不可靠的编译器优化


 */
fun fab23_原始形式(fs: List<MTime>, n: Int, postA: Int = 0): List<MIndex> {
    assert(n > 0) { "n must be greater than 0" }
    assert(fs.isNotEmpty())
//    assert(fs.all { it.t > 0 })

    val fs_size = fs.size

    fun MIndex.post(): MIndex {
        return MIndex(i = this.i + postA)
    }

    when {

        fs_size == 1 -> {
            //表示以这个idx值结束的区间一个
            return listOf(MIndex(0).post())
        }

        n == 1 -> {
            return listOf(MIndex(fs_size - 1).post())
        }

        else -> {
            assert(fs_size >= 2 && n >= 2)
            //此处通过minOf 将target限定在一个合理的区间。
            val target = MIndex(minOf(fs_size / n, fs_size - 1))
            assert(target.i >= 0 && target.i <= fs_size - 1)

            when {
                target.i == 0 -> {
                    //最开始没有incrI控制变量，在后面还有map函数。
                    return listOf(MIndex(0).post()) + fab23_原始形式(
                        fs.drop(1),
                        n - 1,
                        postA + 1
                    )//.map { MIndex(it.i + 1) }
                }

                target.i == fs_size - 1 -> {
                    return listOf(MIndex(target.i).post())
                }

                else -> {
                    return listOf(MIndex(target.i).post()) +
                            fab23_原始形式(
                                fs.drop(target.i + 1),
                                n - 1, postA + (target.i + 1)
                            )//.map { MIndex(it.i + (target.i + 1)) }
                }
            }
        }
    }
}

tailrec fun fab23B_尾递归版本(
    fs: List<MTime>,
    n: Int,
    postA: Int = 0,
    //增加一个累计最终结果的集合参数。而这个集合也将同时作为最终的返回值。
    result: MutableList<MIndex> = mutableListOf()
): List<MIndex> {
    /*
    此处已经符合尾递归，编译器会自动优化为循环。
    真正的性能损耗，还是存在一些关键点。比如 list.drop
    可以改成另外一个性能损耗较小的方案 list.subList 就仅仅创建视图对象，而不是重新分配元素。
    基本上 改成尾递归 而且使用sublist之后 性能基本达到足够使用的情况。如果不出关键代码 跟直接循环的差别不是很大了。
     */
    assert(n > 0) { "n must be greater than 0" }
    assert(fs.isNotEmpty())

    val fs_size = fs.size

    fun MIndex.post(): MIndex {
        return MIndex(i = this.i + postA)
    }

    when {

        fs_size == 1 -> {
            //表示以这个idx值结束的区间一个
            result.add(MIndex(0).post())
            return result
        }

        n == 1 -> {
            result.add(MIndex(fs_size - 1).post())
            return result
        }

        else -> {
            assert(fs_size >= 2 && n >= 2)
            //此处通过minOf 将target限定在一个合理的区间。
            val target = MIndex(minOf(fs_size / n, fs_size - 1))
            assert(target.i >= 0 && target.i <= fs_size - 1)

            when {
                target.i == 0 -> {
                    //最开始没有incrI控制变量，在后面还有map函数。
                    result.add(MIndex(0).post())
                    fab23B_尾递归版本(
                        fs.subList(1, fs_size),
//                        fs.drop(1),
                        n - 1,
                        postA + 1, result = result
                    )
                    return result
                }

                target.i == fs_size - 1 -> {
                    result.add(MIndex(target.i).post())
                    return result
                }

                else -> {
                    result.add(MIndex(target.i).post())
                    fab23B_尾递归版本(
                        fs.subList(target.i + 1, fs_size),
//                        fs.drop(target.i + 1),
                        n - 1, postA + (target.i + 1), result = result
                    )
                    return result
                }
            }
        }
    }
}


fun fab23C_循环迭代版本(fs: List<MTime>, n: Int): List<MIndex> {
    /*

     */
    assert(n > 0) { "n must be greater than 0" }
    assert(fs.isNotEmpty())

    val postA = 0
    val result = mutableListOf<MIndex>()

    /*
    area-a
     */

    var fssize_delta = 0
    var n_delta = 0
    var postA_delta = 0

    while (true) {

        /*
        area-b

         */
        val fs_size = fs.size + fssize_delta
        val n = n + n_delta
        val postA = postA + postA_delta

        fun MIndex.post(): MIndex {
            return MIndex(i = this.i + postA)
        }

        when {

            fs_size == 1 -> {
                //表示以这个idx值结束的区间一个
                result.add(MIndex(0).post())
                break
            }

            n == 1 -> {
                result.add(MIndex(fs_size - 1).post())
                break
            }

            else -> {
                assert(fs_size >= 2 && n >= 2)
                //此处通过minOf 将target限定在一个合理的区间。
                val target = MIndex(minOf(fs_size / n, fs_size - 1))
                assert(target.i >= 0 && target.i <= fs_size - 1)

                when {
                    target.i == 0 -> {
                        //最开始没有incrI控制变量，在后面还有map函数。
                        result.add(MIndex(0).post())
                        fssize_delta += -1
                        n_delta += -1
                        postA_delta += 1

                    }

                    target.i == fs_size - 1 -> {
                        result.add(MIndex(target.i).post())
                        break
                    }

                    else -> {
                        result.add(MIndex(target.i).post())
                        fssize_delta += -(target.i + 1)
                        n_delta += -1
                        postA_delta += (target.i + 1)
                    }
                }
            }
        }

        /*
        area-c

        after handle

         */


    }

    return result


}


fun fab23b_AI给出错误的版本(fs: List<MTime>, n: Int): List<MIndex> {

    /*
    这是ai转换完成的。可惜 大概率是错误的。
    因为并不是完全按照 递归版本的逻辑走的。！！！！
    居然是错误的误导性的版本。fuck

     */
    require(n > 0) { "n must be greater than 0" }
    require(fs.isNotEmpty() && fs.all { it.t > 0 })

    if (fs.size == 1) {
        return listOf(MIndex(0))
    }

    if (n == 1) {
        return listOf(MIndex(fs.size - 1))
    }

    val result = ArrayList<MIndex>()

    var offset = 0
    var size = fs.size
    var remainN = n

    while (true) {

        val target = minOf(
            size / remainN,
            size - 1
        )

        when {
            target == 0 -> {
                result.add(MIndex(offset))

                offset++
                size--
                remainN--
            }

            target == size - 1 -> {
                result.add(MIndex(offset + target))
                break
            }

            else -> {
                result.add(MIndex(offset + target))

                offset += target + 1
                size -= target + 1
                remainN--
            }
        }
    }

    return result
}


fun main() {

    SysBaseIfc.curr = SysBaseIfc.build_atsys_demo_jvm()
    AT3._tmp_dir = File("/tmp")

    fun List<MIndex>.printhash(pr: Boolean = false): String {
        val h = this.map { it.i }.joinToString(",").hash_md5hex()
        if (pr) {
            println(h)
        }
        return h
    }

    println("step82846")
    val aa = listOf<Long>(1, 2, 5, 12, 14, 17, 17, 18, 123, 145, 189, 200)
    val r = fab23_原始形式(aa.map { MTime(it) }, 5)

    println("step97035")

    var runtime = 0L

    (0..130).forEach { i ->
        val L = 100000
        val bb = (0..L).map { RandomUtil.random(L).toLong() + 1 }.map { MTime(it) }.sortedBy { it.t }
        val N = RandomUtil.random(1000) + 1
        println("$i begin")
        val start = System.nanoTime()
        val ra = fab23_原始形式(bb, N)
//        val rb = fab23B_尾递归版本(bb, N)
//        val rc = fab23C_循环迭代版本(bb, N)
//        ATassert(ra.printhash() == rb.printhash()) { "err73146" }
//        ATassert(ra.printhash() == rc.printhash()) { "err73146" }
        val elapsed = System.nanoTime() - start
        if (i > 30) {
            runtime += elapsed
        }
        println("$i end")
    }

    println("runtime $runtime")

    println("all ok")

    /*

3个函数的性能测试 简单的运行 打印出来的数据。并不稳定，可以看到一些简单的对比。尾递归版本比循环版本，性能更好，这个结果未必是正确的。
runtime 13,521,191,801
runtime 2,246,686
runtime 11,158,080

     */
}



