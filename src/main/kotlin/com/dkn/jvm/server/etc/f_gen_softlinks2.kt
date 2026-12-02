package com.dkn.jvm.server.etc

import androidx.compose.ui.util.fastJoinToString
import com.dkn.dkmp.ytb.UserResItem
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.z_taka_etc1.p42etc.filemp4_to_userresitem
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter


fun f_gen_xmp_files(goodMp4Files: Set<YtbRepoDItem>) {

    val lstb: List<UserResItem> = goodMp4Files.map { filemp4_to_userresitem(it) }

    lstb
        .forEach { urit ->

            val v = mapOf(
                "title" to urit.info_jsonN.title,
                "note" to urit.info_jsonN.description,
                "channel" to urit.info_jsonN.channel,
                "view" to urit.info_jsonN.view_count,
                "like" to urit.info_jsonN.like_count
            )

            val dsp = v.map { e -> "${e.key}:${e.value}" }.fastJoinToString(" ,")

            val oper = XmpDataOperation(
                description = dsp,
                description_lang = "zh-CN",
                createDate = "2022-02-22",
                tags = listOf(),
                rating = 3,
            )

            val mp4file = urit.path!!.toFile()

            val xmpfile = File(mp4file.parentFile, "${mp4file.name}.xmp")

            if (xmpfile.exists().not()) {
                XmpDataOperation.update_xmp_file(xmpfile, oper)
            }


        }


}

fun dateToEpochMillis(dateStr: String, zone: ZoneId = ZoneId.systemDefault()): Long {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val localDate = LocalDate.parse(dateStr, formatter)
    // 转换为当天开始时刻（00:00）的毫秒数
    return localDate.atStartOfDay(zone).toInstant().toEpochMilli()
}

val UserResItem.file: File get() = this.path!!.toFile()

