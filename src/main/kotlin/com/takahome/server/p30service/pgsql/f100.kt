@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p35parser.JobRunnerSimpleAIfc
import kotlinx.serialization.Serializable
import java.io.File
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.milliseconds




fun F100_save_job(para: String): String {

    AT2.recordCallback(keybase = TakaServerLogEvent.v2260_DBFsiSave) {
        catchFileSystemException {
            //扫描大型目录 很可能出现IO错误 暂时忽略之。
            pg100BaseLoad(RepoType.save)
        }
    }

    return ""

}


@Serializable
data class MyJobPara(
    val cmd: String
) {
    companion object {

        val paraDefault get() = JobRunnerSimpleAIfc.paraDefault

        val jobpara_checkfile = MyJobPara(cmd = "Checkfile")
        val jobpara_jump_gatefile = MyJobPara(cmd = "not Checkfile")


    }
}


@ExperimentalAtomicApi
fun F110_repo_job(para: String): String {
    /*

如果是来自timer周期 必须检查user-file

否则，根据参数看是否需要

直接sync调用


asyncCall


     */

    fun read_app_lastrun(): Long? {
        // todo
        return null
    }

    fun set_app_lastrun(ms: Long) {
        //todo
    }

    fun read_user_file(): File? {
        //如果文件不存在 创建该文件 todo
        return null
    }

    fun write_user_file(ctt: String) {

    }

    val nofiledefault = if (app_is_prod) 0 else AtSys_now_ms

    val applast = read_app_lastrun() ?: 0
    val userms = read_user_file()?.lastModified() ?: nofiledefault


    val para_obj: MyJobPara by lazy {
        ktx_json_oneline.decodeFromString(para)
    }

    when {
        para == MyJobPara.paraDefault -> {
            if (false && applast >= userms) {
                return "step84983 no-need-run"
            }
        }

        para_obj == MyJobPara.jobpara_jump_gatefile -> {

        }

        else -> AT3.never("err61900 $para")


    }




    try {

        AT2.recordCallback(keybase = TakaServerLogEvent.v2262_DBFsiRepo) {
            catchFileSystemException {
                pg100BaseLoad(RepoType.repo)
            }

        }

        return "step41494 run ok"
    } finally {
        //此处可以将执行时间写回到这个user-file之中
        write_user_file(AT3.dt_datetime_str_logger())

        thread_sleep(200.milliseconds)
        set_app_lastrun(AtSys_now_ms)
//        ATassert(read_app_lastrun()!! >= ms) { "err58561" }
    }


    return ""
}


