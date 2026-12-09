@file:Suppress("LocalVariableName", "SpellCheckingInspection")

package com.takahome.server.z_taka_etc3.p44jkj

//import com.dkn.takahome.p37download.f_build_core_simple_202509a
import com.dkn.common.acommon.printLines
import com.dkn.dkmp.ytb.Cat_ALL
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.file.scan.IScanFilesFilterA
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.f_扫描多文件的目录常用模式B_linux_2025OLD
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.old.Md5Base32Example
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.bcommon.toEpochMillis
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.download.VFileItem
import com.dkn.jvm.ytbtool.download.ytb_fname_maxbytes
import com.dkn.jvm.ytbtool.f_cal_trim_计算最大左侧子串
import com.dkn.jvm.ytbtool.normalize_fname_规范化文件名称中的字符_2025
import com.dkn.jvm.ytbtool.parse_mp4_fname_yvid
import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域
import com.dkn.z_taka_etc.p42etc.old.chalib_2025
import com.takahome.server.p30service.etc.app_work_data_dir
import com.takahome.server.p33download.appCtx
import java.io.File


fun demo_05_JKJ规则202509a_拷贝数据到局域网JKJ目录V11(mpara: IJkjParaV11) {
    logOLD.debug("step70154 start ${mpara.media_id}")
    Thread.sleep(if (app_is_prod) 1000 * 3 else 1000 * 3)

    val jkjstart = AT3.fepochSecs_double()
    val today_title = mpara.today_title

    val reportinfos = mutableListOf<Any>()

    val MKK: List<VFileItem> = appCtx.repo_service3.core_mkk

    val history_pjes = PubJkjEntry.load_entries(app_work_data_dir())
        .asSequence()
        .toMutableList()
    val history_pje_set = history_pjes.mapNotNull {
        if ("mediaId-${mpara.media_id}" in it.info) it.yvid else null
    }.toSet()

    val fmp4s: List<VFileItem> = MKK.asSequence()
        .filter { it.sfile.isNormalFile }
        .also {
            assert(it.all { vfi -> vfi.sfile.ext_lowercase == ext_mp4 })
        }
        .filter { it.ytbid !in history_pje_set }
        .filter {
            f_pd_mtime(
                mpara.jkj_start_ms,
                sfile = it.sfile,
                maxfilesize = mpara.jkj_MaxSingleFileSize,
                mtimespan = mpara.jkj_span_upload.toMillis()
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
            logOLD.info("step62088 jkj-mtime vfssize ${vfs.size}")
        }
        .filterIndexed { idx, vfi ->
            val yij = vfi.tmp_info ?: return@filterIndexed false
            assert(yij.duration > 0) { "err35711 " }
            val ok = f_pd_upload_date(yij, maxspan = mpara.jkj_span_upload)
            val durok = yij.duration in mpara.jkj_minDurMinutes * 60..Long.MAX_VALUE//para.jkj_MaxDurMinutes * 60
            ok && durok
        }
        .also { vfs ->
            logOLD.info("step59803 jkj-updateday vfssize ${vfs.size}")
        }

    val ffm: MutableMap<String, List<VFileItem>> =
        mpara.cats_meta.keys.associateWith { cat ->
            val cha_ids = mpara.cats_meta[cat]!!.map { it.id }.toSet()
            val catmp4s = f_jkj_group_join(
                items = fmp4s.filter { vfi -> vfi.tmp_info!!.channel_id in cha_ids }
                    .map { vfi ->
                        val tinfo = vfi.tmp_info!!
                        GrpItem(
                            vfi = vfi,
                            yvid = vfi.ytbid,
                            channel = chalib_2025.all_channels[tinfo.channel_id!!]!!,
                            uploadtime = tinfo.upload_date_LocalDate().atStartOfDay().toEpochMillis(),
                            duration = tinfo.duration,
                        )
                    },
                min_duration_secs = 60 * 2,
                max_duration_secs = run {
                    val m = mpara.lmt_cat_dur_minutes(cat)
                    val v时间倍数 = appCtx.appPara._i_jkj_videoRatio
                    val v播放倍速 = 1.5
                    (m * 60 * v时间倍数 * v播放倍速).toInt()
                },
            ).map { it.vfi }


            val vfis = f_jkj_根据时间进行选择(catmp4s, cat, mpara)

            assert(vfis.all { it.tmp_jkj_dur_clip >= 30 && it.tmp_jkj_ratio in 1.0..2.0 }) { "err64918" }
            vfis.forEach { vfi ->
                reportinfos.add("cat:$cat ${vfi.to_simplestr()}")
                history_pjes.add(
                    PubJkjEntry(
                        epoch = AT3.fepochMS(),
                        day = today_title,
                        yvid = vfi.ytbid,
                        fname = vfi.sfile.name,
                        jkj_dur = vfi.tmp_jkj_dur_original,
                        jkj_dur_clip = vfi.tmp_jkj_dur_clip,
                        jkj_ratio = vfi.tmp_jkj_ratio,
                        info = "mediaId-${mpara.media_id}"
                    )
                )
            }

            vfis
        }.toMutableMap()

    L构造文件名称@ run {
        val nidx_iter: Iterator<String> = f_num_iter(start = 5, step = 5, padn = 3)

        val yid_map = appCtx.repo_service22.core_mp4s.associateBy { it.yid!! }

        ffm.values.asSequence().flatten().shuffled()
            .toList()
            .let { vfis ->
                /*
                将时间在2分钟以上的视频，其中时间最短的视频放在最前面
                 */
                assert(vfis.all { it.tmp_jkj_dur_original > 0 }) { "err69434" }
                val h = vfis.asSequence().filter { it.tmp_jkj_dur_original > 60 * 2 }
                    .minByOrNull { it.tmp_jkj_dur_original }
                val b = listOf(h) + vfis.filter { it != h }
                b.filterNotNull()
            }
            .forEach { vfi: VFileItem ->
                val udstr = vfi.tmp_info!!.upload_date_LocalDate()
                val fname = run {
                    val yri = yid_map[vfi.ytbid]!!
                    val base32tail = Md5Base32Example.f_md5_to_base32_lowercase(yri.tmp_md5hash!!).takeLast(5)
                    val chaname = get_cha_name(chalib_2025, vfi) ?: "n"
                    val fbasename = vfi.sfile.file.nameWithoutExtension
                    val fname = "${nidx_iter.next()}-$chaname-${udstr}-mdb-${base32tail}-$fbasename.mp4"
                    val prm = parse_mp4_fname_yvid(fname)!!
                    val tta = normalize_fname_规范化文件名称中的字符_2025(prm.title)
                        .replace("""\s+""".toRegex(), " ")
                    val ttb = f_cal_trim_计算最大左侧子串(
                        tta,
                        maxbytes = ytb_fname_maxbytes,
                        maxchars = ytb_fname_maxbytes / 2
                    )
                    val fn = "$ttb[${prm.yvid}].mp4"
                    fn
                }

                vfi.tmp_jkj_fname = fname
            }
    }

    ffm[Cat_ALL] = ffm.values.flatten()

    fwrite_jkj(ffm, object : IJKJWritePara {
        override val jkj_生成_audioall_文件: Boolean = true
        override val delete_outdated_dir: Boolean = true
        override val report_content: String? = reportinfos.printLines().trim()

        override val media_para: IPubJkjMediaPara = mpara
    })

    PubJkjEntry.write_entries(app_work_data_dir(), history_pjes)

    val jkjend = AT3.fepochSecs_double()
    log2_info("step77712 jkj com.takahome.installer.main time:${((jkjend - jkjstart).toInt() / 60).WTS_} minutes")
}


fun parse_jkj_dir_yids(v_jkj_tdir: File): Set<String> {
    val jkj_destdir_yids: Set<String> = run {
        val sfall = IScanFilesFilterA.build_simple_filter(v_jkj_tdir)
        val sfis: List<SimpleFileItemJava> = f_扫描多文件的目录常用模式B_linux_2025OLD(scanFilter = sfall)
        sfis.asSequence()
            .mapNotNull { parse_yid_from_filename_by_最后一个正则匹配区域(it.file.name)?.id }
            .toSet()
    }
    return jkj_destdir_yids
}


