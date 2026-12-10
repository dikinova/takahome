package com.takahome.server.p33download.service

import com.dkn.common.acommon.ytb.ATIfc
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.dcommon.AT3
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
interface RepoServiceBaseIfc {


    /*
    如何使用？应该如何实现？

    包括所有的成功或者不成功的yvid的下载数据。
    被download程序用来排除历史中已经下载过的yvid的数据。

    direct download,调用这个函数
    scan channel 调用这个函数

     */
    fun all_yvids_sequence(): List<String> {
        /*


         */
        ATIfc.curr.unimplemented()
    }


    /*
    yvid来源于database 不能访问文件系统。
    防止陷入循环调用。

     */
    fun all_yvids_from_database(): Sequence<String> {

        ATIfc.curr.unimplemented()
    }


    /*
    这个数据应该是来自内存，而不是来自数据库，应该会高频的调用？

    这个数据是自然日的数据。从今日零点开始计算。
     */
    val todayDownload: AtomicLong
        get() {
            ATIfc.curr.unimplemented("err72159")

        }

    val thisSpanDownload: AtomicLong get() = ATIfc.curr.unimplemented()

    /*

    这是用来下载完成后 down线程调用刷新 将save目录的最新数据读取到服务中。

     */
    fun refresh_save_sync()

    /*
    已经下载到目录之中的 良好的mp4文件。
    什么是良好的？

    目前没有进一步定义。只要是mp4就认为是良好的。

    仅仅需要mtime属性。

    如果参数值=0 表示不限制数量

     */
    fun core_mp4s_sfi(limitSize: Int): Sequence<SimpleFileItem> {
        AT3.unimplemented()
    }

    fun MP4ids_ids(limitSize: Int = 0): Sequence<String> {
        /*
        仅仅需要yvid
        mp4文件的ytbid
         */
        AT3.unimplemented()
    }

    fun list_cttdir_names(): Sequence<String> {
        /*
        这个已经跟db无关。
         */
        AT3.unimplemented()
    }


}