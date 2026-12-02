@file:Suppress("LocalVariableName")

package com.dkn.z_taka_etc1.p42etc.book


import com.dkn.common.acommon.printLines
import com.dkn.common.acommon.size_1KB
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.str_to_dayn_from2000
import com.dkn.jvm.bcommon.tmp_file
import com.dkn.jvm.ccommon.learn.RandomExample
import com.dkn.jvm.ccommon.padZeroStr
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.dkn.jvm.ytbtool.to_normalize_fname_规范化文件名称中的字符2025
import com.dkn.z_taka_etc1.TTSLib
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_EngNCE_S4
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.jcommon.ffmpeg.ext_m4a
import com.takahome.server.z_taka_etc3.p44jkj.Title_ExtensiveReading
import com.takahome.server.z_taka_etc3.p44jkj.Title_IntensiveReading
import com.takahome.server.z_taka_etc3.p44jkj.app_daystr_get_jkj_affective_day
import java.io.File
import kotlin.random.Random


private val book_channel_dir: File by lazy {
    when {
        app_is_prod -> {
            val patha =
                "/mnt/w_hot/_DISC_H_BAK/100G_English_Download/zqd_podcasts/Audio.Book.-.The.Little.Prince/podcast_files/"
            File(patha)
        }

        else -> {
            val thelittle = File("/media/f/UDIKIB/etc/Audio.Book.-.The.Little.Prince/podcast_files/")
            thelittle
        }
    }
}

fun IDkBkgroupMedia.Companion.build_book_media_ZQD_泛读(): IDkBkgroupMedia {
    /*
    目前没有使用。
     */
    var basedir: String

    val abdir = IDkSingleBookBuilder.disc_p_audiobooks
    basedir = abdir.absolutePath

    val OxfordBookwormsS2 = "$basedir/OxfordBookworms-S2-podcast/"
    val OxfordBookwormsS3 = "$basedir/OxfordBookworms-S3-podcast/"
    val OxfordBookwormsS4 = "$basedir/OxfordBookworms-S4-podcast/"
    val HP6 = "$basedir/HP6/podcast_files/"
    val LemonySnicket = "$basedir/LemonySnicket/podcast_files/"

    val booktitle = Title_ExtensiveReading

    val lang = MediaLang.v中文

    val bkdirs_b =
        /*
            这个顺序是重要的

            问张爱晨 给出一个书单列表 一个个的听过去
         */
        IDkSingleBookBuilder.run {
            listOf(
                dkbm_诡秘之主_AVZE,
                dkbm_EngNCE_S2,
                dkbm_术师手册,
                dkbm_English_SongDu,
                dkbm_qe钱儿学诗词,
                dkbm_EngNCE_S4,
                dkbm_hl红楼诗词_凯叔念诵,
                dkbm_English背诵为王,
                dkbm_hl凯叔红楼梦_妈妈纯享版,
            )
                .onEach {
                    it.generate_files()
                }
//                .map { it._dest_dir.absolutePath }
                .toList()
        }

    val cfg_start_day = "20251020"
    val cfgstartbook = IDkSingleBookBuilder.dkbm_诡秘之主_AVZE

    return build_media_simple_a(
        bkdirs_b,
        cfg_start_day, cfgstartbook,
        booktitle,
//        lang,
        rncfg = RandomNormalDisCfg.normal_dis_SBS,
        para_rndidx = 8,
        duplicationPerFile = 1,
        cntPerDay = 2,
    )

}

fun IDkBkgroupMedia.Companion.build_book_media_SBS_精读(): IDkBkgroupMedia {

    /*

zac
    Bookworms    30个（圣诞颂歌 双城记 简写全本）
    TheLittlePrince 10个 全本
    k-CHARLOTTES-WEB-pQJc_id-025.mp4 30个 全本
    NCE-S3 30个 全本
    AnneOfGreenGadles 70个 全本


张启迪计划
    在上面的内容上增加一些

    NCE-S4  15个 全本
    诵读文选 20个 全本
    HP6 50个 半本 id [1,53]之间





 🐷🕷️ CHARLOTTE'S WEB (Audiobook FULL TEXT Read-along) 🕷️🐷
https://www.youtube.com/watch?v=voEvfc-pQJc

《綠山牆的安妮》的英文名称是 Anne of Green Gables。
👉 详细信息：
作者：L. M. Montgomery（露西·莫德·蒙哥马利）
出版时间：1908年
背景：故事发生在加拿大爱德华王子岛（Prince Edward Island）
内容简介：讲述一个孤儿女孩 Anne Shirley 被误送到马修和玛丽拉兄妹家（Green Gables）后，在小镇艾文利（Avonlea）成长的温馨故事。


     */

    var basedir: String

    val abdir = IDkSingleBookBuilder.disc_p_audiobooks
    basedir = abdir.absolutePath


//    val HP6JimDale = "$basedir/podcast_files_HP6JimDale/"

    val OxfordBookwormsS2 = "$basedir/OxfordBookworms-S2-podcast/"
    val OxfordBookwormsS3 = "$basedir/OxfordBookworms-S3-podcast/"
    val OxfordBookwormsS4 = "$basedir/OxfordBookworms-S4-podcast/"
    val HP6 = "$basedir/HP6/podcast_files/"
    val LemonySnicket = "$basedir/LemonySnicket/podcast_files/"

    /*
/mnt/w_hot/_DISC_H_BAK/100G_English_Download/zqd_podcasts/OxfordBookworms-S2-podcast

     */
    val bgroup_title: String = "S $Title_IntensiveReading"

    var cfg_start_day: String

    val lang = MediaLang.vEnglish

    val dmzac = book_media_ZAC_精读_2025

    val bkdirs_zac = dmzac.sbbs

    cfg_start_day = dmzac.cfg_start_day
//    cfg_start_day = "20251001"


    val bkdirs_b = listOf(
        *bkdirs_zac.toTypedArray(),

        IDkSingleBookBuilder.dkbm_English_SongDu,//._dest_dir.absolutePath,
        dkbm_EngNCE_S4,//._dest_dir.absolutePath,
        dkbm_HP6JimDale,//._dest_dir.absolutePath,

    )

    val cfgstartbook = dmzac.cfg_start_book// IDkBookSingleBuilder.dkbm_TheLittlePrince

    return build_media_simple_a(
        bkdirs_b,
        cfg_start_day,
        cfgstartbook,
        bgroup_title,
//        lang,
        rncfg = RandomNormalDisCfg.normal_dis_SBS,
        para_rndidx = 6,
        duplicationPerFile = dmzac.duplicationPerFile,
        cntPerDay = dmzac.cntPerDay,
    )

}

fun build_media_simple_a(
    sbbs: List<IDkSingleBookBuilder>,
    cfg_start_day: String,
    cfg_start_book: IDkSingleBookBuilder,
    bkgroup_title: String,
//    _lang: MediaLang,
    rncfg: RandomNormalDisCfg,
    para_rndidx: Int? = null,
    cntPerDay: Int,
    duplicationPerFile: Int = 1,
): IDkBkgroupMedia {

    val media_dir_map = sbbs.associateBy { it.media_files_dir }

    class FItem(
        val book: IDkSingleBookBuilder,
        val file: File,
        val part_idx: Int,
    )

    fun f_get_item(file: File): FItem {
        val nmap = parse_map_from_dirlike_name(file.nameWithoutExtension)
        val id = nmap["id"]!!
        return FItem(
            book = media_dir_map[file.parentFile]!!,
            file = file,
            part_idx = id.toInt()
        )
    }

    fun f_tts_pre_files(f: File): List<File> {
        val item = f_get_item(f)
        val fs = listOf(bkgroup_title, item.book.book_tts_title!!, "part ${item.part_idx}")
            .map { TTSLib.gen_tts_m4a_audio_file(it) }
//        val tts_title = "audio book ${} part ${item.part}"
        return fs
    }

    assert(cntPerDay in 1..5) { "err44741" }

    val files: List<File> = sbbs
        .map { sbb ->
            sbb.list_media_files()
                .map { f_get_item(it) }
                .filter { it.part_idx in sbb.min_n until sbb.max_n_exclusive_used }
                .map { it.file }
        }
        .flatten()
        .let { files ->
            f_duplicate(files, n = duplicationPerFile)
        }


    assert(files.isNotEmpty()) { "err26789 bkdirs:$sbbs" }

    if (!app_is_prod) {
        files.forEach { f ->
            assert(FFMpegUtils.ffprobe_stream_duration_info(f, get_res = false)[0].duration > 0) {
                "err68132"
            }
        }
    }

    return object : IDkBkgroupMedia {
        override val title: String = bkgroup_title// "zqdenglish"

        //        override val lang: MediaLang = _lang
        override val sbbs: List<IDkSingleBookBuilder> = sbbs//.map { it.toFile() }
        override val cfg_start_day: String = cfg_start_day
        override val cfg_start_book: IDkSingleBookBuilder = cfg_start_book
        override val cntPerDay: Int
            get() = cntPerDay
        override val duplicationPerFile: Int
            get() = duplicationPerFile

        override fun print_info(): String {
            fun fsb(sb: IDkSingleBookBuilder) = """
==== book ${sb.book}
文件目录 ${sb.media_files_dir}                   
                
            """.trimIndent().trim()

            return """
    
=== bkgroup $title
    
${
                sbbs.map { fsb(it) }.printLines()
            }
    
    
    
""".trimIndent().trim()

        }

        //------------------------------------------------------
        override fun today_files(files_cnt: Int, es: List<IPubEleSimple>?): List<IBkItem> {
            /*

返回 m4a文件
保证 进行正确的编码。
经过混响处理。

文件名称 xx-yyyy.m4a的样式 xx是数字 最好在 01-09之间随机分布。

这里结果总是和 除数（右操作数）保持相同的符号。严格数学意义的“模”：用 .mod()。

*/
            assert(files_cnt in 0..88) { "err47138 $files_cnt" }

            fun f_file_of_idx(i: Int): File = files[i.mod(files.size)]

            val todaystr = app_daystr_get_jkj_affective_day()
            val curr_dayn = str_to_dayn_from2000(todaystr)!!
            val start_tdayn = str_to_dayn_from2000(cfg_start_day)!!
            val cfg_target_idx = files
                .indexOfFirst { file -> file.absolutePath.contains(cfg_start_book.book_title) }
                .takeIf { idx -> idx >= 0 }
                ?: AT3.fail("err81966 ${cfg_start_book.book_title}")

            val idx_start: Int = run {
                val Cr = curr_dayn
                val C = cntPerDay
                val S = start_tdayn
                val Cid = cfg_target_idx

                /*
                x === Cr
                y = (C*x + b).mod（size)

                C*S + b === Cid --> b = Cid - C*S
                so,
                    y = (C * x + (Cid - C * S)).mod(size)

                 */

                // tdayn -> Cid
                //去余数。如此可以无限循环下去。

                (C * Cr + (Cid - C * S)).mod(files.size)
            }
            val tfiles = (0 until cntPerDay).map {
                f_file_of_idx(idx_start + it).also { tfile ->
                    assert(tfile.exists() && tfile.length() > size_1KB) { "err75852 $tfile" }
                }
            }

            //用这个控制 精读or泛读的资料不会太过靠近后面。因为后面的时间可能会有其他的事情耽误。
            val RndIdxMax = 2
            val rand_idxs: List<String> = run {
                tfiles.map {
                    //可以通过参数直接指定。
                    if (para_rndidx != null) {
                        return@map para_rndidx.padZeroStr(3)
                    }
                    Random.nextInt(
                        0,
                        (files_cnt + 2).coerceAtMost(RndIdxMax + 1)
                    )
                        .let { rndid ->
                            val IdxFixed = 4
                            rndid.padZeroStr(3)
//                            "%02d".format(rndid)
//                            "%02d".format(IdxFixed)
                        }
                }
                    .sorted()
            }

            fun f_loudnorm_faster(_fidx: Int, tfile: File): IBkItem {
                val tfilename_part = tfile.nameWithoutExtension.to_normalize_fname_规范化文件名称中的字符2025()
                    .replace("_", "-")
                val rand_idx: String = rand_idxs[_fidx]
                /*
                规范化响度的同时 将输出文件的格式统一为 m4a格式。
                 */
                val inputf: File = when (tfile.extension) {
                    ext_mp4 -> {
                        //如果是视频 需要提前转换为 m4a
                        val tf = tmp_file(ext = "m4a")
                        FFMpegUtils.f_mp4_gen_m4afile(inputfile = tfile, outputfile = tf)
                            ?: AT3.fail()
                        tf
                    }

                    else -> tfile
                }

                val tmpf_a = tmp_file(ext = ext_m4a)

                FFMpegUtils.f_loudnorm_音频响度规范化(
                    input_file = inputf,
                    output_file = tmpf_a
                ) ?: AT3.fail("err43242  $tfile $tmpf_a")

                assert(tmpf_a.exists() && tmpf_a.length() > size_1KB) { "err96639 $tfile $tmpf_a" }
                log2_info("step48627 book media today file: $tfile $tmpf_a")

                val ratio = RandomExample.random_double(rncfg)

                val tmpf_b = tmp_file(ext = "m4a", prefix = "$rand_idx-book_$tfilename_part")
                FFMpegUtils.f将音频的倍率增加(inputfile = tmpf_a, outputfile = tmpf_b, ratio = ratio)
                    ?: AT3.fail("err54843")

                val r = object : IBkItem {
                    override val original_file: File?
                        get() = tfile
                    override val file: File
                        get() = tmpf_b
                    override val bkgroup_title: String
                        get() = bkgroup_title

                }
                return r

            }

            val VerMultiple = 0
            val VerSingle = 1

            val version = VerSingle
            when (version) {
                VerMultiple -> {
                    return tfiles.mapIndexed { i, f -> f_loudnorm_faster(i, f) }
                }

                VerSingle -> {
                    val rs: List<IBkItem> = tfiles.mapIndexed { i, f -> f_loudnorm_faster(i, f) }
                    val tmpf_c = tmp_file(ext = ext_m4a)
                    val rs0 = rs[0].file

                    FFMpegUtils.f_concat简单合并多个参数格式完全一致的m4a文件(
                        input_files = rs.map {
                            val prompt = f_tts_pre_files(it.original_file!!)
                            val b = it.file
                            listOf(*prompt.toTypedArray(), b)
                        }.flatten(),
                        output_file = tmpf_c
                    ) ?: AT3.fail("err59187")
                    //复用rs0这个文件。这个文件的名称仍然保留一些信息。所以直接复用该文件。

                    rs0.deleteIgnoreError()
                    FFMpegUtils.f_loudnorm_音频响度规范化(
                        input_file = tmpf_c,
                        output_file = rs0
                    ) ?: AT3.fail("err36409")
//                    FileUtils.copyFile(tmpf_c, rs)

                    val r = object : IBkItem {
                        override val original_file: File?
                            get() = null //后续没有使用该信息。
                        override val file: File = rs0
                        override val bkgroup_title: String = bkgroup_title
                    }
                    return listOf(r)
                }

                else -> AT3.never()
            }

        }


    }
}


fun <T> f_duplicate(list: List<T>, n: Int): List<T> {

    assert(n > 0)
    val size = list.size
    fun fes(i: Int): List<T> {
        assert(i in 0 until size)
        val start = (i - n + 1).coerceAtLeast(0)
        val end = i + 1
        return list.drop(start).take(end - start)
    }

    return list.mapIndexed { i, e -> fes(i) }.flatten()
}


fun main() {
    AT3._app_profile = AT3.ProfileDev
    val bookcha = IDkBkgroupMedia.bookgrp_media_SBS_精读_2025

}