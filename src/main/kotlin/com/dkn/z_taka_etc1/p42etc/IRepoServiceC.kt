@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.z_taka_etc1.p42etc

import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.download.VFileItem
import com.takahome.server.p33download.zetc.IRepoServicebaseOLD
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi

interface IRepoServiceC : IRepoServicebaseOLD {

    /*
    原来的设计是隐藏初始化。后来发现这样不好。
    必须显示的初始化。有利于跟踪时序和状态。
     */
    fun repo_init100()

//    val is_repo_inted:Boolean

    val core_mkk: List<VFileItem>

    val repo_base_core: YtbRepoBag

    val repo_dest_core: YtbRepoBag


    val all_sfis: List<SimpleFileItemJava>

    val dest_sfis: List<SimpleFileItemJava>

    val mkk_ytbids: Set<String>

    val core_cc文件FA: Set<YtbRepoDItem>

    /*
	集合
		L4-todo

		高赞的

		learn english相关 方法相关

			似乎应该给出一个相关的channel集合？
			可以来源于一些url

			或者创造一个标签 L4-english

			内容和标题都是english

		最后生成一个yvid集合。成为一个静态集合。

		然后拷贝到ff中全部打开。
     */
    val video_aaa: Set<YtbRepoDItem>

//    override val core_mp4s: Set<YtbRepoDItem>

//    val v今日完成的总下载量: Long


    /**
    同步刷新。完成状态刷新之后才会返回。
    一般用于dest-data-dir发生数据变动之后 马上进行刷新。这个刷新时间很快，在数秒种之内完成。
    同时进行数据校验。如果校验失败，抛出异常。

     */


    fun reload_all()

    fun dest_video_dirs(): Set<YtbRepoDItem>

    companion object {
        val _inted_flag = AtomicInt(0)

    }

}