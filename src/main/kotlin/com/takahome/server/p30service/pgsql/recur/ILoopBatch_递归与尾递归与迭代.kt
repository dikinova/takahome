package com.takahome.server.p30service.pgsql.recur

import com.dkn.jvm.dcommon.AT3
import com.takahome.server.p30service.pgsql.LongInterval
import com.takahome.server.p30service.pgsql.require_dev

interface ILoopBatch_递归与尾递归与迭代 {

    companion object {

        @Suppress("ConvertTwoComparisonsToRangeCheck")
        tailrec fun spans_尾递归版本(
            min: Long, max_exclusive: Long, n: Int,
            _result: MutableList<LongInterval> = mutableListOf()
        ): List<LongInterval> {
            val max = max_exclusive
            require_dev(min >= 0 && max > 0 && min < max && n > 0)
            /*
            首先完成递归版本。然后手动或者ai转换为循环迭代版本。

            这种强烈约束之下的递归版本的写法，感觉很不错。书写过程是从简单到复杂的过程。是能够逐步理清思路和增加算法复杂度的过程。

            或者说，就是，从边界情况开始写，然后写非边界情况。因为边界情况本身就是一个简单情形，容易入手，避免bug出现。能够给出完备的路径覆盖。

            注意 while循环要覆盖整个函数体，而不是仅仅覆盖局部代码。（覆盖局部代码肯定是错误的）。

            只要添加一个result集合，就可以简单的改造成为尾递归版本。

             */

            when {

                n == 1 -> {
                    val itv = LongInterval(min, max)
                    _result.add(itv)
                    return _result
                }

                else -> {
                    assert(n >= 2)
                    val target_end_t = min + (max - min) / n
                    val t = target_end_t
                    assert(t >= min && t <= max)
                    when {
                        t == min && min + 1 == max -> {
                            _result.add(LongInterval(min, min + 1))
                            return _result
                        }

                        t == min && min + 1 < max -> {
                            _result.add(LongInterval(min, min + 1))
                            spans_尾递归版本(min + 1, max, n - 1, _result = _result)
                            return _result
                        }


                        t > min && t == max -> {
                            _result.add(LongInterval(min, t))
                            return _result
                        }

                        t > min && t < max -> {
                            _result.add(LongInterval(min, t))
                            spans_尾递归版本(t, max, n - 1, _result = _result)
                            return _result
                        }


                        else -> AT3.never()

                    }
                }
            }
        }

        @Suppress("ConvertTwoComparisonsToRangeCheck")
        fun spans_循环迭代版本(min: Long, max_exclusive: Long, n: Int): List<LongInterval> {
            val max = max_exclusive
            require_dev(min >= 0 && max > 0 && min < max && n > 0)

            //存储结果的集合。
            val result = mutableListOf<LongInterval>()

            //这是核心控制变量的delta区域
            var min_delta = 0L
            var n_delta = 0

            while (true) {
                //这是变量覆盖区域。重要的核心变量，都会存在覆盖效果。此处需要语言支持变量shadow功能。
                val min = min + min_delta
                val max = max
                val n = n + n_delta

                when {

                    n == 1 -> {
                        result.add(LongInterval(min, max))
                        break
                    }

                    else -> {
                        assert(n >= 2)
                        val target_end_t = min + (max - min) / n
                        val t = target_end_t
                        assert(t >= min && t <= max)
                        when {
                            t == min && min + 1 == max -> {
                                result.add(LongInterval(min, min + 1))
                                break
                            }

                            t == min && min + 1 < max -> {
                                result.add(LongInterval(min, min + 1))
                                min_delta += 1
                                n_delta += -1
                            }

                            t > min && t == max -> {
                                result.add(LongInterval(min, t))
                                break
                            }

                            t > min && t < max -> {
                                result.add(LongInterval(min, t))
                                min_delta += (t - min)
                                n_delta += -1
                            }


                            else -> AT3.never()

                        }
                    }
                }
            }

            //循环结束，添加返回语句。
            return result
        }
    }
}