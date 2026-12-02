@file:Suppress(
    "SpellCheckingInspection",
    "LocalVariableName",
    "NonAsciiCharacters",
    "RemoveCurlyBracesFromTemplate",
    "FunctionName"
)
@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.zetc

import com.dkn.jvm.bcommon.dk_ignore_exception
import com.dkn.jvm.bcommon.file.DkFileUtils
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.dcommon.AT2.Companion.recordCnt
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.z_taka_etc3.p44jkj.app_jkj_rsync_to_phuser
import com.takahome.server.z_taka_etc3.p44jkj.app_jkj_target_dir
import org.quartz.DisallowConcurrentExecution
import org.quartz.Job
import org.quartz.JobExecutionContext
import java.util.*
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi

//import java.util.concurrent.atomic.AtomicLong


fun config_logging() {
    /*
    没有配置成功。似乎系统早就初始化了。此处太晚。
     */

//    LogbackConfigurator.configureByProfile("classpath:_logback-dev.xml")
//    LogbackConfigurator.configureByProfile("dev")
}


@DisallowConcurrentExecution
class FetchYtbChannelNotifierJob : Job {
    override fun execute(p0: JobExecutionContext) {

        synchronized(sharedList) {
            if (sharedList.isEmpty()) {
//                log_info("step61676 notify for starting fetch job")
                recordCnt(TakaServerLogEvent.v2186_NotifyFetch).log_info()
                sharedList.add(AT3.fepochSecs_double().toString())
            } else {
                //do nothing
            }
        }

    }

    companion object {
        //String类型可以进行各种扩展。
        val sharedList: MutableList<String> = Collections.synchronizedList<String>(ArrayList())

    }
}


@DisallowConcurrentExecution
class DownVideoV100Job : Job {
    override fun execute(p0: JobExecutionContext) {
        main_download_job()
    }

    companion object {
        @OptIn(ExperimentalAtomicApi::class)
        val _job_id = AtomicLong(1)
        fun check_if_run_fetch(): Boolean {
            val slist = FetchYtbChannelNotifierJob.sharedList
            synchronized(slist) {
                if (slist.isNotEmpty()) {
                    slist.clear()
                    return true
                } else {
                    return false
                }
            }

        }
    }
}

fun f_sync_stepbystep_to_DiskP_phuser() {
    if (true) {
        val phuser = app_jkj_rsync_to_phuser
        dk_ignore_exception(loge = logOLD.atWarn()) {
            DkFileUtils.syncDirectory(src = app_jkj_target_dir(), dst = phuser, size_only = true)
        }
    }
}


fun f_同步软链接文件() {
//    f_gen_softlinks(app_ctx.repo_service_old.core_mp4s)

}

val _last_L_run = AtomicLong(0)


fun logDownPhrase(ph: String, cb: () -> Unit) {
    val startStr = AT3.dt_datetime_str_logger()
    recordCnt(TakaServerLogEvent.v1010_JobPhrase, msg = "$ph-start-$startStr")

    try {
        cb()
    } catch (t: Throwable) {
        AT3.do_nothing()
        throw t
    } finally {
        val end = AT3.dt_datetime_str_logger()
        recordCnt(TakaServerLogEvent.v1010_JobPhrase, msg = "$ph-end-$end")

    }

}



