package com.takahome.server.z_taka_etc3.p44jkj

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.NN
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.bcommon.*
import com.dkn.jvm.ccommon.pad3ZeroStr
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbInfoJsonJava.Companion.channel_id_NN
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.YtbRepoDItem.Companion.tmp_duration
import com.dkn.jvm.ytbtool.YtbRepoDItem.Companion.tmp_infojson_NN
import com.dkn.z_taka_etc1.p42etc.book.f_split_长度大致均匀划分_V1
import com.dkn.z_taka_etc1.p42etc.old.chalib_2025
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.starter.path_audiobooks_dir_q_audiobooks
import org.apache.commons.io.FileUtils
import java.io.File
import java.time.Duration


interface IBookBuilderPara {
    val title: String
    val chaids: List<YtbChannelInfo>

    val mtime_range: Pair<Long, Long>

    //时长的限制。单位秒。
    val duration_range: Pair<Long, Long> get() = Pair(60 * 3, Long.MAX_VALUE)

    val likecount_range: Pair<Long, Long>

    val maxitems: Int// get() = Int.MAX_VALUE

    val max_accumulate_secs: Long// get() = Long.MAX_VALUE

    val cratio: Double get() = 1.5

    val save_dir
        get() = "$path_audiobooks_dir_q_audiobooks/ytb_books".toFile()
            .assure_dir_exists()


}

class BookInfo(
    val title: String,
    val yids: List<String>,
)


fun f_gen_indexfile(mp4items: Set<YtbRepoDItem>, para: IBookBuilderPara) {
    /*
    首先生成yvid
    然后保存yvid到对应文件 savedir/$title.json

    按照 likecount 降序
    累计到特定的时间 以及 特定的项目

    最后聚合音频
        按照时间长度从小到大升序
        简单积累即可。分组。
        太短的就积累。
        太长的就分开。

        分为5分钟一组。

     */

    val chaidset = para.chaids.map { it.id }.toSet()

    val indexfile = File(para.save_dir, "${para.title}.json")
    if (indexfile.exists()) {
        log2_info("step64561 file exists, skip it. $indexfile")
        return
    }

    val yris: List<YtbRepoDItem> = mp4items.distinctBy { it.yid }
        .filter { it.tmp_infojson_NN.channel_id_NN in chaidset }
        .filter { it.tmp_infojson_NN.duration in para.duration_range.range() }
        .filter { it.sfi.mtime in para.mtime_range.range() }
        .filter { it.tmp_infojson_NN.like_count in para.likecount_range.range() }
        .sortedBy { -it.tmp_infojson_NN.like_count }
        .take(para.maxitems)
        .let { ys ->
            var dur = 0L
            ys.takeWhile { y ->
                dur += y.tmp_infojson_NN.duration
                dur < para.max_accumulate_secs
            }
        }.sortedBy { it.tmp_duration }


    val ctt = BookInfo(
        title = para.title,
        yids = yris.map { it.yid!! },
    ).toJsonStringPretty_fastjson2()
    indexfile.writeText(ctt)
    log2_info("step70804 write file. $indexfile")

}

fun f_gen_files(para: IBookBuilderPara) {
    /*
    首先生成yvid
    然后保存yvid到对应文件 savedir/$title.json

    按照 likecount 降序
    累计到特定的时间 以及 特定的项目

    最后聚合音频
        按照时间长度从小到大升序
        简单积累即可。分组。
        太短的就积累。
        太长的就分开。

        分为5分钟一组。
     */
    val indexfile = File(para.save_dir, "${para.title}.json")
    val bookinfo = JSON.parseObject(indexfile.readText(), BookInfo::class.java)

    val dstdir = "${para.save_dir}/${para.title}".toFile()
        .makedirsIfNotExist()
        .takeIf { it.listFiles().isEmpty() } ?: return

    val mp4files = appCtx.repo_service22.core_mp4s.associateBy { it.yid }
    val yris: List<YtbRepoDItem> = bookinfo.yids.map { mp4files[it]!! }

    yris.forEachIndexed { idx, yri ->
        val tdir = File(dstdir, "${para.title}_files").makedirsIfNotExist()
        val tfname = "id-${(idx + 1).pad3ZeroStr}_tt-${yri.file.name}"
        FileUtils.copyFile(yri.file, File(tdir, tfname))
    }

//    FFMpegUtils.f_concat简单合并多个参数格式完全一致的m4a文件()

    class YriWrapper(val yri: YtbRepoDItem) : IEle {
        override val duration: Long = yri.tmp_duration
    }

    val mygrps = f_split_toolong_mp4files(
        T = 60 * 5,
        yris.map { yri -> YriWrapper(yri) },
    )

    mygrps.forEachIndexed { idx, grp ->

        assert(grp.es.size == 1)
        val yri = grp.es[0].yri
        val tfname = "id-${(idx + 1).pad3ZeroStr}_tt-" + grp.es[0].yri.file.nameWithoutExtension + ".$ext_mp4"

        when {
            grp.is_join -> {
                FileUtils.copyFile(yri.file, File(dstdir, tfname))
                log2_info("step20168 copy file ${para.title} ${yri.file}")
            }

            else -> {
                assert(grp.es.size == 1 && grp.start >= 0 && grp.dur >= 0) { "err38250" }
                FFMpegUtils.f将视频按照时间截取(
                    input_file = yri.file,
                    output_file = File(dstdir, tfname),
                    trim_start = grp.start,
                    trim_duration = grp.dur,
                )
                log2_info("step57749 write file. start:${grp.start} dur:${grp.dur} file:${yri.file}")
            }
        }

    }

}

fun fgen_books_202501() {
    val items = appCtx.repo_service22.core_mp4s
    val now = AT3.fepochMS()
    val mta = now - Duration.ofDays(365).toMillis()

    val booktesta = object : IBookBuilderPara {
        override val title: String
            get() = "testa"
        override val chaids: List<YtbChannelInfo>
            get() = listOf(
                "UCETfu038u78m_aOzpZ8EIcQ",
                "UCayZLdYtL3aknSWPLKTZgHA",
                "UCFcEodCte5Z61D2aXZG23qQ",
            ).map { chalib_2025.all_channels[it].NN }
        override val mtime_range: Pair<Long, Long>
            get() = Pair(mta, now)
        override val likecount_range: Pair<Long, Long>
            get() = Pair(1000, Long.MAX_VALUE)
        override val maxitems: Int
            get() = 100
        override val max_accumulate_secs: Long
            get() = Duration.ofMinutes(10 * 30).toSeconds()
    }

    val book_globe = object : IBookBuilderPara {
        override val title: String
            get() = "GlobeEnglish"
        override val chaids: List<YtbChannelInfo>
            get() = listOf(
                "",
            ).mapNotNull { chalib_2025.all_channels[it] }
        override val mtime_range: Pair<Long, Long>
            get() = Pair(mta, now)
        override val likecount_range: Pair<Long, Long>
            get() = Pair(100, Long.MAX_VALUE)
        override val maxitems: Int
            get() = TODO("Not yet implemented")
        override val max_accumulate_secs: Long
            get() = TODO("Not yet implemented")
    }


    listOf(booktesta, book_esl202501).forEach { bk ->
        f_gen_indexfile(items, bk)
        f_gen_files(bk)
    }

}

val book_esl202501 = object : IBookBuilderPara {

    val now = AT3.fepochMS()
    val mta = now - Duration.ofDays(365 * 3).toMillis()

    override val title: String = "BookESL202501"
    override val chaids: List<YtbChannelInfo> = chalib_2025.chaids_202509_esl.values.toList()
    override val mtime_range: Pair<Long, Long>
        get() = Pair(mta, now)
    override val likecount_range: Pair<Long, Long>
        get() = Pair(1000, Long.MAX_VALUE)
    override val maxitems: Int
        get() = Int.MAX_VALUE
    override val max_accumulate_secs: Long
        get() = Duration.ofMinutes(10 * 30 * 5).toSeconds()
    override val duration_range: Pair<Long, Long>
        get() = Pair(60 * 3, 60 * 60 * 1)
    /*


         */
}


/*

写一个fish脚本 用ffmpeg将当前目录下的所有mp4文件 按照文件名称的顺序提取出其中的音频 合并为一个文件 并用loudnorm进行响度规范化 最后保存到out.m4a 文件中


 */

fun Pair<Long, Long>.range() = this.first..this.second

interface IEle {
    val duration: Long
//    val file: File
}

fun <T : IEle> f_split_toolong_mp4files(T: Int, yris: List<T>): List<MyGroup<T>> {
    /*
    仅仅将文件进行切分。不具备join的功能。

    T

    提前安装dur升序拍好顺序

    第一个元素 >= T*0.7

    E0 < 0.7 and E0+E1 >=0.7

    因为是dur升序 可以分为两个阶段 小数阶段 大数阶段
    小数用0.5作为分界 前面是累积算法
    后面是分割算法


     */
    val yris3 = yris// yris2.sortedBy { it.tmp_infojson_NN.duration }
    val yris_small = listOf<IEle>()// yris.takeWhile { it.duration.toDouble() / T < 0.5 }
    val yris_big = yris3.drop(yris_small.size)

    when {
        yris_small.isNotEmpty() -> {
            AT3.never()
            val grp = run {
                val y_runningfolds = yris_small.runningFold(0.0) { acc, e -> acc + e.duration }
                    .drop(1)
                assert(yris_small.size == y_runningfolds.size)

                val idx = y_runningfolds.indexOfFirst { accu -> accu >= 0.7 }.takeIf { it >= 0 } ?: 0
                MyGroup(es = yris_small.take(idx + 1))
            }

//            return listOf(grp) + f_split_toolong_mp4files(T, yris3.drop(grp.es.size))

        }

        yris_small.isEmpty() && yris_big.isNotEmpty() -> {
            val yri = yris_big[0]
            when {
                yri.duration < T * 1.5 -> {
                    return MyGroup(es = listOf(yri)).wrapAsList() + f_split_toolong_mp4files(T, yris3.drop(1))
                }

                yri.duration >= T * 1.5 -> {
                    val (_, plens) = f_split_长度大致均匀划分_V1(yri.duration.toInt(), T)
                    val starts = plens.runningFold(0) { acc, e -> acc + e }
                    val grps = plens.mapIndexed { i, plen ->
                        MyGroup(
                            es = listOf(yri),
                            start = starts[i].toLong(),
                            dur = plen.toLong(),
                        )
                    }

                    return grps + f_split_toolong_mp4files(T, yris3.drop(1))

                }

                else -> AT3.never()
            }
        }

        else -> return listOf()
    }


}

data class MyGroup<T : IEle>(val es: List<T>, val start: Long = -1, val dur: Long = -1) {
    /*
    如果是合并 start=-1
    如果是分割 start>=0 此时es只有1个元素

     */

    val is_join get() = start == -1L
}

