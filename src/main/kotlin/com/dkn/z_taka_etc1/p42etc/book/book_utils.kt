package com.dkn.z_taka_etc1.p42etc.book

import com.takahome.server.z_taka_etc3.p44jkj.f_build_bookmedia_SBS_泛读_2th
import com.takahome.server.z_taka_etc3.p44jkj.f_build_bookmedia_ZAC_泛读
import com.takahome.server.z_taka_etc3.p44jkj.f_build_bookmedia_ZAC_精读_A
import java.io.File

interface IBkItem {

    val original_file: File?

    val file: File

    val bkgroup_title: String

    val isMusic: Boolean get() = false
}


enum class MediaLang {
    vEnglish, v中文
}

interface IPubEleSimple {
    val dur: Long

}

interface IDkBkgroupMedia {

    /*
返回 m4a文件
保证 进行正确的编码。
经过混响处理。

文件名称 xx-yyyy.m4a的样式 xx是数字 最好在 01-09之间随机分布。



 */


    /*

     */

    fun today_files(files_cnt: Int, es: List<IPubEleSimple>? = null): List<IBkItem>


    val title: String

//    val lang: MediaLang

    val sbbs: List<IDkSingleBookBuilder>

    val cfg_start_day: String
    val cfg_start_book: IDkSingleBookBuilder
    val cntPerDay: Int
    val duplicationPerFile: Int

    fun print_info(): String

    companion object {
        val book_media_ZAC_精读_2025: IDkBkgroupMedia by lazy {
            f_build_bookmedia_ZAC_精读_A()
        }

        val book_media_ZAC_泛读_2025: IDkBkgroupMedia by lazy {
            f_build_bookmedia_ZAC_泛读()
        }

        val bookgrp_media_SBS_精读_2025: IDkBkgroupMedia by lazy {
            build_book_media_SBS_精读()
        }

        val bookgrp_media_SBS_泛读_2025_a: IDkBkgroupMedia by lazy {
            f_build_bookmedia_ZAC_泛读()
        }
        val bookgrp_media_SBS_泛读_2025_b: IDkBkgroupMedia by lazy {
            f_build_bookmedia_SBS_泛读_2th()
        }

    }
}

/*
 */
class RandomNormalDisCfg(
    val mean: Double,
    val sigma: Double,
    val trim_min: Double,
    val trim_max: Double,
) {

    companion object {
        val normal_dis_ZAC by lazy {
            RandomNormalDisCfg(
                mean = 1.0,
                sigma = 1.3 - 1.0,
                trim_min = 1.0,
                trim_max = 1.5,
            )
        }

        val normal_dis_SBS by lazy {
            RandomNormalDisCfg(
                mean = 1.2,
                sigma = 1.4 - 1.2,
                trim_min = 1.0,
                trim_max = 1.6,
            )
        }
    }

}