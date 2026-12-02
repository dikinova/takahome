@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.zetc

import com.dkn.common.acommon.prevent_too_often
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.bcommon.sleep_milliseconds
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.app_run_autotest
import com.takahome.server.p33download.f_autotest_simple_testurl
import com.takahome.server.p33download.starter.fulldownload_build_para_2025PhraseChan
import com.takahome.server.p33download.starter.search_chanel_频道内视频搜索_2025L
import com.takahome.server.p33download.user_data.app_video_bytes_OneDayDownloadLimit
import com.takahome.server.p33download.ytdlp.IYtdlpDownloader
import com.takahome.server.p33download.ytdlp.channel.ytb_search_channel_自动根据频道列表搜索下载_策略V100
import com.takahome.server.p33download.ytdlp.list.ytb_down_PListMeta
import com.takahome.server.p33download.zetc.channel_tool.f_DemoChannelTool_run
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement
import kotlin.time.Duration.Companion.hours


@Suppress("SimplifyBooleanWithConstants")
fun main_download_jobOLD() {
    AT2.recordCnt(TakaServerLogEvent.v1000_JobStart, msg = AT3.dt_datetime_str_logger()).log_info()
    val jobid = DownVideoV100Job.Companion._job_id.fetchAndIncrement()
    logOLD.info("job start ${jobid}")

    try {
        if (app_run_autotest()) {
            logDownPhrase("AutoTest") {
                checkSiteOverseaConnection()

                f_autotest_simple_testurl()

                f_DemoChannelTool_run()
            }

            if (true) {
                logDownPhrase("DownPLists") {
                    IYtdlpDownloader.default().ytb_down_PListMeta()
                }
            }

        }

        val run_2025L = prevent_too_often(_last_L_run, span = 22.hours)
        if (run_2025L) {
            AT2.recordCnt(TakaServerLogEvent.v2121_JobVideoChannelSearchBegin).log_info()
            logDownPhrase("ChannelSearch") {
                val down_para = search_chanel_频道内视频搜索_2025L(null)
                val drs = ytb_search_channel_自动根据频道列表搜索下载_策略V100(down_para)
            }
        }

        fun today_can_download_more(): Boolean {
            val a = appCtx.vTodayDownloaded
            val b = app_video_bytes_OneDayDownloadLimit
            val more = a < b * 0.95
            log2_debug("step13702 can download more? ${more} a:$a b:$b")
            return more
        }

        if (today_can_download_more()) {
            if (true) {
                logDownPhrase("VideoDirectURL") {
                    AT2.recordCnt(TakaServerLogEvent.v2124_DirectURLDownloadBegin).log_info()
//                    direct_download_url_videos_Phrase_direct()
                }
            }

            L_SomeSample简单下载的范例@ run {
                logDownPhrase("VideoSample") {
                    AT2.recordCnt(TakaServerLogEvent.v2125_JobVideoSampleDownloadBegin).log_info()
                    val down_para = fulldownload_build_para_2025PhraseChan(null)
                    val drs = ytb_search_channel_自动根据频道列表搜索下载_策略V100(down_para)
                }
                log2_info("step74748 end sample download 下载范例.")
            }
        }

        AT2.recordCnt(TakaServerLogEvent.v1004_JobEndOk, msg = AT3.dt_datetime_str_logger()).log_info()
        log2_info("job end ${jobid}")

    } catch (t: Throwable) {
        when {
            t.message == TakaServerLogEvent.v2151_AcrossSpecifiedHour.name -> {
                AT2.recordCnt(
                    TakaServerLogEvent.v1004_JobEndOk,
                    msg = AT3.dt_datetime_str_logger()
                ).log_info()
                log2_info("job end by exp. $t")
            }

            else -> {
                AT2.recordCnt(
                    TakaServerLogEvent.v1006_JobEndErr,
                    msg = AT3.dt_datetime_str_logger()
                ).log_info()
                AT2.log_error("err53225 job bad $jobid ${t.message}")
                logOLD.error(null, t)
            }
        }

    } finally {
        System.gc()
        log2_info("job finished ${jobid}")
        val ms = appCtx.loop_dummy_wait.toMillis()
        log2_debug("step87658 sleep $ms")
        sleep_milliseconds(ms)
    }
}

/*

目前的调度策略


简单的单线程的调度方案

积累自己的调度历史数据

有多个环节 L M N
每个环节可以设置 时间上限 或者 下载数量的上限

按照每日为周期来调度。
启动之后，就按照 LMN的顺序运行。
直到某个特定的时刻（比如晚上8点）则重新开始从L开始运行。

day-number（按照特定时刻进行编号计算）
start-epoch
end-epoch
phrase
yid
data-size

返回结果
    继续
    break-loop


我有三个通过网络下载数据的任务 分别是A B C。在每24小时循环一遍，其中每个任务内部循环的方式执行，执行都大约分配时间为1/3 如果超过时间则


fun faaa(){

    while(true){

        var today-time-res=24-hour
        var today-network-res=18GB

        ra=fL(job,endtime=12313,endsize=23424).await


        all-done-jobs:List

        while(true){

            when{
                M not in all-done-jobs ->{
                        rm,down-size =fM(job,endtime=12313,endsize=23424).await

                        when{
                            rm is all-done-> all-done-jobs.add(M)
                            rm is takeout-> nothing ( endtime or endsize)
                        }
                }
                N not in all-done-jobs ->{
                        r=fN(job,endtime=12313,endsize=23424).await

                        when{
                            r is all-done-> all-done-jobs.add(N)
                            r is breakout-> nothing
                        }
                }

                else -> nothing
            }

            sleep 10minutes



        }





    }



}






 */


