@file:Suppress("LocalVariableName", "SpellCheckingInspection")

package com.takahome.server.z_taka_etc3.p44jkj

import com.dkn.common.acommon.printLines
import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.download.VFileItem
import com.dkn.jvm.ytbtool.download.ytb_fname_maxbytes
import com.dkn.jvm.ytbtool.f_cal_trim_计算最大左侧子串
import com.dkn.jvm.ytbtool.normalize_fname_规范化文件名称中的字符_2025
import com.dkn.jvm.ytbtool.parse_mp4_fname_yvid
import com.dkn.z_taka_etc1.p42etc.old.chalib_2025
import com.dkn.z_taka_etc1.p42etc.parse_ffbkOLD
import com.takahome.server.p30service.bookmark.IFirefoxBookmarkParserPara
import com.takahome.server.p30service.etc.app_work_data_dir
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.user_data.bookmark.FFBKData
import com.takahome.server.z_taka_etc3.p44jkj.IJkjParaV11.Companion.JKJ_publish_stepbystep_media_id
import java.io.File
import kotlin.math.min

fun demo_05_JKJ规则202509a_Zqd拷贝数据到局域网JKJ存储目录(mpara: IPubJkjEtcPara) {
    log2_info("start data ${mpara.jkj_first_key}")
    val jkj_tdir: File = File(
        app_jkj_target_dir(),
        "${mpara.today_title}_${JKJ_publish_stepbystep_media_id}"
    ).makedirsIfNotExist()

    Thread.sleep(if (app_is_prod) 1000 * 10 else 1000 * 3)

//    val core = para.core_repo
    val MKK: List<VFileItem> = appCtx.repo_service3.core_mkk// run_demo_MKK(scan_dirs = scan_dirs)
//    val FAmap = core.cc文件FA.associateBy { it.file }

    val jkj_destdir_yids: Set<String> = parse_jkj_dir_yids(jkj_tdir)

    val history_pje = PubJkjEntry.load_entries(app_work_data_dir())
        .asSequence()
        .toMutableList()
    val history_pje_set = history_pje.map { it.yvid }.toSet()

    val json = mpara.fetch_ffbk_text()
    val ffbk_data: FFBKData = parse_ffbkOLD(object : IFirefoxBookmarkParserPara {
        override val firefoxBookmarkFile: File? = null// = json
    })

    val reportinfos = mutableListOf<Any>()
    val goodmp4_yvids: Map<String, YtbRepoDItem> = appCtx.repo_service22.core_mp4s.associateBy { it.yid!! }

    val highlevels = listOf(ffbk_data.L5bks, ffbk_data.L4bks, ffbk_data.L3bks)
    val ffbkm: Map<String, FFBookMarkItem> = ffbk_data.all.asSequence()
        .filter { bki -> highlevels.any { s -> bki in s } }
        .filter { bki -> contains_tag_single(bki, "ok").not() }
        .filter { bki -> contains_tag_single(bki, "todo") }
        .filter { bki ->
            val yvid = bki.tmpYtbItem!!.ytbid!!
            val ok = yvid in goodmp4_yvids && bki in ffbk_data.Res480bks
            ok
        }
        .associateBy { bki -> bki.tmpYtbItem!!.ytbid!! }

    log2_info("step90876 ffbkm. size:${ffbkm.size}")


    /*
    在本地文件mp4优秀存在

        L5-4-3级别
        排除ok
        实际mp4文件是完整的存在- FGoodMP4的子集
        屏蔽实际分辨率（只接受实际480分辨率的）height=480
        优先todo


     */


    val jkj_span_mtimemillis = mpara.jkj_span_upload.toMillis()

    var fmp4s: List<VFileItem> = MKK.asSequence()
        .filter { it.sfile.isNormalFile }
        .map {
            assert(it.sfile.ext_lowercase == ext_mp4)
            it
        }
        .filter { it.ytbid !in jkj_destdir_yids }
        .filter { it.ytbid !in history_pje_set }
        .filter {
            f_pd_mtime(
                jkj_start_ms = mpara.jkj_start_ms,
                it.sfile, mpara.jkj_MaxSingleFileSize,
                jkj_span_mtimemillis
            )
        }
        //如果已经在jkj目录内 则不要重复拷贝
        //高分辨率的排序在前面。如果同一个yid有多分辨率的文件，则去掉低分辨率的文件。
        .sortedBy { -it.sfile.length }
        //此刻文件很少。怎么操作都无所谓了。
        .distinctBy { it.ytbid }
        .shuffled()
        .toList()
        .also { vfs ->
            logOLD.info("step56484 jkj-mtime vfssize ${vfs.size}")
        }
        .filterIndexed { idx, vfi ->
            if (idx % 100 == 0) {
                logOLD.debug("step99046 jkj-filter $idx")
            }

//            val simplemeta = YtbMetaJson.get_simple_metajson_fname(vfi.ytbid)
//            val metajson = File(vfi.sfile.file.parentFile, simplemeta)
//
//            if (metajson !in FAmap || FAmap[metajson]!!.sfi.file_ctt == null) {
//                record_cnt(MyLogEvent.v1141_RepoMetajsonError).log_info()
//                return@filterIndexed false
//            }
//
//            val jsonstr = String(FAmap[metajson]!!.sfi.file_ctt!!)
//            val pij = JSON.parseObject(jsonstr, YtbMetaJson::class.java)
//            val yij = pij.ytb_info_json!!// YtbInfoJson.parse_from_ytb_infojson(jsonstr)!!
//            vfi.tmp_info = yij
            val yij = vfi.tmp_info ?: return@filterIndexed false
            assert(yij.duration > 0) { "err35711 " }
            val ok = f_pd_upload_date(yij, mpara.jkj_span_upload)
            val durok = yij.duration in mpara.jkj_minDurMinutes * 60..Long.MAX_VALUE//para.jkj_MaxDurMinutes * 60
            ok && durok //&& pratio > 0.0
        }
        .also { vfs ->
            logOLD.info("step19683 jkj-updateday vfssize ${vfs.size}")
        }


    var _all_dur = 0L
    fmp4s = fmp4s.filter { it.ytbid in ffbkm }.toList()
        .also {
            logOLD.info("step95774 jkj-zqd mp4size:${it.size}")
        }
        .shuffled()
        .mapNotNull { vfi ->
            val cat_limit_secs = 60 * 60
            vfi.tmp_info!!.channel_id!!
            val dur_original = vfi.tmp_info!!.duration
            val cratio = 1.3//para.vlib_jkj_channel_倍速(channel_id)
            val dur_real = (dur_original / cratio).toLong()
            val minlmt_secs = 30

            when {

                _all_dur >= cat_limit_secs -> return@mapNotNull null

                dur_real < minlmt_secs -> return@mapNotNull null

                _all_dur + dur_real < cat_limit_secs && true -> {
                    _all_dur += dur_real
                    vfi.tmp_jkj_dur_original = dur_original
                    vfi.tmp_jkj_dur_clip = dur_original
                    vfi.tmp_jkj_ratio = cratio
//                    f_increase_cnt(channel_id)
                    return@mapNotNull vfi
                }

                _all_dur + dur_real >= cat_limit_secs && true -> {
                    val dur_real2 = min((cat_limit_secs + 60 * 3) - _all_dur, dur_real)

                    when {
                        dur_real2 < minlmt_secs -> return@mapNotNull null

                        dur_real2.toDouble() / dur_real >= 1.0 / 5 -> {
                            _all_dur += dur_real2
                            vfi.tmp_jkj_dur_original = dur_original
                            //后续处理是首先trim截取 然后调整倍率。
                            vfi.tmp_jkj_dur_clip = (dur_real2 * cratio).toLong()
                            vfi.tmp_jkj_ratio = cratio
//                            f_increase_cnt(channel_id)
                            return@mapNotNull vfi
                        }

                        else -> return@mapNotNull null
                    }

                }

                else -> return@mapNotNull null

            }

        }

    fmp4s.forEach { vfi ->
        reportinfos.add(vfi.to_simplestr())
        history_pje.add(
            PubJkjEntry(
                epoch = AT3.fepochMS(),
                day = mpara.today_title,
                yvid = vfi.ytbid,
                fname = vfi.sfile.name,
                jkj_dur = vfi.tmp_jkj_dur_original,
                jkj_dur_clip = vfi.tmp_jkj_dur_clip,
                jkj_ratio = vfi.tmp_jkj_ratio,
                info = "pub:${IJkjParaV11.JKJ_publish_zqd_media_id}"

            )
        )
    }

    val ffm2 = mutableMapOf("politics" to fmp4s)

    L构造文件名称@ run {
        val nidx_iter = f_num_iter(start = 5, step = 5, padn = 3)
        ffm2.values.asSequence()
            .flatten()
            .shuffled()
            .forEach { vfi ->
                val fname = run {
                    val chatitle = get_cha_name(chalib_2025, vfi) ?: "n"
                    val fname: String =
                        "${nidx_iter.next()}-$chatitle-${vfi.sfile.file.nameWithoutExtension}.mp4"
                    val prm = parse_mp4_fname_yvid(fname)!!
                    val tta = normalize_fname_规范化文件名称中的字符_2025(prm.title)
                        .replace("""\s+""".toRegex(), " ")
                    val tt = f_cal_trim_计算最大左侧子串(
                        tta,
                        maxbytes = ytb_fname_maxbytes,
                        maxchars = ytb_fname_maxbytes / 2
                    )
                    val fn = "$tt[${prm.yvid}].mp4"
                    fn
                }
                vfi.tmp_jkj_fname = fname
            }
    }


    fwrite_jkj(ffm2, object : IJKJWritePara {
        override val report_content: String = reportinfos.printLines().trim()
        override val media_para: IPubJkjMediaPara = mpara
    })

    PubJkjEntry.write_entries(app_work_data_dir(), history_pje)

}

