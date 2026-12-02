@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.user_data.zac

import com.dkn.common.acommon.AT_fail
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.log_trace
import com.dkn.dkmp.ytb.IYtbChannelInfo
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.server.ssh.L
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.z_taka_etc1.p42etc.old.ChanMap
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p33download.DownloadPhraseType
import com.takahome.server.p33download._app_obj_cache_slow
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson
import com.takahome.server.p33download.config.AppConfigJson.Companion.user_json_pretty
import com.takahome.server.p33download.pojo.ChanId
import com.takahome.server.p33download.user_data.config.UserConfigJson
import com.takahome.server.p33download.user_data.parser.parse_CListMD_file
import com.takahome.server.p33download.user_data.parser.parse_VListMd_ctt_toYtbUrlItem
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

val DirChannel = "Channel"

class UserDataServiceImplA(
    /*
    暂未支持多用户。获取某个目录为当前用户。
     */
    private val _curr_user_dir: File = AppDirLayout.curr.list_user_dir_last()
//        .lastOrNull() ?: AT_fail("err21212 no user dir exists"),
) : UserDataServiceIfc {

    private val logger = L.logger_download_user


    //    @Synchronized
    fun service_init() {
        /*
外部用户目录为
/takahome/user/zac
    /Channel
        xxxx.chans.md文件

    /Video

        zac/Video/down_urls_r-480.vlist.md
        zac/Video/down_urls_r-720.vlist.md
        zac/Video/down_urls_r-1080.vlist.md

    job_full_download.adoc


val res = Res480
val dur = 120.minutes
val fpath = "zac/Channel/政治/channels_政治.chans.md"

load_resfile_as_str("zac/Channel/girl/channels_beauty001.adoc")
    .to_channel_pairs_simple_b()
    .associateBy { it.id_uc }
    .also {
        it.values.forEach {
            it.resolution = Res1080
            it.maxFilesize = f_calsize_通过分辨率和时间长度进行估算(res = Res1080, secs = 60 * 6) //size_1MB * 200
        }
    }


 */
        fun faa() {
            logger.info("version: ${user_para.version}")

            video_blacklist = parse_VListMd_ctt_toYtbUrlItem(
                File(_curr_user_dir, "Blacklist.vlist.md").readText(),
                res = null,
            ).map { it.ytbid!!.toYtbIdJava() }

            logger.info("blacklist: ${video_blacklist.size}")

            log_trace("step60125 75")

            val user_chan_max = 120//todo

            val clib: Map<ChanId, YtbChannelInfo> = File(_curr_user_dir, DirChannel)
                .walkTopDown()
                .filter { it.isFile && it.name.endsWith(".clist.md") }
                .flatMap { file ->
                    val pmap = parse_map_from_dirlike_name(
                        file.name.asFilenameDropLastNExts(2)
                    )
                    parse_CListMD_file(
                        file = file,
                        res = pmap["r"].NN("err89636 filename has no r field. $file").toInt(),
                        max_time_secs = (pmap["s"]?.toInt() ?: user_chan_max)
                            .minutes.inWholeSeconds.toInt(),
                    ).toList()
                }.toMap()

            all_chans = clib
            logger.info("all-chans: ${all_chans.size}")

            log_trace("step60125 94")


            /*
        + 运算符会创建一个新的 Map，右边的 Map 会覆盖左边相同 key 的值。

        应该来自于 2025L.chans.md 文件

         */
//            _search_chans_L = load_job_chans(name = "L", user_chan_max, clib)
//            _full_download_chans_M = load_job_chans(name = "M", user_chan_max, clib)
//            logger.info("phraseL:${_search_chans_L.size} phraseM:${_full_download_chans_M.size}")


            log_trace("step60125 119")

        }


        val cnt = _inited.fetchAndIncrement()

        try {
            logger.info("step61598 start parse $cnt")
            ATAssert(cnt == 0) { "err50298 duplicate init $cnt" }
            faa()

        } catch (e: Throwable) {
            logger.warn("warn85495 failed to parse user data", e)

        } finally {

            logger.info("step61598 end parse $cnt")
        }


    }


    override lateinit var video_blacklist: List<YtbIdJava> //= cids_202509_AI美图_1080_BB_beauty001.values.toList()


    private lateinit var all_chans: ChanMap //by lazy { _search_channels_L }

    lateinit var _search_chans_L: ChanMap// = vaa + cids_政治_chansmd01.values.toList()
    lateinit var _full_download_chans_M: ChanMap

    override fun channel_lib(): Map<ChanId, IYtbChannelInfo> {
        return all_chans
    }

    override fun plist_files(): List<File> {
        val fs = File(_curr_user_dir, "List").listFilesAsList()
        return fs.filter { it.name.endsWith("plist.md") }
            .sortedBy { it.name }
    }

    val _userpara: UserConfigJson
        get() {
            /*
            原来的设计似乎是希望能随时刷新数据的。此处暂时简化为永久保存。
            20260411 改成了定时刷新机制。如此可能引发数据不一致的潜在问题？

             */
            return runBlocking {
                val jstr: String = _app_obj_cache_slow.get("user_para") {
                    val para = AppConfigJson.loadUserConfigJson(_curr_user_dir)
                    user_json_pretty.encodeToString(para)
                } as String
                user_json_pretty.decodeFromString<UserConfigJson>(jstr).apply {
                    this.downloadPhrases.forEachIndexed { idx, phrase -> phrase.tmpIndex = idx }

                    if (false) {
//                        这个检测似乎是没有意义的 可以去掉
                        downloadPhrases.map { it.type.name.first() }.joinToString("").let { ts ->
                            val regex = """[c]{0,100}d""".toRegex()
                            ATAssert(regex.matchEntire(ts) != null) { "err10979 $ts" }
                        }

                        downloadPhrases.last().let {
                            ATAssert(it.type == DownloadPhraseType.direct) { "err85994" }
                            it.once = false
                        }
                    }

                    ATAssert(this.downloadPhrases.isNotEmpty()) { "err70171" }

                    this.downloadPhrases.dropLast(1).let { begins ->
                        ATAssert(begins.all { it.percent >= 0 }
                                && begins.sumOf { it.percent } <= 100) { "err21091" }

                        downloadPhrases.last().percent = 100 - begins.sumOf { it.percent }

                        if (false) {
                            ATAssert(begins.all { it.type == DownloadPhraseType.chan }) { "err69054" }
                        }
                    }

                    ATAssert(downloadPhrases.all { it.percent >= 0 }) { "err77804" }


                }
            }
        }

    override val user_para: UserConfigJson
        get() {
            return _userpara
        }


    override fun curr_user_dir(): File {
        return _curr_user_dir
    }

    companion object {
        private val _inited = AtomicInt(0)
    }

}

fun UserDataServiceImplA.load_job_chans(
    name: String,
    user_chan_max: Duration,
    clib: Map<ChanId, IYtbChannelInfo>
): Map<ChanId, IYtbChannelInfo> {
    return user_config().downloadPhrases.first { it.name == name }
        .file.NN("err42356 empty file")
        .let { file ->
            parse_CListMD_file(
                file = File(curr_user_dir(), file),
                res = appPara.resolution,
                max_time_secs = user_chan_max.inWholeSeconds.toInt(),
            ).mapValues { (k, v) -> clib[k] ?: v }
        }
}

fun String.asFilenameDropLastNExts(n: Int): String {
    /*
    n>=1
    正则表达式来定义extension
    首先用dot进行分割
    然后对尾部进行匹配。最多匹配n项 并进行丢弃。

    如果全部丢弃，将抛出异常。

     */
    ATAssert(n >= 1 && this.isNotEmpty()) { "err92818" }
    val sp = this.split('.')

    var d = 0
    for (i in 0..sp.size - 1) {
        when {
            i >= n -> break
            sp[sp.size - 1 - i].matches(_ext_regex) -> d += 1
            else -> break

        }
    }
    if (d == sp.size) {
        AT_fail("err22847 $this")
    }
    return sp.dropLast(d).joinToString(".")
}

val _ext_regex = "[a-zA-Z0-9]{1,8}".toRegex()

