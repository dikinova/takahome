package com.takahome.server.z_taka_etc3.p44jkj

import com.dkn.dkmp.ytb.Cat_esl
import com.dkn.dkmp.ytb.Cat_news
import com.dkn.dkmp.ytb.Cat_news新闻
import com.dkn.dkmp.ytb.Cat_politics人文政经
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.bcommon.etc.DKResourceUtils
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.dcommon.AT3
import com.dkn.z_taka_etc1.p42etc.book.*
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_刘瑜_民主的细节
import com.takahome.server.p33download.zetc.f_sync_stepbystep_to_DiskP_phuser
import org.apache.commons.io.FileUtils
import java.io.File

fun app_main_run_jkj_stepbystep(today_title: String) {
    val jkjpara = object : IJkjParaV11 {
        override val media_id: String = IJkjParaV11.JKJ_publish_stepbystep_media_id

        override val today_title: String = today_title

        override val jkj_tdir: File = app_jkj_target_dir()

        override val jkj_start_ms: Long = AT3.fepochMS()
        override val info_records: ArrayList<String> = ArrayList()

        override val v精读_bookgrp_media: IDkBkgroupMedia =
            IDkBkgroupMedia.bookgrp_media_SBS_精读_2025

        override val v泛读_bookgrp_media_a: IDkBkgroupMedia =
            IDkBkgroupMedia.bookgrp_media_SBS_泛读_2025_a

        override val v泛读_bookgrp_media_b: IDkBkgroupMedia =
            IDkBkgroupMedia.bookgrp_media_SBS_泛读_2025_b

        override val english_cats: List<String> = listOf(Cat_esl, Cat_news)
        override val chinese_cats: List<String> = listOf(Cat_news新闻, Cat_politics人文政经)

        override val cats_meta: Map<String, Set<YtbChannelInfo>> =
            IJkjServiceV11.jkj_SBS_cat_chan_map_v11

        override fun lmt_cat_dur_minutes(cat: String): Int {
            return IJkjServiceV11.jkj_SBS_cat_limit_minutes[cat]!!

        }
    }


    fun copyres(fname: String) {
        DKResourceUtils.getResourceAsStream(fname).use { ins ->
            File(jkjpara.jkj_tdir, "${jkjpara.dir_first_level}/$fname")
                .also { it.parentFile.makedirsIfNotExist() }
                .outputStream().use { ots ->
                    ins.copyTo(ots)
                }
        }
    }

    fun copy_files() {


        //拷贝说明文件
        val fname = "stepbystep_说明.md"
        copyres(fname)
        copyres("stepbystep_说明.pdf")

        var ctt = ""// load_resfile_as_str(fname)

        ctt = """


${IDkBkgroupMedia.book_media_ZAC_精读_2025.print_info()}

${IDkBkgroupMedia.book_media_ZAC_泛读_2025.print_info()}

${IDkBkgroupMedia.bookgrp_media_SBS_精读_2025.print_info()}
            
            
        """.trimIndent()

        File(jkjpara.jkj_tdir, "${jkjpara.dir_first_level}/some_books.txt")
            .also { it.parentFile.makedirsIfNotExist() }
            .writeText(ctt)
    }

    fun f_before() {

        L将bookmedia内容首先写入@ run {
            /*
            主要是防止后续的程序出错 起码在任何情况下可以保证 基本的media文件的生成。
             */
            f_jkj_before_write_mediafiles(jkjpara)

            copy_files()
        }

    }

    fun f_after() {


    }



    f_before()

    demo_05_JKJ规则202509a_拷贝数据到局域网JKJ目录V11(jkjpara)

    f_after()

    f_sync_stepbystep_to_DiskP_phuser()
}


fun f_build_bookmedia_SBS_泛读_2th(): IDkBkgroupMedia {
    val booktitle = "${Title_ExtensiveReading} C"

    val books = IDkSingleBookBuilder.run {
        /*



https://www.youtube.com/watch?v=_TNx24gdlVg
https://www.youtube.com/watch?v=Rvb2fwcKU98
https://www.youtube.com/watch?v=ySjkzHHRU9Q
https://www.youtube.com/watch?v=upc-7ieWc4I
https://www.youtube.com/watch?v=E5mU5RYT61o


https://www.youtube.com/watch?v=Y8hsM8Ez6nM

      */
        listOf(
            //------------------------------

            dkbm_EngNCE_S1,

            dkbm_刘瑜_民主的细节.with_max61(max = -1),

            dkbm_English_SongDu,

            dkbm_刘瑜_观念的水位.with_max61(max = -1),

            dkbm_EngNCE_S2,

            dkbm_EngNCE_S3_kyks,

            dkbm_EngNCE_S4,

            dkbm_English背诵为王,
            //------------------------------
        )
            .onEach {
                it.generate_files()
            }
            .toList()
    }

    val cfg_start_day = "20251102"// "20251022"
    val cfgstartbook = books.firstOrNull {
        it.book_title == dkbm_刘瑜_民主的细节.book_title
    } ?: AT3.fail("err92064")

    return build_media_simple_a(
        sbbs = books,
        cfg_start_day = cfg_start_day,
        cfg_start_book = cfgstartbook,
        bkgroup_title = booktitle,
//        lang,
        rncfg = RandomNormalDisCfg.normal_dis_SBS,
        para_rndidx = 9,
        duplicationPerFile = 1,
        cntPerDay = 2,
    )
}


fun f_jkj_before_write_mediafiles(jkjpara: IJkjParaV11) {
    val bookmedias = jkjpara.bk_medias()
    val items: List<IBkItem> = bookmedias.map { it.today_files(files_cnt = 3) }.flatten()
//    val eng_srcfiles = jkjpara.v精读_book_media.today_files(files_cnt = 3)
//    val ch_srcfiles = c?.today_files(files_cnt = 3) ?: listOf()
    (items).forEach { bkitem ->
        val tfile =
            File(jkjpara.jkj_tdir, "${jkjpara.dir_first_level}/${jkjpara.today_title}-media-${bkitem.file.name}")
        tfile.parentFile.makedirsIfNotExist()
        if (tfile.exists().not()) {
            FileUtils.copyFile(bkitem.file, tfile)
            log2_info("step48063 media files copied. f:${tfile}")
        }
    }
}