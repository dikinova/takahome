@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p35parser

import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.trimToNull
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.trim_right_by_bytes_limit
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.GetMp4fileIfc
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.incrementAndFetch
import kotlin.time.Duration.Companion.hours


fun main_parser_longrun() {
    log_info("step61221 parser-com.takahome.installer.main start")


    if (false) {
        WebService2.curr.start_loop_search_demo()
    }

    run {
    }

    val cnt = AtomicLong(0)
    val stime = 3.hours
    while (true) {
        runCatching {
            log_info("step61221 com.takahome.installer.main job start. loop:${cnt.incrementAndFetch()}")
            AT2.recordCnt(TakaServerLogEvent.v2210_ParserLoopStart, msg = AT3.dt_datetime_str_logger()).log_info()
            f_parser_main_loop()
            AT2.recordCnt(TakaServerLogEvent.v2211_ParserLoopEnd, msg = AT3.dt_datetime_str_logger()).log_info()
            log_info("step61221 com.takahome.installer.main job end. loop:${cnt.load()}")
        }.onFailure { err ->
            appLogger.error(null, err)
            AT2.recordCnt(TakaServerLogEvent.v2212_ParserLoopErr, msg = AT3.dt_datetime_str_logger()).log_info()

        }

        thread_sleep(stime)
    }
}


interface IGenSoftLinks {
    fun handleEle(para: GenEle): GenResult

}

class GenEle(
    val index: Int,
    val chan_id: String,
    val chan_title: String,
    val ymj: YtbMetaJson,
    val yij: YtbInfoJsonJava,
    val links_dir: String,
    var nname: String,
    val allsize: Int,
    val getMp4file: GetMp4fileIfc,
) {

    val nnameWithIdPrefix: String
        get() {
            return when {
                nname.endsWith(ext_mp4) -> {
                    var r = if (nname.startsWith("tt-")) nname.drop(3) else nname
                    val ps = "[${ymj.yvid}]"
                    //此处不能去掉文件名称尾部的id部分。很多算法都依赖这个特性。只能在前面添加。

                    //考虑linux文件名称字节不能超过255字节 从left截取过长的字符部分
                    r = r.reversed()
                        .trim_right_by_bytes_limit(240 - ps.toByteArray().size)
                        .reversed()

                    r = "$ps${r}"
                    r
                }

                else -> nname
            }
        }
}

fun f_dates_Recent30Days() = f_neardays_str(10).reversed()


class GenResult(slinks: List<SoftLinkPojo?>) {

    val slinks_: List<SoftLinkPojo> = slinks.filterNotNull().filter { it.target?.trimToNull() != null }

    companion object {
        val empty = GenResult(emptyList())
    }
}

class SoftLinkPojo(
    val target: String?,
    val linkName: String,
    val linkParent: String,
    val addParent: Boolean,
)

