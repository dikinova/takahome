package com.takahome.server.p33download

import com.dkn.jvm.ytbtool.download.VideoParaIfc
import com.takahome.server.p30service.etc.app_work_save_dir
import com.takahome.server.p33download.pojo.ChanId
import com.takahome.server.p33download.pojo.ChanId.Companion.toChanId
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType
import java.io.File
import java.time.Duration


interface SearchDownV100VideoParaIfc {

    val channel_ids: List<ChanId>

    val plistIds: List<String> //get() = listOf()

    /*
    这是整个任务的下载字节限制吗？
     */
    val job_search_download_video_bytes: Long? get() = null //get() = 2

    val destdir_jobv100: File

    /*
    每个频道最多搜索最近的多少个视频
     */
    val max_recent_videos_cnt: Int

    /*
    最近的7天的视频？
     */
    val dateafter_days: Int

    val job_v下载时间限制: Duration// = java.time.Duration.ofHours(12),


    val vOkRecordKey: String

    val max_file_size: String? get() = null

    fun get_res(cid: String): String? = null

    companion object {


    }

}

class SimpleSearchDownV100VideoPara(
    override val channel_ids: List<ChanId>,
    override val plistIds: List<String> = listOf(),
    val max_list_cnt: Int,
    val download_bytes_limit: Long?,
    override val dateafter_days: Int,

    override val max_file_size: String = VideoParaIfc.maxsize_default_3G,
    override val job_v下载时间限制: Duration,
    override val vOkRecordKey: String,
    val cb_res: (ChanId) -> VideoResolutionType,
) : SearchDownV100VideoParaIfc {

    override fun get_res(cid: String): String? {
        return cb_res(cid.toChanId()).res.toString()
    }

    override val job_search_download_video_bytes: Long?
        get() = download_bytes_limit

    override val destdir_jobv100: File
        get() = app_work_save_dir()

    override val max_recent_videos_cnt: Int
        get() = max_list_cnt

}





