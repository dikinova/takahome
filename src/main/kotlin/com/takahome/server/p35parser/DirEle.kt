package com.takahome.server.p35parser

import com.dkn.common.acommon.NN
import kotlinx.serialization.Serializable
import java.util.*

@Serializable
class DirEle(
    val id: String,
    val name: String,
    val type: String = "",
) {

    val children: List<DirEle> = emptyList()

    val etc: Map<String, String> = mapOf()

    companion object {
        val root = DirEle(id = "_root_${UUID.randomUUID()}_", name = "")
    }
}

typealias SeqDirEleLine = Sequence<List<DirEle>>
typealias ListDirEleLine = List<List<DirEle>>

interface ISimpleDAGPacker {

    /*
    这个id 尤其是叶子节点的id
    对于不同的应用场景有不同的含义。
    可能对应yvid 或者ypid 等等

     */
    fun getDir(id: String): DirEle?

    /*
    这个相当于 子目录的相对路径
     */
    fun getDirPath(de: DirEle): ListDirEleLine

}


fun f_gen_DAG(data: SeqDirEleLine): ISimpleDAGPacker {

    /*

data的示例数据 这里面都是目录结构的数据

abc/def/xyz/chanxxxxx
a/b/c/d

运行一个子元素有多个parent元素

形成 DAG结构。子元素可以有多个父元素

a/b/c/d
e/b/f/d
e/b/x/y





sdfsdfdf_[xyz].mp4



如何由展开的扁平的结构 恢复树状的结构？



 */

    val map = mutableMapOf<String, DirEle>()
    val pmap = mutableMapOf<String, MutableList<DirEle>>()
    val cmap = mutableMapOf<String, MutableList<DirEle>>()

    val root = DirEle.root
    map[root.id] = root

    data.forEach { des ->
        assert(des.isNotEmpty()) { "err77669" }
        assert(des.all { it.id != DirEle.root.id }) { "err16614" }
        (listOf(DirEle.root) + des).windowed(size = 2, step = 1, partialWindows = false)
            .forEach { dp ->
                assert(dp.size == 2) { "err92699" }
                val e = dp[1]
                if (!map.containsKey(e.id)) {
                    map[e.id] = e
                }

                val child = map[e.id]!!
                val parent = map[dp[0].id].NN("err87776")

                pmap.getOrPut(child.id) { mutableListOf() }.let {
                    if (it.firstOrNull { it.id == parent.id } == null) {
                        it.add(parent)
                    }
                }

                cmap.getOrPut(parent.id) { mutableListOf() }.let {
                    if (it.firstOrNull { it.id == child.id } == null) {
                        it.add(child)
                    }
                }
            }
    }


    return object : ISimpleDAGPacker {
        override fun getDir(id: String): DirEle? {
            return map[id]
        }

        fun _f_top_to_bottom(de: DirEle): List<List<DirEle>> {

            assert(de != root) { "err86331" }
            val ps = pmap[de.id]!!

            val es: List<List<DirEle>> = ps.flatMap { p: DirEle ->

                when {
                    p == root -> {
                        listOf(listOf(de))
                    }

                    else -> {
                        _f_top_to_bottom(p).map { pl: List<DirEle> ->
                            pl + listOf(de)
                        }
                    }
                }


            }

            return es

        }

        override fun getDirPath(de: DirEle): ListDirEleLine {
            return _f_top_to_bottom(de)
        }
    }

}