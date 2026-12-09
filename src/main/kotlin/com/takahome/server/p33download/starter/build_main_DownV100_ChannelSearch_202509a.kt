package com.takahome.server.p33download.starter

import com.dkn.jvm.bcommon.app_is_prod
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.app_work_save_dir
import com.takahome.server.p33download.SearchDownV100VideoParaIfc
import com.takahome.server.p33download.appUserPara
import com.takahome.server.p33download.pojo.ChanId
import java.io.File
import java.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.toJavaDuration

fun search_chanel_频道内视频搜索_2025L(jobPara: IJobPara?): SearchDownV100VideoParaIfc {

    val N = if (app_is_prod) Int.MAX_VALUE else 2
    val cidsa: List<ChanId> = emptyList()

    val phraseL = appUserPara.downloadPhrases.first { it.name == "L" }

    return object : SearchDownV100VideoParaIfc {
        override val max_recent_videos_cnt: Int = phraseL.v_count!!
        override val dateafter_days: Int = phraseL.v_date_after!!

        /*
        下午4点开始jkj 这个下载大概6点开始 最多运行8个小时（占据24小时的1／3的比例）。
         */

        override val job_v下载时间限制: Duration =
            if (jobPara != null) {
                jobPara.v下载总时间限制毫秒.milliseconds.toJavaDuration()
            } else {
                Duration.ZERO
            }
        override val vOkRecordKey: String = TakaServerLogEvent.v2166_DownChannelSearchVideoOk.name
        override val channel_ids: List<ChanId> = cidsa
        override val plistIds: List<String> = listOf()// plids

        /*
        似乎应该改成用户级别的配置？
         */
        override val job_search_download_video_bytes: Long? =
            jobPara?.v下载总字节限制// app_cfg_search_download_video_bytes_PhraseL()
        override val destdir_jobv100: File = app_work_save_dir()

    }
}


