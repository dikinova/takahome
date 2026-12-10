@file:Suppress("FunctionName", "SpellCheckingInspection", "JoinDeclarationAndAssignment")

package com.takahome.server.p33download.starter

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.size_1MB
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p33download.*
import com.takahome.server.p33download.pojo.ChanId
import com.takahome.server.p33download.user_data.zxxx.UserDataServiceImplA
import com.takahome.server.p33download.user_data.zxxx.load_job_chans
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType.Companion.toVideoResType
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.toJavaDuration


fun fulldownload_build_para_2025PhraseChan(jpara: JobParaIfc?): SearchDownV100VideoParaIfc {
    /*
    这是一个示例 可以将指定的一些频道的大量的视频都下载下来。
    每个月流量用不完的时候 可以用这个方法下载较多的数据。
    实际运行的时候 将n改成111 or 1111 进行尝试
     */

    val n_每个频道限制视频个数 = jpara!!.phConfig.v_count.NN("err69734")// user_fulldownload_视频数量限制_全量下载频道内视频时的限制()

    val us = appCtx.userdata_service
    val phase = jpara.phConfig// us.user_config().downloadPhrases.first { it.name == "M" }

    val chanmap = (us as UserDataServiceImplA).load_job_chans(
        phase.name,
        user_chan_max = 120.minutes,
        clib = us.channel_lib(),
    )

    val cids_all: List<ChanId> = chanmap.keys.toList()

//        app_ctx.userdata_service.full_download_channels_phrase_M()
//        .map { it.id_uc.toChanId() }//.map { it.id }

    return SimpleSearchDownV100VideoPara(
        channel_ids = cids_all.distinct(),
        max_list_cnt = n_每个频道限制视频个数,
        cb_res = { cid: ChanId ->
//            val chid = cid.toChanId()
            appCtx.get_resolution_of_chan(cid).toVideoResType()!!
//            allchans[chid]!!.resolution.toString()
        },
        vOkRecordKey = TakaServerLogEvent.v2166_DownChannelSearchVideoOk.name,
        max_file_size = appPara.video_size_limit,
        dateafter_days = phase.v_date_after.NN("err47740"),
        /*

        //这个参数是匹配计算的。目的是尽量的完成n数量的下载，而不是进行总量限制。？？

        这个总量仍然需要进行控制。控制每一次运行的总体时间。否则可能影响jkj数据的生成。
        估算一下，按照晚上1MB/s的网速 大概是2GB/h 如此 限制5GB大概是100个文件的下载量 大概要2.5h的下载时间。

        再次修改。上面估算有误，数据太高。实际上晚上下载速度 平均大概只有600KB/s
        因此大概限制在2.5GB是合理的。甚至下调到2000MB都是可以的。

        或许可以增加一个时间控制参数。从时间上控制更适合这种任务 时间上控制会更精确。

         */
        job_v下载时间限制 = jpara.v下载总时间限制毫秒.milliseconds.toJavaDuration(),// app_download_channel_sample_time_limit,// cron_mainjob_duration_conf(),
        download_bytes_limit = jpara.v下载总字节限制 ?: (size_1MB * 2000)
    )

}

