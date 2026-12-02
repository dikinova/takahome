package com.takahome.server.z_taka_etc3.p44jkj


import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.ccommon.learn.RandomExample
import com.dkn.jvm.dcommon.AT3
import com.dkn.z_taka_etc1.p42etc.book.*
import com.dkn.z_taka_etc1.p42etc.old.chalib_2025
import com.dkn.z_taka_etc1.p42etc.old.load_chacfg_resfile
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.zetc.f_sync_stepbystep_to_DiskP_phuser
import java.io.File


val Title_IntensiveReading = "intensive reading"
val Title_ExtensiveReading = "extensive reading"

fun f_build_bookmedia_ZAC_精读_A(): IDkBkgroupMedia {

    /*



     */

    val bkgroup_title = "A $Title_IntensiveReading"

    val lang = MediaLang.vEnglish

    val books = IDkSingleBookBuilder.run {
        listOf(
            dkbm_Eng_AChristmasCarol,
            dkbm_Eng_CHARLOTTESWEB.with_min_max(min = 1, max = 21),
            dkbm_TheLittlePrince,
            dkbm_EngNCE_S3_kyks,
            dkbm_Eng_AnneOfGreenGables.with_min_max(min = 1, max = 21),
        )
            .onEach {
                it.generate_files()
            }
            .toList()
    }

    val bkdirs_zac = books//.map { it.media_files_dir.absolutePath }

    val cfg_start_day = appCtx.appPara._i_vJ精读_zac_start_day
    val cfgstartbook = books.first {
        it.book_title == appCtx.appPara._i_vJ精读_zac_start_book_title
    }

    return build_media_simple_a(
        bkdirs_zac, cfg_start_day,
        cfgstartbook, bkgroup_title,
//        lang,
        rncfg = RandomNormalDisCfg.normal_dis_ZAC,
        para_rndidx = 6,
        duplicationPerFile = 3,
        cntPerDay = 3,
    )
}


fun f_build_bookmedia_ZAC_泛读(): IDkBkgroupMedia {
    val booktitle = "A $Title_ExtensiveReading"
    val lang = MediaLang.v中文


    val books = IDkSingleBookBuilder.run {
        /*
         这个顺序是重要的

         问张爱晨 给出一个书单列表 一个个的听过去

         需要更换3本中文的非幻想类的书籍。

https://www.youtube.com/watch?v=_TNx24gdlVg
https://www.youtube.com/watch?v=Rvb2fwcKU98
https://www.youtube.com/watch?v=ySjkzHHRU9Q
https://www.youtube.com/watch?v=upc-7ieWc4I
https://www.youtube.com/watch?v=E5mU5RYT61o


https://www.youtube.com/watch?v=Y8hsM8Ez6nM

      */
        listOf(
            //------------------------------
            dkbm_诡秘之主_AVZE.with_max61(),
            dkbm_EngNCE_S1,
            dkbm_多情剑客无情剑.with_max61(),
            dkbm_EngNCE_S2,
            dkbm_边城_Z7Sv.with_max61(),
            dkbm_English_SongDu,
            dkbm_qe钱儿学诗词,//代替掉
            dkbm_EngNCE_S3_kyks,
            dkbm_hl凯叔红楼梦_妈妈纯享版,
            dkbm_EngNCE_S4,
            dkbm_hl红楼诗词_凯叔念诵,//用什么代替？
            dkbm_English背诵为王,
            //------------------------------
        )
            .onEach {
                it.generate_files()
            }
            .toList()
    }

    val bkdirs_zac = books//.map { it.media_files_dir.absolutePath }

    val cfg_start_day = appCtx.appPara._i_vF泛读_zac_start_day// "20251022"
    val cfgstartbook = books.firstOrNull {
        it.book_title == appCtx.appPara._i_vF泛读_zac_start_book_title
    } ?: AT3.fail("err91660")

    return build_media_simple_a(
        bkdirs_zac,
        cfg_start_day,
        cfgstartbook,
        booktitle,
//        lang,
        rncfg = RandomNormalDisCfg.normal_dis_ZAC,
        para_rndidx = 8,
        duplicationPerFile = 1,
        cntPerDay = 2,
    )
}


fun app_main_run_jkj_zac(today_title: String) {
    /*
 【有聲書】《了不起的心理学》 了解自己，看透他人，升级认知，解决难题—成为更优秀的人｜【SÁCH NÓI TRUNG】Tâm lý học thực tiễn｜The Great Psychology

  【有声书】《蛤蟆先生去看心理医生》罗伯特·戴博德（完整版）在心理上真正长大成人，独立、自信、充满希望地生活 – 天天有声书 Audiobooks Daily出品｜Official Channel


                 */

    val cats = listOf("english", "chinese")
    val (Cat_english, Cat_chinese) = cats

    val jkjpara = object : IJkjParaV11 {

        override val media_id: String = "zac"

        override val today_title: String = today_title
        override val jkj_start_ms: Long = AT3.fepochMS()
        override val info_records: ArrayList<String> = ArrayList()

        override val jkj_tdir: File = File(
            app_jkj_target_dir(),
            "${today_title}_${IJkjParaV11.JKJ_publish_stepbystep_media_id}"
        )

        override val v精读_bookgrp_media: IDkBkgroupMedia =
            IDkBkgroupMedia.book_media_ZAC_精读_2025

        override val v泛读_bookgrp_media_a: IDkBkgroupMedia =
            IDkBkgroupMedia.book_media_ZAC_泛读_2025


        override val cats_meta: Map<String, Set<YtbChannelInfo>> = run {
            /*
        news 评论
        因为时间非常有限。分解为太多的cat则导致很不方便，每个cat的时间都太短，不好规划。

         */
            cats.associateWith { cat ->
                val fname = "zac_media_$cat.adoc"
                val cinfos = load_chacfg_resfile(fname)
                    .map { (ucid, v) -> chalib_2025.all_channels[ucid]!! }
                    .toSet()
                cinfos
            }

            /*
        mapOf(
            Cat_esl to chalib_2025.chaids_202509_esl.values.toSet(),
            Cat_news to chalib_2025.chaids_202509_news.values.toSet(),
            Cat_etc to chalib_2025.chaids_202509_etc.values.toSet(),
            Cat_politics人文政经 to chalib_2025.chaids_202509_人文政治.values.toSet(),
            Cat_news新闻 to chalib_2025.chaids_202509_新闻.values.toSet(),
        )
                         */
        }

        private val cat_English_cids: Set<String> = cats_meta[Cat_english]!!.map { it.id }.toSet()
        private val cat_Chinese_cids: Set<String> = cats_meta[Cat_chinese]!!.map { it.id }.toSet()

        override fun jkj_channel_倍速(channel_id: String): Double {
            val r = when {
                channel_id in cat_English_cids ->
                    RandomNormalDisCfg(
                        mean = 1.2,
                        trim_min = 1.0,
                        trim_max = 1.7,
                        sigma = 0.15,
                    )

                channel_id in cat_Chinese_cids ->
                    RandomNormalDisCfg(
                        mean = 1.2 + 0.4,
                        trim_min = 1.0 + 0.4,
                        trim_max = 1.7 + 0.4,
                        sigma = 0.15,
                    )

                else ->
                    RandomNormalDisCfg(
                        mean = 1.2,
                        trim_min = 1.0,
                        trim_max = 1.3,
                        sigma = 0.15,
                    )
            }
            return RandomExample.random_double(r)
        }

        override fun lmt_cat_dur_minutes(cat: String): Int {
            val m_base = mapOf(
                Cat_english to 50,
                Cat_chinese to 50,
            )
            val m = when {
                app_is_prod -> m_base
                else -> m_base
            }
            assert(m.values.sum() == 100)
            val total = 45 - (15 + 10) - 3
            val m2 = m.entries.associate { (k, v) -> k to (v / 100.0 * total).toInt() }
            return m2[cat]!!
        }

        override val english_cats: List<String>
            get() = listOf(Cat_english)

        override val chinese_cats: List<String>
            get() = listOf(Cat_chinese)


    }

    f_jkj_before_write_mediafiles(jkjpara)

    demo_05_JKJ规则202509a_拷贝数据到局域网JKJ目录V11(jkjpara)

    f_sync_stepbystep_to_DiskP_phuser()
}


