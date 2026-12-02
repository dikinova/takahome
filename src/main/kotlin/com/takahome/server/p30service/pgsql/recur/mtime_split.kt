package com.takahome.server.p30service.pgsql.recur

import com.dkn.jvm.dcommon.AT3


fun f_mtime_split_a_10简陋递归版本(ba: List<Long>, n: Int): List<Long> {
    /*
    这个函数的写法 有几个地方需要稍微注意 即可为后续提供更好基础
        不要用subList 而是改为 自定义访问函数和 _offset or _left变量。
        subList比drop之类好很多。drop函数是极其糟糕的，我尽然以前没有认识到这一点。
        但是subList不能直接用在递归函数的参数之上。如果如此 subList因为深度引用的问题，也是极其恐怖的。


     */
    val ba_size = ba.size

    require(ba.isEmpty() || ba.isNotEmpty())
    require(n >= 1)

    when {
        ba_size == 0 -> return arrayListOf()

        ba_size > 0 && n == 1 -> return arrayListOf(ba.last())

        else -> {
            assert(n >= 2 && ba_size >= 1)

            val target_len = (ba_size) / n
            assert(target_len >= 0 && target_len <= ba_size - 1)

            when {
                target_len == 0 -> {
                    return arrayListOf(ba[0]) +
                            f_mtime_split_a_10简陋递归版本(
                                ba.subList(1, ba_size), n - 1
                            )
                }

                target_len > 0 -> {
                    return arrayListOf(ba[target_len - 1]) +
                            f_mtime_split_a_10简陋递归版本(
                                ba.subList(target_len, ba_size), n - 1
                            )

                }

                else -> AT3.never()
            }

        }

    }

}

fun f_mtime_split_a_15递归改良版本(baX: List<Long>, n: Int, _left: Int = 0): List<Long> {

    /*
    这里有几个重要经验

    提前引入边界指针和subList对象，将原始数据变量baX 与计算过程用到的视图分开两个变量。

    等待这个版本的功能没有问题，代码完全稳定之后 比如运行半年后。稍作修改，添加_result参数，就很容易修改为尾递归版本了。

     */

    val ba = baX.subList(_left, baX.size)

    val ba_size = ba.size

    require(ba_size >= 0)
    require(n >= 1)

    when {
        ba_size == 0 -> return arrayListOf()

        ba_size > 0 && n == 1 -> return arrayListOf(ba.last() + 1)

        else -> {
            assert(n >= 2 && ba_size >= 1)

            val target_len = (ba_size) / n
            assert(target_len >= 0 && target_len <= ba_size - 1)

            when {
                target_len == 0 && ba_size == 1 -> {
                    return arrayListOf(ba[0] + 1)
                }

                target_len == 0 && ba_size > 1 -> {
                    return arrayListOf(ba[0 + 1]) +
                            f_mtime_split_a_15递归改良版本(
                                baX, n - 1, _left = _left + 1,
                            )
                }

                target_len > 0 -> {
                    return arrayListOf(ba[target_len]) +
                            f_mtime_split_a_15递归改良版本(
                                baX, n - 1, _left = _left + target_len,
                            )

                }

                else -> AT3.never()
            }

        }

    }

}


tailrec fun f_mtime_split_b_30尾递归版本_失效老版本(
    ba: List<Long>, n: Int,
    _result: ArrayList<Long> = arrayListOf(),
    _offset: Int = 0
): List<Long> {

    /*
    改成尾递归

    增加 _result:ArrayList<Long>

    函数返回 _result

    函数返回之前 函数内，如果找到时间段v 需要 _result.append(v)

    _offset参数
        对于subList影响速度的问题，
        很多情况下 一般应用下 可以不管。
        如果严格要求，要去掉subList影响 需要增加 _offset参数。
        函数内，数据的查找从 ba._offset开始。
            所有调用 ba[x] ba.get(x)地方
            影响 ba_size变量

            显然，如果在递归函数最开始写的时候，就主动添加 offset参数，那么，也许代码会更容易改动一些。

    初始值
        如果外部调用 fxxx([1,2,3],n=3, _result=(), _offset=0

    最后修改完成的版本，不会因为算法本身，额外的分配对象和产生小对象，不会额外的访问堆内存。
        可以用一个简单的自定义 get()函数避免多次手动添加 _offset
        最后在有必要的情况下 手动逐步替换get函数即可（基本上绝大部分应用中的代码不需要这么做。除非是系统级代码）。

        subList()函数 还是非常必要去掉的，因为会产生非常深度的引用计数问题。

     */

//    val ba_size = ba.size
    val ba_size = ba.size - _offset

    require(ba_size >= 0)
    require(n >= 1)

    when {
        ba_size == 0 -> {
//            return arrayListOf()

            return _result
        }

        ba_size > 0 && n == 1 -> {
//            return arrayListOf(ba.last())

            _result.add(ba.last())
            return _result


        }

        else -> {
            assert(n >= 2 && ba_size >= 1)

            val target_len = (ba_size) / n
            assert(target_len >= 0 && target_len <= ba_size - 1)

            when {
                target_len == 0 -> {
//                    return arrayListOf(ba[0]) +
//                            f_mtime_split_a(
//                                ba.subList(1, ba_size), n - 1
//                            )

                    _result.add(ba[0 + _offset])
                    f_mtime_split_b_30尾递归版本_失效老版本(ba, n - 1, _result, _offset = _offset + 1)
                    return _result
                }

                target_len > 0 -> {
//                    return arrayListOf(ba[target_len - 1]) +
//                            f_mtime_split_a(
//                                ba.subList(target_len, ba_size), n - 1
//                            )

                    _result.add(ba[target_len - 1 + _offset])
                    f_mtime_split_b_30尾递归版本_失效老版本(ba, n - 1, _result, _offset = _offset + target_len)
                    return _result

                }

                else -> AT3.never()
            }

        }

    }


}


fun main() {
    /*
        ba = [0,1,2,11,113,113,223,223,567]

     */
    val data = listOf(0, 1, 2, 3, 4, 78, 113, 114, 115, 223, 299, 321, 344, 567).map { it.toLong() }
    val n = 3
    val r = f_mtime_split_a_15递归改良版本(data, n)
    println(r)

    println("all ok")
}