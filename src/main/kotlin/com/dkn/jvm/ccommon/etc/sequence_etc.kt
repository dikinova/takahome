@file:Suppress("FunctionName")

package com.dkn.jvm.ccommon.etc

import com.dkn.jvm.ccommon.learn_java.WithoutReplacementZqd
import org.apache.commons.math3.distribution.EnumeratedDistribution
import org.apache.commons.math3.util.Pair
import org.apache.commons.math3.util.Pair as MPair


fun <T> repeatSequence(seq: Sequence<T>, limit: Int = Int.MAX_VALUE): Sequence<T> = sequence {
    assert(limit > 0)
    if (!seq.any()) return@sequence   // 空序列直接返回

    val list = seq.toList()           // 缓存输入 sequence，保证能重复遍历
    repeat(limit) { i ->
        yield(list[i % list.size])
    }

    /*
    val input = sequenceOf(1, 4, 2, 3)
    val b = repeatSequence(input, 7)

    println(b.toList())   // 输出 100 个元素，模式是 1,2,3,1,2,3,...

     */
}


fun shuffle_weighted(la: List<IShuffle>): List<IShuffle> {
    /*
    这是有放回抽样。并不符合要求。
     */

    val ra: ArrayList<Pair<IShuffle, Double>> = la.map { Pair(it, it.r) }.toCollection(ArrayList())
    val distribution =
        EnumeratedDistribution<IShuffle>(ra as List<Pair<IShuffle, Double>>)

    // 随机选择
//    val selected: IEle = distribution.sample()

    val rr2 = distribution.sample(ra.size)

    val rr3: List<IShuffle> = rr2.filterIsInstance<IShuffle>()

    return rr3


}

interface IShuffle {
    val keyStr: String
    val r: Double

    companion object {

        fun shuffle_weighted_zqd(ls: List<IShuffle>): List<IShuffle> {
            val objs = ls.map { e -> MPair(e.keyStr, e.r) }
            val objmap: Map<String, IShuffle> = ls.associateBy { it.keyStr }
            val objss2: List<String> = WithoutReplacementZqd.shuffle_weighted_zqd(objs)// shuffle_weighted(objs)
            return objss2.map { objmap[it]!! }

        }
    }
}