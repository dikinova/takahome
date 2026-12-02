@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.ytdlp.channel


//import com.dkn.jvm.bcommon.old.logOLD
//import com.dkn.jvm.ytbtool.download.*
import com.dkn.common.acommon.interleaveByIndex
import com.dkn.common.acommon.size_1MB
import com.dkn.dkmp.ytb.ChannelId_MissSweet
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.sleep_milliseconds
import com.dkn.jvm.ccommon.etc.IShuffle
import com.dkn.jvm.ccommon.etc.IShuffle.Companion.shuffle_weighted_zqd
import com.dkn.jvm.dcommon.AT2.Companion.log_error
import com.dkn.jvm.ytbtool.download.*
import com.takahome.server.p33download.ISearchDownV100VideoPara
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.pojo.ChanId.Companion.toChanId
import com.takahome.server.p33download.user_data.app_video_bytes_OneDayDownloadLimit
import com.takahome.server.p33download.ytdlp.IYtdlpDownloader
import com.takahome.server.p33download.ytdlp.list.plistListVideos
import com.takahome.server.p33download.ytdlp.video.videoDownloadBatch
import kotlin.concurrent.atomics.ExperimentalAtomicApi

fun ytb_search_channel_自动根据频道列表搜索下载_策略V100(dpara: ISearchDownV100VideoPara): List<DownResult> {

    fun fjob(): List<DownResult> {
        log2_info("step68812 start download v100.")

//        val cachedir = work_cache_dir()// File(app_work_dir(), "cache")
//        assert(cachedir.exists())

        val destdir = dpara.destdir_jobv100
        val mkkids: Set<String> = appCtx.repo_service_base.all_yvids_sequence().toSet()// MKK.map { it.ytbid }.toSet()
        val chanIds = dpara.channel_ids.distinct().shuffled()

        val plistIds: List<String> = dpara.plistIds.distinct().shuffled()

        val v本次循环估算视频bytes: Long
        if (dpara.job_search_download_video_bytes != null) {
            v本次循环估算视频bytes = dpara.job_search_download_video_bytes!!
            // v今日循环估算视频bytes.coerceAtMost(para.job_search_download_video_bytes!!)
        } else {
            v本次循环估算视频bytes =
                app_video_bytes_OneDayDownloadLimit - appCtx.repo_service_base.todayDownload.load()
        }

        if (v本次循环估算视频bytes <= if (app_is_prod) size_1MB * 100 else size_1MB) {
            log2_info("step82355 今日限额已经用完")
            return listOf()
        }

        val pitsa = chanIds.flatMap { chanId ->
            sleep_milliseconds(1000 * 3)
            runCatching {
                IYtdlpDownloader.default().channelListVideos(req = object : ChannelVideoReqIfc {
                    override val max_downloads: Int
                        get() = dpara.max_recent_videos_cnt
                    override val channel_id: String
                        get() = chanId.id
                    override val dateafter_days: Int
                        get() = dpara.dateafter_days
//                        override var _rate_limit: Long
//                            get() = rate_limit_default_300KB
//                            set(value) {}
                }).getOrThrow()
            }.getOrElse { e ->
                log_error("err18482 ${chanId}")
                appLogger.error(null, e)
                listOf()
            }
        }

        val pitsb = plistIds.flatMap { plistid ->
            sleep_milliseconds(1000 * 3)
            runCatching {
                IYtdlpDownloader.default().plistListVideos(object : PListParaIfc {
                    override val max_downloads: Int
                        get() = dpara.max_recent_videos_cnt
                    override val plist_id: String
                        get() = plistid
//                    override var _rate_limit: Long
//                        get() = rate_limit_default_300KB// TODO("Not yet implemented")
//                        set(value) {}
                }).getOrThrow()
            }.getOrElse { err ->
                log_error("err34083 error. plist:$plistid")
                appLogger.error(null, err)
                listOf()
            }

        }

        /*
        plist可能并不是已知某个频道的列表。plist对应的频道可能在范围之外的。

        理论上，不同的频道的重要性是可能有差别的。
        此地简化处理，把频道的权重都设置为一样。（后续再增加不同的权重的设计）

         */

        val pits: List<PQueryListItem> = (pitsa + pitsb).distinctBy { it.id }.shuffled()

        fun is_good_format_channelid(cid: String): Boolean {
            var ok = cid.length > ChannelId_MissSweet.length / 2
            ok = ok && cid.startsWith("UC")
            return ok
        }

        val all_channels = appCtx.userdata_service.channel_lib()

        fun get_res(cid: String): String {
            //分辨率的问题
            /*
            para中的res优先级最高
            其次是 chalib中有对应的channel 则使用channel配置
            否则使用480分辨率
             */
            //todo
            val cinfo = all_channels[cid.toChanId()]
            return dpara.get_res(cid) ?: cinfo?.resolution?.toString() ?: VideoParaIfc.Resolution_default_480
        }

        fun get_maxsize(cid: String): String {
            //todo
            val cinfo = all_channels[cid.toChanId()]
            return dpara.max_file_size ?: null//cinfo?.maxFilesize?.toString()
            ?: VideoParaIfc.maxsize_default_3G
        }

//      注意，此处空缺的数值会写入 NA 字符串。
//        通过list获取的数据 是有channleid信息的
        log2_info("step31080 bad channel-ids. count:${pits.count { is_good_format_channelid(it.channel_id).not() }}")
        log2_info("step90045 find videos. sa:${pitsa.size} sb:${pitsb.size}")

        var vps: List<VideoParaIfc> = pits.asSequence().filter { it.id !in mkkids }.mapNotNull { pit ->
                /*
                有些list中的video信息也是不正常的。比如private等各种情况。
                这样的视频排除。
                 */
                val cidgood = is_good_format_channelid(pit.channel_id)
                if (!cidgood) {
                    return@mapNotNull null
                }
                val vp = VideoParaSimpleA(
                    yvid = pit.id,
//                    localCacheDir = cachedir,
                    dest_dir = destdir,
                    maxsize = get_maxsize(pit.channel_id),
                    ytb_resolution = get_res(pit.channel_id),
                    channel_id = pit.channel_id,
//                    remote_dir = app_ssh_params.remoteDataDir,
                )

                vp
            }.toList().distinctBy { it.yvid }

        log2_info("step93651 new videos. ${vps.size}")

        if (true) {/*
            按照视频的cid进行分组。cid数量===分组数量。
            每个分组随机排列顺序.
            然后分组轮流交替的进行video的下载。
             */
            val cmap = vps.groupBy { it.channel_id }

            val _iters = cmap.keys.shuffled() //将不同channel随机排序
                .map { cid ->
                    cmap[cid]!!.iterator()
                }.toTypedArray()

            vps = interleaveByIndex(*_iters).toList()

        }

        if (false) {
            //这个算法不用。
            val vpsmap = vps.associateBy { it.yvid }

            vps = shuffle_weighted_zqd(
                vps.map { vp ->
                    object : IShuffle {
                        override val keyStr: String
                            get() = vp.yvid
                        override val r: Double
                            get() = 1.0
                    }
                }).map { e -> vpsmap[e.keyStr]!! }
        }


        val drs: List<DownResult> = IYtdlpDownloader.default().videoDownloadBatch(
            paras = vps,
            vOkRecordKey = dpara.vOkRecordKey,// MyLogEvent.v1166_DownChannelSearchVideoOk.name,
            v下载总字节额度 = v本次循环估算视频bytes,
            v下载时间限制 = dpara.job_v下载时间限制,// java.time.Duration.ofHours(12),
//            nhandler = IVNameHandler._default,
        )

        return drs
    }

    return fjob()

    /*
自动下载调度策略V100

    计算 每日额度，作为此次任务的总额度。
        根据MKK可以计算今日的下载额度。

    遍历所有的 chan plist
    获得所有的vid
    根据MKK 计算new vid

    去掉重复
    vid随机排序，使用权重的随机排序。

    (chaid pid vid)

    根据 chanid 对个数进行限制
        今后可能考虑 时间长度 等

    for v in vid:
        download video.

        无论是否下载成功，根据总额度 当前下载文件size-sum 计算剩余额度。如果剩余无额度，则break


使用调度框架。每天定时调度一次。

    调度周期多种支持的，包括每小时调度，每天调度，每周调度，都能够支持。设置防止并发调用。
    调度时间段是可以连续调整的，随便定义。

    可以在命令行启动。


     */


}