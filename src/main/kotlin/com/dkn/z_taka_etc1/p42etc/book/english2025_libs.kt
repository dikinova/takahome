package com.dkn.z_taka_etc1.p42etc.book

import com.dkn.common.acommon.printLines
import com.dkn.common.acommon.reg_spaces
import com.dkn.common.acommon.size_1MB
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.*
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.old.app_loggerOLD
import com.dkn.jvm.ccommon.pad3ZeroStr
import com.dkn.jvm.ccommon.padZeroStr
import com.dkn.jvm.dcommon.AT2.Companion.log_warn
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.to_normalize_fname_规范化文件名称中的字符2025
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion._englishClassicalReadings
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_EngNCE_S1
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_EngNCE_S2
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_EngNCE_S3
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_EngNCE_S3_kyks
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_EngNCE_S4
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_Eng_AnneOfGreenGables
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_Eng_CHARLOTTESWEB
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_Eng_FamilyAlbumUSA
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_English_SongDu
import com.dkn.z_taka_etc1.p42etc.book.IDkSingleBookBuilder.Companion.dkbm_English背诵为王
import com.dkn.z_taka_etc1.p42etc.old.path_mnt_q
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.jcommon.ffmpeg.MediaStreamDurationInfo
import com.takahome.server.jcommon.ffmpeg.ext_m4a
import com.takahome.server.jcommon.ffmpeg.ext_mp3
import com.takahome.server.p33download.starter.path_audiobooks_dir_q_audiobooks
import org.apache.commons.io.FileUtils
import java.io.File
import java.time.Duration
import kotlin.math.absoluteValue

interface IDurValue {
    val v_dur: Double
    val id_str: String
}

fun f_acc_group(vs: List<IDurValue>, t: Double): List<List<IDurValue>> {
    /*
    累加数据 达到目标t的 70% 以上 不超过 140% 以下
    用 max-v/t 估算幅度

    超过 t 70%的单独一组

    其余的合并

    最大值 554 / 600= 92.34

    这个分组算法并不是很好。总体上是非常粗糙的。

     */
    assert(t > 0 && vs.all { it.v_dur > 0 })
    val Lmin = 0.7 * t
    val Lmax = 1.4 * t

    val vsingle = vs.filter { it.v_dur >= Lmin }.map { it.id_str }.toSet()

    val rs: MutableList<List<IDurValue>> = mutableListOf()

    val gtmp = mutableListOf<IDurValue>()

    fun gclose() {
        if (gtmp.isNotEmpty()) {

            rs.add(gtmp.toList())
            gtmp.clear()

        }
    }
    vs.forEach { ve ->
        val sumo = gtmp.sumOf { it.v_dur }
        when {
            ve.id_str in vsingle -> {

                when {
                    sumo >= Lmin -> {
                        gclose()
                        gtmp.add(ve)
                    }

                    sumo < Lmin && sumo + ve.v_dur < Lmax -> {
                        gtmp.add(ve)
                        gclose()
                    }

                    else -> {
                        gclose()
                        gtmp.add(ve)
                    }
                }

            }

            else -> {
                when {
                    sumo + ve.v_dur < t -> {
                        gtmp.add(ve)
                    }

                    else -> {
                        gclose()
                        gtmp.add(ve)

                    }

                }

            }


        }
    }

    gclose()

    return rs

}

class DurPojo(
    override val v_dur: Double,
    override val id_str: String,
    val durinfo: MediaStreamDurationInfo?,
    val file: File,


    ) : IDurValue


data class VLen长度估计(val number: Int, val len片段长度: Int) {

    fun to_pair() = Pair(number, len片段长度)
}

fun f_split_长度大致均匀划分_V1(v总长: Int, v片段长度: Int): Pair<Int, List<Int>> {
    assert(v总长 > 0 && v片段长度 > 0)
    val n = v总长 / v片段长度
    val plen = v总长 / n
    assert(n >= 1 && plen >= 1) { "err76347 $n $plen" }

    /*
            (1..n).forEach { i ->
                val idstr = "%03d".format(file_id)
                val ss = (i - 1) * plen
                val tsecs = if (i != n) plen else (dt.v_dur.toInt() - (n - 1) * plen)
                println("ss:$ss tsecs:$tsecs i:$i file:$f")

     */
    val plens = (1..n).map { i ->
//        val ss = (i - 1) * plen
        val tsecs = if (i != n) plen else (v总长 - (n - 1) * plen)
//        println("ss:$ss tsecs:$tsecs i:$i file:$f")
        tsecs

    }

    return Pair(plen, plens)//VLen长度估计(number = n, len片段长度 = plen)
}

interface IHandlePara {

    val input_files: List<File>

    fun fname_part(f: File): String? {
        return f.nameWithoutExtension.to_normalize_fname_规范化文件名称中的字符2025()
    }

}

fun f_genbook_split_mp3_类似HP6的结构(para: IHandlePara, sbb: IDkSingleBookBuilder) {
    /*
    原始资料是分章节的。但是某些较长章节需要分开。
     */


    val book: String = sbb.book
    val dest_dir = sbb.dest_dir_take_if_empty ?: return
    val spanT: Long = sbb.span_secs

    var file_id = 1
    val mdif: List<DurPojo> = para.input_files
        .sortedBy { it.name }
        .mapIndexed { fidx, f ->
            val durinfo = FFMpegUtils.ffprobe_stream_duration_info(f, get_res = false)[0]
            println(durinfo)
            val dt = DurPojo(
                v_dur = durinfo.duration,
                id_str = fidx.toString(),
                durinfo = durinfo,
                file = f
            )

            val (plen, plens) = f_split_长度大致均匀划分_V1(dt.v_dur.toInt(), spanT.toInt())
            val n = plens.size
            assert(n >= 1)

            val ext = para.input_files[0].extension

            (1..n).forEach { i ->
                val idstr = "%03d".format(file_id)
                val ss = (i - 1) * plen
                val tsecs = plens[i - 1]
//                val tsecs = if (i != n) plen else (dt.v_dur.toInt() - (n - 1) * plen)

                println("ss:$ss tsecs:$tsecs i:$i file:$f")

                val fnpart = (para.fname_part(f) ?: "")
                    .replace("_", "-")
                    .replace(reg_spaces, "")
                    .let {
                        if (it.isEmpty()) "" else "_tt-$it"
                    }

                val ofile = File(dest_dir, "bk-${book}${fnpart}_id-${idstr}.$ext")

                FFMpegUtils.f将视频按照时间截取(
                    input_file = f,
                    output_file = ofile,
                    trim_start = ss.toLong(),
                    trim_duration = tsecs.toLong(),
                )
                file_id += 1
            }

            dt

        }


    assert(mdif.isNotEmpty())
}


fun f_gen_HP6_JimDale() {
    /*
只需要将文件重新命名即可。不需要格外处理。



     */

    val ddir =
        File("/mnt/p/zqd_data/HomeShareEnglish/EnglishClassicalReadings/HarryPotter/Harry Potter Read by Jim Dale/HP6/")

    val mdif: List<DurPojo> = ddir
        .walk()
        .filter { it.isFile && it.name.endsWith(".mp3") }
        .filter { it.length() < size_1MB * 100 }
        .filter { ".Parts." !in it.name }
        .toList()

//        .listFiles { f, fname -> fname.endsWith(".mp3") }
        .sortedBy { it.absolutePath }
        .mapIndexed { fidx, f ->
            DurPojo(
                v_dur = 0.0, id_str = fidx.toString(),
                durinfo = null, file = f
            )

        }


    println(mdif.map { it.file }.printLines())


    val dstdir = File(ddir, "out").makedirsIfNotExist()

    mdif.take(Int.MAX_VALUE)
        .forEachIndexed { idx, dp ->
            val idxstr = "%03d".format(idx + 1)

            fun fname_part(f: File): String {
                return f.nameWithoutExtension.drop(3)
            }

            val fnpart = (fname_part(dp.file) ?: "")
                .replace("_", "-")
                .replace(reg_spaces, " ")
                .let {
                    if (it.isEmpty()) "" else "_tt-$it"
                }

            val dstfile = File(dstdir, "bk-HP6JimDale_id-${idxstr}${fnpart}.mp3")
            dstfile.deleteIgnoreError()

            FileUtils.copyFile(dp.file, dstfile)

        }


}


fun f_gen_类似小王子mp3文件生成v1(bk: IDkSingleBookBuilder, files: List<File>) {
    /*
    需要将小章节的mp3进行适当的合并。每个章节比较短。

     */


    val mins05 = 60.0 * 5

    val dstdir = bk.dest_dir_take_if_empty ?: return

    val mdif: List<DurPojo> = files
        .mapIndexed { fidx, f ->
            val durinfo = FFMpegUtils.ffprobe_stream_duration_info(f, get_res = false)[0]
            println(durinfo)
            DurPojo(
                v_dur = durinfo.duration,
                id_str = fidx.toString(),
                durinfo = durinfo,
                file = f
            )

        }

    val info = """
max:${mdif.maxOf { it.v_dur.toInt() }}
min:${mdif.minOf { it.v_dur.toInt() }}
avg:${(mdif.sumOf { it.v_dur } / mdif.size).toInt()}
big:${mdif.map { it.v_dur.toInt() }.sortedBy { -it }.filter { it > mins05 * 0.7 }}
        
    """.trimIndent()

    println(info)
    /*
max:553
min:41
avg:225
big:[553.753857, 536.276286, 473.771286]
     */

    val mdgs = f_acc_group(mdif, t = mins05)

    mdgs.forEachIndexed { idx, vss ->

        val idxstr = "%04d".format(idx + 1)

        val files = vss.map {
            val it = it as DurPojo
            it.file
        }

        val ext = files[0].extension
        val dstfile = File(dstdir, "bk-${bk.book_title}_id-${idxstr}.$ext")
        dstfile.deleteIgnoreError()

        FFMpegUtils.f_concat简单合并多个参数格式完全一致的m4a文件(
            input_files = files,
            output_file = dstfile
        )

        log2_info("n:${vss.size} sum:${vss.sumOf { it.v_dur }} file:${dstfile.name}")

    }


}


data class FileSeg(val f: File, val start_sec: Long, val end_sec: Long)


fun f_split_single_mp4(
    src: File,
    dstdir: File,
    book: String,
    part_secs: Int,
) {

    val duration = FFMpegUtils.ffprobe_stream_duration_info(
        inputfile = src,
        get_res = true
    )[0].duration.toInt()

    assert(duration > 0 && part_secs > 10)

    var start = 0
    var idx = 0
    while (true) {

        log2_info("step79309 start gen file $idx dur:$duration n:${duration / part_secs} book:$book dstdir:$dstdir")

        if (start >= duration) {
            break
        }

        val len = when {
            (duration - start) < part_secs * 1.5 -> duration - start
            else -> part_secs
        }

        val ofname = "bk-${book}_id-${(idx + 1).padZeroStr()}.mp4"
        val ofile = File(dstdir, ofname)

        if (ofile.exists().not()) {
            FFMpegUtils.f将视频按照时间截取(
                input_file = src,
                output_file = ofile,
                trim_start = start.toLong(),
                trim_duration = len.toLong()
            ) ?: AT3.fail(ofname)

            if (_auto_gen_m4afiles) {
                val ofile_m4a = File(ofile.parentFile, ofile.nameWithoutExtension + ".m4a")
                FFMpegUtils.f_mp4_gen_m4afile(inputfile = ofile, ofile_m4a)
            }

        }

        start += len
        idx += 1
    }

    log2_info("step75018 split ok. $src")


}

fun fa_gen_2025OxfordBookworms() {
    /*
    每一个stage都是单独产生的
     */

    val SpanA = 60 * 10 //secs

    val ddir = File("/mnt/p/zqd_data/HomeShareEnglish/Oxford-Bookworms/")

    val sdirs: List<File> = ddir.listFiles { f, fname -> fname.startsWith("2025") }
        .sorted()
        .toList()

    sdirs.forEach { sdir ->

        val BKN = sdir.name.last()
        val ndirname = "OxfordBookworms-S$BKN-podcast"

        val ndir = File(sdir.parentFile, ndirname).makedirsIfNotExist()
            .takeIf { it.listFiles().isEmpty() } ?: return@forEach

        val durs: List<FileSeg> = sdir.listFiles { f, fname -> fname.endsWith(".mp4") }
            .sorted()
            .take(333)
            .flatMap { file ->

                val d = FFMpegUtils.ffprobe_stream_duration_info(file)
                    .map { it.duration }.max().toLong()
                assert(d >= 100) { "err29160 $file" }
                println("d:$d file:$file")

                when {
                    d >= SpanA * 1.2 -> {
                        val n = (d / SpanA).coerceAtLeast(2)
                        val step = d / n
                        assert(step > 20) { "err21482" }
                        (0 until d).chunked(step.toInt())
                            .let { secsList: List<List<Long>> ->
                                if (secsList.last().size < SpanA * 0.3) {
                                    secsList.dropLast(2) + (secsList.takeLast(2).flatten()).wrapAsList()
                                } else {
                                    secsList
                                }
                            }
                            .map { ls: List<Long> ->
                                FileSeg(
                                    f = file,
                                    start_sec = ls.first(),
                                    end_sec = ls.last() + 1 + 3,//+3可以让片段之间有重复的效果。
                                )
                            }
                    }

                    d < SpanA * 1.2 -> {
                        FileSeg(f = file, start_sec = 0, end_sec = d).wrapAsList()

                    }

                    else -> AT3.never()

                }


            }

        durs.forEachIndexed { idx, dur ->
            println("idx:$idx file:${dur.f}")
            //首先截取
            tmp_multiple_files(ext = "mp4,m4a", n = 2).delete_finally { (tfa, tfb) ->

                val stt = dur.f.name.take(44)
                val tfile = File(
                    ndir,
                    "bk-OxfordBookworms-S${BKN}_id-${(idx + 1).pad3ZeroStr}_tt-$stt.m4a"
                )
                if (tfile.exists()) {
                    return@delete_finally
                }

                FFMpegUtils.f将视频按照时间截取(
                    input_file = dur.f, output_file = tfa,
                    trim_start = dur.start_sec, trim_duration = (dur.end_sec - dur.start_sec)
                )

                FFMpegUtils.f_mp4_gen_m4afile(inputfile = tfa, outputfile = tfb)

                FileUtils.copyFile(tfb, tfile)

                do_nothing()

            }

        }


        do_nothing()

    }


}


fun f_gen_20251016_AnneOfGreenGables() {

    val book = "AnneOfGreenGables"
    val vkey = "KlW4"
    val datadir = File("/mnt/w_hot/_DISC_H_BAK/100G_English_Download/audiobooks/Anne of Green Gables/")

    val src = datadir.listFiles { f ->
        f.name.contains(vkey)
                && f.name.startsWith("podcast_files").not()
    }[0]
        .walk().toList()
        .first { it.extension == ext_mp4 }

    val dstdir = File(datadir, "podcast_files_$vkey")
    if (dstdir.listFiles().isNotEmpty()) return
    f_split_single_mp4(src = src, dstdir = dstdir, book = "${book}-$vkey", part_secs = 60 * 5)


}


interface IDkSingleBookBuilder {
    val book: String
    val vkey: String get() = ""

    val book_title get() = "$book-$vkey"

    val book_tts_title: String?

    fun fetch_tts_title(tt: String?): String {
        return when {
            tt == null -> {
                val n = book.hashCode().absoluteValue % 100
                "X $n"
            }

            tt.isEmpty() -> book
            else -> tt
        }

    }

    /*
    可以用-1 表示 Int.Max_Value
     */
    val max_n_exclusive: Int get() = Int.MAX_VALUE

    val max_n_exclusive_used: Int get() = if (max_n_exclusive == -1) Int.MAX_VALUE else max_n_exclusive

    val min_n: Int get() = 1

    val span_secs get() = Duration.ofMinutes(5).toSeconds()

    val media_files_dir: File get() = File(disc_p_audiobooks, "${Ctt_podcast_files}_${book_title}")

    val dest_dir_take_if_empty: File?
        get() {
            return media_files_dir
                .makedirsIfNotExist()
                .takeIf { it.listFiles().isEmpty() }
        }

    /*
    如果文件已经生成完毕 则重复调用不会重新生成文件。
    如果清空目录 则数据会重新生成
     */
    fun generate_files() {
        log_warn("step87484 unimplemented $book_title")
    }

    val list_media_files_recursively get() = false

    fun list_media_files(): List<File> {
        /*
        这里 listFiles函数有个大坑。 不要使用两个参数的函数。
        list{f,fname->} 这种调用形式，f是父目录！！！fuck！！这是非常容易产生误解的接口。
         */
        val allow_exts = listOf("mp3", "m4a", "mp4")

        val files: List<File> = this.media_files_dir
            .also {
                assert(it.isDirectory && it.exists()) { "err85621 $it" }
            }
            .let { pdir ->
                fun fp(f: File) = f.extension.lowercase() in allow_exts
                when {
                    !list_media_files_recursively ->
                        pdir.listFiles { f -> fp(f) }.toList()

                    else -> pdir.walk().filter { f -> fp(f) }.toList()

                }
            }
            .sortedBy { it.name }
            .toList()
        assert(files.isNotEmpty())
        { "err57397 ${media_files_dir}" }
        return files

    }

    fun with_min_max(min: Int = 1, max: Int): IDkSingleBookBuilder {
        class Derived(b: IDkSingleBookBuilder) : IDkSingleBookBuilder by b {
            override val max_n_exclusive: Int = max
            override val min_n: Int = min
        }
        return Derived(this)
    }

    fun with_max61(min: Int = 1, max: Int = 61) = this.with_min_max(min = min, max = max)

    companion object {
        val disc_p_audiobooks by lazy {
            path_audiobooks_dir_q_audiobooks
//            File("/mnt/p/zqd_data/HomeShareEnglish/audiobooks2025/")
        }


        val _englishClassicalReadings = "/mnt/q/zqd_data/HomeShareEnglish/EnglishClassicalReadings"


        val dkbm_music2025 by lazy {
            /*
            需要将资源文件都转换为 m4a 文件
                将当前目录的所有mp3文件都转换为 m4a文件?
             */

            object : IDkSingleBookBuilder {
                override val book: String = "music2025"
                override val vkey: String = "a"
                override val book_tts_title: String = "music 2025"
                override val list_media_files_recursively: Boolean
                    get() = true

                override fun generate_files() {
                    super.generate_files()
                }
            }

        }

        val dkbm_TheLittlePrince by lazy {

            object : IDkSingleBookBuilder {
                override val book: String = "TheLittlePrince"
                override val vkey: String = "a"
                override val book_tts_title: String = "The Little prince"

                override fun generate_files() {
                    val ddir =
                        File("$path_mnt_q/zqd_data/HomeShareEnglish/the-little-prince/Audio.Book.-.The.Little.Prince/MP3/")
                            .assure_dir_exists()
                    val files = ddir.listFiles { f -> f.name.endsWith(".mp3") }
                        .sortedBy { it.name }
                    f_gen_类似小王子mp3文件生成v1(this, files = files)
                }

            }

        }

        val dkbm_Eng_AChristmasCarol by lazy {

            object : IDkSingleBookBuilder {
                override val book: String = "OxfordAChristmasCarol"
                override val vkey: String = "ms9s"
                override val book_tts_title: String = "oxford bookworms a christmas carol"
                override fun generate_files() {
                    f_genbook_split_from_single_mp4(book, vkey, media_files_dir)
                }

            }

        }

        val dkbm_Eng_ATaleOfTwoCities by lazy {


            object : IDkSingleBookBuilder {
                override val book: String = "OxfordATaleOfTwoCities"
                override val vkey: String = "a"
                override val book_tts_title: String = "oxford bookworms a tale of two cities"
                override fun generate_files() {

                    f_genbook_split_from_single_mp4(book, vkey, media_files_dir)


                }

            }

        }


        val dkbm_Eng_CHARLOTTESWEB by lazy {

            object : IDkSingleBookBuilder {
                override val book: String = "CHARLOTTES-WEB"
                override val vkey: String = "pQJc"
                override val book_tts_title: String = "CHARLOTTE'S WEB"

                override fun generate_files() {
                    f_genbook_split_from_single_mp4(this.book, this.vkey, media_files_dir)

                }

            }

        }


        val dkbm_Eng_AnneOfGreenGables by lazy {
            object : IDkSingleBookBuilder {
                override val book: String = "AnneOfGreenGables"
                override val vkey: String = "KlW4"
                override val book_tts_title: String = "Anne of green gables"


                override fun generate_files() {

                    f_genbook_split_from_single_mp4(book, vkey, media_files_dir)

                }

            }

        }

        val dkbm_诡秘之主_AVZE by lazy {
            f_genbook_single_mp4_book_simple_a(book = "诡秘之主", vkey = "AVZE", max_n = 0, tts_title = "")
        }
        val dkbm_多情剑客无情剑 by lazy {
            f_genbook_single_mp4_book_simple_a(book = "多情剑客无情剑", vkey = "ghKq", max_n = 0, tts_title = "")
        }
        val dkbm_术师手册 by lazy {
            f_genbook_single_mp4_book_simple_a(book = "术师手册", vkey = "QccA", max_n = 0, tts_title = "")
        }

        val dkbm_边城_Z7Sv by lazy {
            f_genbook_single_mp4_book_simple_a(book = "边城", vkey = "Z7Sv", max_n = 0, tts_title = "")
        }

        val dkbm_边城_RKa2 by lazy {
            f_genbook_single_mp4_book_simple_a(book = "边城", vkey = "RKa2", max_n = 0, tts_title = "")
        }

        val dkbm_qe钱儿学诗词 by lazy {
            val from_dir = "/mnt/p/zqd_data/ARESOURCELIB/202501小学语文音频/钱儿-学诗词/".toFile()
            f_genbook_book_simple_copy(from_dir, tts_title = "")
        }


        val dkbm_hl红楼诗词_凯叔念诵 by lazy {
            val from_dir = "/mnt/p/zqd_data/ARESOURCELIB/202501小学语文音频/凯叔红楼梦/红楼诗词-凯叔念诵/".toFile()
            f_genbook_book_simple_copy(from_dir, tts_title = "")
        }

        val dkbm_hl凯叔红楼梦_妈妈纯享版 by lazy {
            val from_dir = "/mnt/p/zqd_data/ARESOURCELIB/202501小学语文音频/凯叔红楼梦/凯叔-红楼梦-纯享版/".toFile()
            f_genbook_book_simple_copy(from_dir, tts_title = "")
        }


        val dkbm_Eng_LemonySnicket by lazy {
            /*
            原始材料本身就是分章节的。只是某些章节可能较长，需要适当划分。

            /mnt/p/zqd_data/HomeShareEnglish/audiobooks2025/LemonySnicket

            一共是book 10 非常长。

            book1 book2 1-69

             */

            val book = "LemonySnicket"
            val vkey = ""
            val book_tts = book
            val max_n: Int = 69

            val fromdir =
                "/mnt/p/zqd_data/HomeShareEnglish/EnglishClassicalReadings/LemonySnicket/LemonySnicket_audio/".toFile()
            val from_files = fromdir.listFiles { it.extension == ext_mp4 }.toList()

            object : IDkSingleBookBuilder {
                override val book: String = book
                override val vkey: String = vkey
                override val book_tts_title: String?
                    get() = book_tts
                override val max_n_exclusive = max_n
                override fun generate_files() {

                    f_genbook_split_mp3_类似HP6的结构(
                        object : IHandlePara {
                            override val input_files: List<File>
                                get() = from_files
                        }, this
                    )
                }
            }


        }


        val dkbm_刘瑜_民主的细节 by lazy {
            /*
            原始材料本身就是分章节的。只是某些章节可能较长，需要适当划分。
             */
            val book = "民主的细节"
            val vkey = "B站全55集"
            val book_tts = book
            val max_n: Int = Int.MAX_VALUE

            object : IDkSingleBookBuilder {
                override val book: String = book
                override val vkey: String = vkey
                override val book_tts_title: String?
                    get() = book_tts
                override val max_n_exclusive = max_n
                override fun generate_files() {
                    val from_dir = File(path_audiobooks_dir_q_audiobooks, book)
                    val from_files = f_list_files_in_vkey_dir(from_dir, ext_mp4, this)

                    f_genbook_split_mp3_类似HP6的结构(
                        object : IHandlePara {
                            override val input_files: List<File>
                                get() = from_files
                        }, this
                    )

                }
            }
        }

        val dkbm_刘瑜_观念的水位 by lazy {
            /*
            原始材料本身就是分章节的。只是某些章节可能较长，需要适当划分。
             */
            val book = "观念的水位"
            val vkey = "B站"
            val book_tts = book
            val max_n: Int = Int.MAX_VALUE

            object : IDkSingleBookBuilder {
                override val book: String = book
                override val vkey: String = vkey
                override val book_tts_title: String?
                    get() = book_tts
                override val max_n_exclusive = max_n
                override fun generate_files() {

                    val from_dir = File(path_audiobooks_dir_q_audiobooks, book)

                    val from_files = f_list_files_in_vkey_dir(from_dir, ext_mp4, this)

                    f_genbook_split_mp3_类似HP6的结构(
                        object : IHandlePara {
                            override val input_files: List<File>
                                get() = from_files
                        }, this
                    )

                }
            }
        }


//

//        /mnt/p/zqd_data/HomeShareEnglish/audiobooks2025/202510/[NA]-有声书《多情剑客无情剑》 小李飞刀 001.[wYOghKqPLoA].mp4

        val Ctt_podcast_files = "podcast_files"


        val dkbm_EngNCE_S1 by lazy {
            f_NCE2025(book = "NCE-S1", vkey = "nBXS")
        }


        val dkbm_EngNCE_S2 by lazy {
            /*
            大概15episodes
             */
            f_NCE2025(book = "NCE-S2", vkey = "kptJ")

        }

        val dkbm_EngNCE_S3 by lazy {
            /*
            大概40个 episodes
             */
            f_NCE2025(book = "NCE-S3", vkey = "EK64")

        }

        val dkbm_EngNCE_S3_kyks by lazy {
            f_NCE2025(book = "NCE-S3", vkey = "kyks")

        }

        val dkbm_EngNCE_S4 by lazy {
            /*
            15个episode
             */
            f_NCE2025(book = "NCE-S4", vkey = "7gxc")

        }

        val dkbm_BedLight_ by lazy {
            /*
            直接拷贝文件就可以了
             */
            object : IDkSingleBookBuilder {
                override val book: String = "FamilyAlbumUSA"
                override val vkey: String = "cXzY"
                override val book_tts_title: String?
                    get() = TODO("Not yet implemented")

                override fun generate_files() {
                    val from_dir = "/mnt/p/zqd_data/HomeShareEnglish/EnglishTextBooks/01.FamilyAlbumUSA/".toFile()
                    val from_ext: String? = ext_mp4
                    val destdir = dest_dir_take_if_empty ?: return

                    f_simple_copy_files(this, from_dir, from_ext, destdir)

                }

            }
        }

        val dkbm_Eng_FamilyAlbumUSA by lazy {
            /*
            直接拷贝文件就可以了
             */
            object : IDkSingleBookBuilder {
                override val book: String = "FamilyAlbumUSA"
                override val vkey: String = "cXzY"
                override val book_tts_title: String?
                    get() = "family album USA "

                override fun generate_files() {

                    val wdir = "/mnt/p/zqd_data/HomeShareEnglish/EnglishTextBooks/01.FamilyAlbumUSA/".toFile()

                    val destdir = dest_dir_take_if_empty ?: return

                    wdir.listFiles { f -> f.name.contains(vkey) }[0]
                        .listFiles { f -> f.extension == ext_mp4 }
                        .sortedBy { it.name }
                        .forEachIndexed { idx, f ->
                            val tfname = "bk-${book_title}_id-${(idx + 1).pad3ZeroStr}.mp4"
                            FileUtils.copyFile(f, File(destdir, tfname))
                            log2_info("copy file $f")
                        }

                }

            }
        }

        val dkbm_English_SongDu by lazy {
            object : IDkSingleBookBuilder {
                override val book: String = "SongDu"

                override val vkey: String = "a"//"EK64"
                override val book_tts_title: String?
                    get() = "英语诵读文选"

                override fun generate_files() {
                    /*
                            对很短的视频进行join即可。
                             */
                    val destdir = dest_dir_take_if_empty ?: return

                    val wdir = "/mnt/p/zqd_data/HomeShareEnglish/EnglishTextBooks/01.SongDu/".toFile()

                    val efiles = wdir.walk()
                        .toList()
                        .filter { it.extension == ext_mp3 }
                        .filter { !it.name.contains(".Parts.") }
                        .sortedBy { it.absolutePath }

                    f_simple_join(efiles, destdir, book_title, tf_ext = "mp3")

                }

            }
        }

        val dkbm_English背诵为王 by lazy {
            object : IDkSingleBookBuilder {
                override val book: String = "背诵为王"

                override val vkey: String = "a"
                override val book_tts_title: String?
                    get() = "背诵为王"

                override fun generate_files() {
                    /*
                            对很短的视频进行join即可。
                             */
                    val destdir = dest_dir_take_if_empty ?: return

                    val wdir = "/mnt/p/zqd_data/HomeShareEnglish/EnglishTextBooks/背诵为王mp3加文本全四册/".toFile()

                    val efiles = wdir.walk()
                        .toList()
                        .filter { it.extension == ext_mp3 }
                        .filter { !it.name.contains(".Parts.") }
                        .sortedBy { it.absolutePath }

                    f_simple_join(efiles, destdir, book_title, tf_ext = "mp3")

                }

            }
        }
    }
}

private fun f_list_files_in_vkey_dir(
    from_dir: File,
    file_ext: String,
    ib: IDkSingleBookBuilder,
): List<File> {
    val pdir =
        if (ib.vkey.isEmpty() || ib.vkey == "a") from_dir else from_dir.listFiles { f ->
            f.name.contains(
                ib.vkey
            )
        }[0]
    val files = pdir.listFiles { f -> f.extension == file_ext }

    val mfiles = files.sortedBy { it.name }
    return mfiles
}

fun f_genbook_book_simple_copy(
    from_dir: File,
    tts_title: String? = null,
    book: String? = null,
    from_ext: String? = null,
): IDkSingleBookBuilder {
    return object : IDkSingleBookBuilder {
        /*
直接拷贝文件就可以了
 */
        override val book: String = book ?: from_dir.name
        override val vkey: String = ""
        override val book_tts_title: String?
            get() = super.fetch_tts_title(tts_title)

        override fun generate_files() {
            val destdir = dest_dir_take_if_empty ?: return
            f_simple_copy_files(this, from_dir, from_ext, destdir)
        }

    }
}

private fun f_simple_copy_files(
    ib: IDkSingleBookBuilder,
    from_dir: File,
    from_ext: String?,
    destdir: File,
) {
    val pdir = when {
        ib.vkey.isEmpty() || ib.vkey == "a" -> from_dir
        else -> from_dir.listFiles { f -> f.name.contains(ib.vkey) }[0]
    }
    val files = pdir.walk().toList()
        .filter { f -> if (from_ext == null) true else f.extension == from_ext }
        .sortedBy { it.absolutePath }

    files.forEachIndexed { idx, f ->
        val oftitle = f.nameWithoutExtension.to_normalize_fname_规范化文件名称中的字符2025()
            .replace("_", "-")
            .take(30)
        val tfname = "bk-${ib.book_title}_id-${(idx + 1).pad3ZeroStr}_tt-${oftitle}.${f.extension}"
        FileUtils.copyFile(f, File(destdir, tfname))
        log2_info("copy file $f")
    }
}

private fun f_genbook_single_mp4_book_simple_a(
    book: String,
    vkey: String,
    tts_title: String? = null,
    max_n: Int = Int.MAX_VALUE,
): IDkSingleBookBuilder {
    return object : IDkSingleBookBuilder {
        override val book: String = book
        override val vkey: String = vkey
        override val book_tts_title: String?
            get() = super.fetch_tts_title(tts_title)
        override val max_n_exclusive = if (max_n == 0) Int.MAX_VALUE else max_n
        override fun generate_files() {
            f_genbook_split_from_single_mp4(book, vkey, media_files_dir)
        }
    }
}

private fun f_NCE2025(book: String, vkey: String): IDkSingleBookBuilder {
    return object : IDkSingleBookBuilder {
        override val book: String = book//"NCE-S3"
        override val vkey: String = vkey//"EK64"
        override val book_tts_title: String?
            get() = "new concept english ${book.last()}"

        override fun generate_files() {
            /*
                    对很短的视频进行join即可。
                     */

            val booktitle = book_title// "$book-$vkey"

            val destdir = dest_dir_take_if_empty ?: return

            val wdir = ncedir

            val pdir = wdir
                .listFiles {
                    it.isDirectory
                            && !it.name.startsWith("_")
                            && !it.name.startsWith(IDkSingleBookBuilder.Companion.Ctt_podcast_files)
                            && it.name.contains(vkey)
                }
                .first()

            val from_files: List<File> = pdir
                .listFiles { it.extension == ext_mp4 }
                .sortedBy { it.name }
                .toList()

            f_simple_join(from_files, destdir, booktitle, tf_ext = ext_mp4)

        }

    }
}

class CFileDuration(val f: File, val duration: Long)


private fun f_simple_join(
    files: List<File>,
    destdir: File,
    booktitle: String,
    tf_ext: String,
    T: Long = 60L * 5,
) {

    /*
                    每个资料时间都很短 需要进行适当拼接join即可。

                    目标是 T=10 分钟一个。
                    T * (0.8即可足够。

                    如果是mp4文件 还会生成同名的m4a文件

     */
    assert(files.isNotEmpty()) { "err40475" }

//    val T = 60L * 10

    if (destdir.listFiles().isNotEmpty()) {
        return
    }

    fun f_accdur(fs: List<CFileDuration>, T: Long): Int {
        var acc = 0L
        fs.forEachIndexed { i, it ->
            acc += it.duration
            if (acc >= T * 0.8) {
                return i + 1
            }
        }
        return fs.size
    }


    val fitems: List<CFileDuration> = files.map { f ->
        CFileDuration(
            f = f,
            duration = FFMpegUtils.ffprobe_stream_duration_info(
                inputfile = f,
                get_res = false
            )[0].duration.toLong()
        )
    }

    fun f_group(items: List<CFileDuration>, T: Long = 60 * 5): List<List<CFileDuration>> {
        val n = f_accdur(items, T)
        return when {
            items.isEmpty() -> listOf()
            n == items.size -> items.wrapAsList()
            else -> {
                assert(n > 0 && n < items.size)
                items.take(n).wrapAsList() + f_group(items.drop(n), T = T)
            }
        }

    }

    val grps = f_group(fitems, T = T)

    grps.forEachIndexed { idx, its ->

        val fname = "bk-${booktitle}_id-${(idx + 1).pad3ZeroStr}.$tf_ext"
        val ofile = File(destdir, fname)

        FFMpegUtils.f_concat简单合并多个参数格式完全一致的m4a文件(
            input_files = its.map { it.f },
            output_file = ofile,
            logeb = app_loggerOLD.atInfo()
        )

        if (tf_ext == ext_mp4 && _auto_gen_m4afiles) {
            FFMpegUtils.f_mp4_gen_m4afile(
                inputfile = ofile,
                outputfile = File(ofile.parentFile, ofile.nameWithoutExtension + ".m4a")
            )
        }


    }
}

fun f_genbook_split_from_single_mp4(book: String, vkey: String, destdir: File) {

    val bookdir = File(IDkSingleBookBuilder.disc_p_audiobooks, book)
        .assure_dir_exists()

    log2_debug("step53515 $bookdir")

    val src = bookdir.listFiles { f ->
        f.name.contains(vkey)
                && f.name.startsWith("podcast_files").not()
    }.getOrNull(0)?.let {
        it.walk().toList()
            .first { it.extension == ext_mp4 }
    } ?: AT3.fail("err91216 $bookdir")

    val dstdir = destdir
        .makedirsIfNotExist()
        .takeIf { it.listFiles().isEmpty() } ?: return

    f_split_single_mp4(src = src, dstdir = dstdir, book = "$book-$vkey", part_secs = 60 * 5)
}


val dkbm_HP1JimDale by lazy {

    object : IDkSingleBookBuilder {
        override val book: String = "HP1JimDale"
        override val vkey: String = ""
        override val book_tts_title: String = "Harry Potter and the Sorcerers Stone"
        override fun generate_files() {

            val ddir = "${_englishClassicalReadings}/HarryPotter/Harry Potter Read by Jim Dale/HP1/".toFile()
                .assure_dir_exists()

            val files = ddir.walk().toList()
                .filter { f -> f.name.endsWith(".mp3") }
                .sortedBy { it.absolutePath }

            f_gen_类似小王子mp3文件生成v1(this, files = files)

        }
    }

}

val dkbm_HP6JimDale by lazy {

    val book: String = "HP6JimDale"

    val from_dir = "${_englishClassicalReadings}/HarryPotter/Harry Potter Read by Jim Dale/HP6/".toFile()
        .assure_dir_exists()

    val book_tts_title: String = "Harry Potter and the half blood prince"

    f_genbook_book_simple_copy(from_dir, tts_title = book_tts_title, book = book, from_ext = ext_mp3)


}


private val _auto_gen_m4afiles = false


fun main() {
    AT3.assure_assert_enabled_jvm()

    dkbm_Eng_CHARLOTTESWEB.generate_files()
    dkbm_Eng_AnneOfGreenGables.generate_files()

    dkbm_EngNCE_S1.generate_files()
    dkbm_EngNCE_S2.generate_files()
    dkbm_EngNCE_S3.generate_files()
    dkbm_EngNCE_S3_kyks.generate_files()
    dkbm_EngNCE_S4.generate_files()

    //泛听材料
    dkbm_Eng_FamilyAlbumUSA.generate_files()
    dkbm_English_SongDu.generate_files()
    dkbm_English背诵为王.generate_files()

    IDkSingleBookBuilder.run {
        listOf(
            dkbm_TheLittlePrince,
            dkbm_诡秘之主_AVZE,
            dkbm_多情剑客无情剑,
            dkbm_术师手册,
            dkbm_qe钱儿学诗词,
            dkbm_hl红楼诗词_凯叔念诵,
            dkbm_hl凯叔红楼梦_妈妈纯享版,
            dkbm_Eng_AChristmasCarol,
            dkbm_Eng_ATaleOfTwoCities,
            dkbm_刘瑜_民主的细节,
            dkbm_刘瑜_观念的水位,
            dkbm_Eng_LemonySnicket,
            dkbm_边城_Z7Sv,
            dkbm_边城_RKa2,
            dkbm_HP1JimDale,
            dkbm_HP6JimDale,
        ).forEach { it.generate_files() }
    }


    println("all end ok")

    return


    val fa = "/media/f/UDIKIB/etc/Audio.Book.-.The.Little.Prince/podcast_files/bk-TheLittlePrince_id-0001.mp3"
    val jpg = "/media/f/UDIKIB/etc/p95test.png"

    val output = "/media/f/UDIKIB/etc/p95test.mp4"


}

fun gen_music_file(sbb: IDkSingleBookBuilder, size: Int, prefix: String): List<IBkItem> {
    /*

响度处理
统一为m4a格式

     */
    val files = sbb.list_media_files()
    assert(size > 0 && size < files.size) { "err42537" }

    return files.shuffled()
        .take(size)
        .map { file ->

            val tmpfa = tmp_file(ext = ext_m4a, prefix = prefix)
            FFMpegUtils.f_loudnorm_音频响度规范化(
                input_file = file,
                output_file = tmpfa,
            ) ?: AT3.fail("err79513")

            log2_debug("step96621 music file $tmpfa")

            object : IBkItem {
                override val original_file: File
                    get() = file
                override val file: File
                    get() = tmpfa
                override val bkgroup_title: String
                    get() = sbb.book_title
                override val isMusic: Boolean
                    get() = true

            }
        }
}

val ncedir = "/mnt/p/zqd_data/HomeShareEnglish/EnglishTextBooks/01.NCE/".toFile()


/*


Bookworms 50个
HP6 50个



新概念

Family Album USA

/mnt/p/zqd_data/HomeShareEnglish/EnglishTextBooks/01.FamilyAlbumUSA/ct-2024-12-26_r-10002965_ok-yes_tt-[00]-Family-Album-U-S-A--走遍美国_ytbip-PL9HYJmV5PkwfJQqcXzYcAFnp6OT-gcbWi
这个列表 所有视频都是13分钟。就正常使用 不用再改了。


诵读文选


 Les Misérables| English Audiobook | Learning English Through Story| English Novel
https://www.youtube.com/watch?v=eTNQdTNTAIo




 */