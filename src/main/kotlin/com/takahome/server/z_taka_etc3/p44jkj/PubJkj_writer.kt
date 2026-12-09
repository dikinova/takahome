@file:Suppress(
    "SpellCheckingInspection", "FunctionName", "IntroduceWhenSubject", "LocalVariableName",
    "ReplaceSubstringWithTake"
)

package com.takahome.server.z_taka_etc3.p44jkj

import com.dkn.common.acommon.printLines
import com.dkn.dkmp.ytb.Cat_ALL
import com.dkn.jvm.bcommon.*
import com.dkn.jvm.bcommon.file.DkFileUtils
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.delete_directory_quietyly
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.old.Md5Base32Example
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.ccommon.padZeroStr
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.download.VFileItem
import com.dkn.jvm.ytbtool.parse_yid_from_filename_by_最后一个正则匹配区域
import com.dkn.z_taka_etc.TTSLib
import com.dkn.z_taka_etc.p42etc.book.IBkItem
import com.dkn.z_taka_etc.p42etc.book.IDkBkgroupMedia
import com.dkn.z_taka_etc.p42etc.book.MediaLang
import com.dkn.z_taka_etc.p42etc.book.gen_music_file
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.jcommon.ffmpeg.ext_m4a
import com.takahome.server.p33download.appCtx
import com.takahome.server.z_taka_etc3.etc._appOLD
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.apache.commons.io.FileUtils
import java.io.File
import java.time.Duration
import java.time.Month
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.CoroutineContext
import kotlin.math.absoluteValue

class CatItem(val cat: String, val vfi: VFileItem) {

}

@Suppress("IfThenToElvis")
fun fwrite_jkj(ffm: Map<String, List<VFileItem>>, para: IJKJWritePara) {

    val jkj_tdir = para.jkj_tdir
    val today_title = para.today_title

    val dir_first_level = para.media_para.dir_first_level
    val second_key = para.jkj_first_key
    val mediaid = para.media_para.media_id

    fun f_dirb(cat: String): String {
        val cm = para.media_para.cats_meta
        val cati = cm.keys.toList().indexOf(cat).takeIf { it >= 0 }
        val catistr = cati?.let { "g${it + 1}_" } ?: ""
        val dirb = "${today_title}_${second_key}_$catistr${cat}"
        return dirb
    }

    val yri_mp4_map = appCtx.repo_service22.core_mp4s.associateBy { it.file }


    var report_file: File
    L最开始就写入报告文件@ run {
        //放在最开始 无论后续是否成功 这个文件都会创建。基本上不会有任何例外。
        report_file = IJKJWritePara.f_V11_video_report_file(
            para.jkj_tdir,
            dir_first_level, day_str = today_title,
            media_id = para.media_para.media_id,
        )
        val report = para.report_content ?: ""
        report_file.writeText(report)
    }

    L生成新的视频文件@ run {

        data class IFItem(val fromSFI: SimpleFileItemJava, val tfile: File)

        val new_mp4files: MutableList<IFItem> = mutableListOf()
        val audio_ = "audio"

        val vfis: List<Pair<String, VFileItem>> = ffm.entries
            .flatMap { (cat, vfis) -> vfis.map { vfi -> cat to vfi } }
            .sortedBy { it.second.tmp_jkj_fname }
//            .shuffled()

        val vfis_yvid_map: Map<String, VFileItem> = vfis.map { it.second }.associateBy { it.ytbid }

        fun find_tfile_item(f: File): IFItem? {
            synchronized(new_mp4files) {
                return new_mp4files.find { it.fromSFI.file == f }
            }
        }

        fun tfile_item_add(fi: IFItem) {
            synchronized(new_mp4files) {
                new_mp4files.add(fi)
            }
        }

        fun handle_single(th_idx: Int, cat: String, vfi: VFileItem) {

            logOLD.info("step50757 start handle file ${th_idx} [${vfi.tmp_idx}/${vfis.size}]. cat:$cat yvid:${vfi.ytbid} from:${vfi.sfile.file} ")

            fun f_cal_tfile(fname: String, cat: String): File {
                val dira = dir_first_level
                val dirb = f_dirb(cat)// "${today_title}_${second_key}_${cat}"
                //名称前面的随机字符 将使文件名称的排序变得随机化。在手机app等中更好使用。
                val destpath = "$dira/$dirb/${fname}"

                val tfile = File(jkj_tdir, destpath)
                tfile.parentFile.mkdirs()
                if (tfile.exists()) {
                    tfile.deleteIgnoreError()
                }
                return tfile
            }

            val fit: IFItem?

            // all分类中会完全重复一边。可以直接使用用过的。
            val oldtfile = find_tfile_item(vfi.sfile.file)?.tfile
            if (oldtfile != null) {
                val tfile = f_cal_tfile(vfi.tmp_jkj_fname!!, cat)
                fit = IFItem(
                    fromSFI = vfi.sfile,
                    tfile = tfile,
                )
                FileUtils.copyFile(oldtfile, tfile, false)
            } else {
                //ffmpeg命令对输入文件的扩展名并不敏感。会读取文件内容获得实际的数据格式。
                val tfile = f_cal_tfile(vfi.tmp_jkj_fname!!, cat)
                tmp_file(ext = "mp4").delete_finally { tmpf_ax ->
                    tmp_file(ext = "mp4").delete_finally { tmpf_b ->
                        tmp_file(ext = "mp4").delete_finally { tmpf_c ->
                            //先截取 再加速 这样转码效率更快一些

                            assert(vfi.tmp_jkj_dur_clip >= 1)

                            tmp_multiple_files(ext = "mp4", n = 1).delete_finally InnerDel@{ (tmpf_a) ->

                                if (false) {
                                    //将视频分辨率完全统一
                                    //性能太低 暂时关闭。99%的情况是不需要的，应该从meta中读取数据。
                                    //0.35 vm的转码性能非常低。只有0.2x左右的速度。
                                    FFMpegUtils.f_mp4_视频规范化为840分辨率_音频不变_黑色填充(
                                        inputfile = vfi.sfile.file,
                                        outputfile = tmpf_a
                                    ) ?: return@InnerDel

                                } else {
                                    //注意！！这个缺省会修改dst的mtime！！此处对于临时文件，并不需要这个效果！！
                                    //这个bug我查了几个小时的时间！！！
                                    FileUtils.copyFile(vfi.sfile.file, tmpf_a, false)
                                    sleep_milliseconds(1000)
                                }

                                //响度规范化 此时会音频编码并统一
                                FFMpegUtils.f_loudnorm_音频响度规范化(
                                    input_file = tmpf_a, tmpf_b
                                ) ?: return@InnerDel

                                //文件做变速处理
                                FFMpegUtils.f将视频的倍率增加(
                                    inputfile = tmpf_b,
                                    outputfile = tmpf_c,
                                    ratio = vfi.tmp_jkj_ratio
                                ) ?: return@InnerDel

                                FileUtils.copyFile(tmpf_c, tfile, false)
                                sleep_milliseconds(1000)

                            }

                        }
                    }

                }

                if (tfile.exists() && tfile.length() > 0) {
                    fit = IFItem(
                        fromSFI = vfi.sfile,
                        tfile = tfile,
                    )
                } else {
                    fit = null
                }
            }

            if (fit != null) {
                tfile_item_add(fit)
            }

            log2_info("step50896 end handle file [${vfi.tmp_idx}/${vfis.size}]. from:${vfi.sfile} to:${fit?.tfile}")
        }


        fun f_run_parelel() = runBlocking {
            // ai提示词  kotlin代码中 如何将foreach使用特定的线程池来并行运行

            val threads = jkj_writer_threads转码时并发线程数量
            assert(threads >= 1)

            val vfis: List<CatItem> = vfis.map { CatItem(it.first, it.second) }
            vfis.forEachIndexed { idx, it -> it.vfi.tmp_idx = idx }

            fun CatItem.th_id(): Int {
                return this.vfi.ytbid.hashCode().absoluteValue % threads
            }

            val tpool: ExecutorService = Executors.newFixedThreadPool(threads)//.asCoroutineDispatcher()
            val customDispatcher = tpool.asCoroutineDispatcher()

            suspend fun f_run(cits: List<CatItem>, cctx: CoroutineContext) {
                /*
                这里面的任务都是串行执行的。虽然cc可能是多个线程，但map函数内同时只是用到一个线程。

                 */
                (0 until cits.size).asFlow()
                    .flowOn(cctx) // 可以指定不同阶段使用不同的调度器
                    .map { idx ->
                        val cit = cits[idx]
                        log2_debug("step22641 start processing ${idx}")
                        runCatching {
                            handle_single(th_idx = idx, cat = cit.cat, vfi = cit.vfi)
                        }
                        log2_debug("step17303 end processing ${idx}")
                        idx
                    }
                    .collect { idx ->
                    }
            }

            val results = withContext(Dispatchers.IO) {
                val ajobs = vfis.groupBy { it.th_id() }
                    .entries.map { (thid, vfis) ->
                        async { f_run(vfis, customDispatcher) }
                    }

                ajobs.awaitAll()
            }

            tpool.shutdown()

        }

        f_run_parelel()

        L将新生成的视频文件生成对应的音频文件@ run {


            new_mp4files.forEach { fit ->
                val today_audio = "${today_title}_${mediaid}_$audio_"//
                val dir_cat = fit.tfile.parentFile.name
                val fname = fit.tfile.nameWithoutExtension + ".m4a"
                val destpath = "$dir_first_level/$today_audio/$dir_cat/${fname}"

                val tfile = File(jkj_tdir, destpath)
                tfile.parentFile.mkdirs()
                tfile.deleteIgnoreError()

                /*
        gen_tts_m4a_audio_file("video start, upload, january 1, 2020, number, 12 23, id, eigh B C D F , over")

today_title=20251002
upload-date 20221206
                 */

                val tmpfa = tmp_file(ext = ext_m4a)
                FFMpegUtils.f_mp4_gen_m4afile(fit.tfile, tmpfa)


                val date_n = para.today_title.takeLast(2).toInt()
                val tf_number = tfile.name.split("-")[0].toInt()
                assert(tf_number in 0..1000) { "err38748" }
                assert(yri_mp4_map.containsKey(fit.fromSFI.file)) { "err63807 ${fit.fromSFI.file}" }
                val md5base32tail: String = Md5Base32Example.f_md5_to_base32_lowercase(
                    yri_mp4_map[fit.fromSFI.file]!!.tmp_md5hash!!
                )
                    .takeLast(5)

                //  "A B C D E" 注意A字母需要转换为单词 eigh 如此才能发出重元音。
                val tts_id_str: String = md5base32tail.toList().joinToString(" ")
                val ttswords = run {
                    val update = yri_mp4_map[fit.fromSFI.file]!!.tmp_infojson!!.upload_date!!
                    val (up_year, up_m, up_day) = listOf(
                        update.substring(0, 0 + 4).toInt(),
                        update.substring(4, 4 + 2).toInt(),
                        update.substring(6, 6 + 2).toInt(),
                    )
                    val up_mon_str = Month.of(up_m).name.lowercase()
                    //number更重要 放在前面。放在后面可能被截断听不到。
                    "number, ${date_n} $tf_number, uploaded on, $up_mon_str $up_day, $up_year"
                }
                val ttsfilea = TTSLib.gen_tts_m4a_audio_file("video begin, $ttswords ")
                val ttsfileb = TTSLib.gen_tts_m4a_audio_file("video end, $ttswords ")

                //code marker
                assert(app_jkj_cfg_音频附加部分的时间长度_秒数 > 0)

                //后面的音频因为时间超过长度 大概率被截断而无法听到。所以只在前面附加音频即可。
                FFMpegUtils.f_concat简单合并多个参数格式完全一致的m4a文件(
                    input_files = listOf(ttsfilea, tmpfa, ttsfileb),
                    output_file = tfile
                )

                sleep_milliseconds(200)
                ttsfilea.deleteIgnoreError()
                tmpfa.deleteIgnoreError()

                /*
        gen_tts_m4a_audio_file("date 1th, number is 12, id is a b c d f, begin play")

                 */

//                FFMpegUtils.f_mp4_gen_m4afile(fit.tfile, tfile)

            }

            /*

            //生成 repo/20250101_video/audio/20250101_v10_audio_all.m4a
            数据来源 audio/2034_v10_all/xx.m4a

             */

            L生成_audioall_文件@ run {

                if (para.jkj_生成_audioall_文件.not()) {
                    return@run
                }

                val media_para = (para.media_para as IJkjParaV11)

                sleep_milliseconds(1000 * 3)

                val today_audio = "${today_title}_${mediaid}_$audio_"//
                val dirname_cat_all = "${today_title}_${second_key}_${Cat_ALL}"

                val dir_cat_all = File(jkj_tdir, "$dir_first_level/$today_audio/$dirname_cat_all")
                assert(dir_cat_all.exists() && dir_cat_all.listFiles().isNotEmpty()) {
                    "err92733"
                }

                val cat_all_files_cnt = dir_cat_all.listFiles().size

                val music_book = media_para.music_book
                val music_idx = 3
                val music_items: List<IBkItem> = gen_music_file(
                    music_book,
                    size = 5,
                    prefix = "${music_idx.padZeroStr(3)}-music-gen"
                ).also {
                    it.forEach { bit ->
                        media_para.append_info_record("step23867 music file. ${bit.original_file}")
                    }
                }

                fun f_is_music_file(f: File): Boolean {
                    return music_items.firstOrNull { it.file == f } != null
                }

                val books_dbm = media_para.bk_medias()

                val bmmap: Map<String, List<IBkItem>> =
                    books_dbm.associate { bm: IDkBkgroupMedia ->
                        bm.title to bm.today_files(cat_all_files_cnt)
                    }

                val dkbook_files: List<File> = bmmap.values.flatten().map { it.file }

                dkbook_files.forEach { f ->
                    media_para.append_info_record("step34139 $f")
                }

                fun f_join_all_write(m4afiles: List<File>, tfile: File) {

                    val tmpfn = m4afiles.size + 1
                    tmp_multiple_files(ext = "m4a", n = tmpfn).delete_finally { tmpfs ->

                        val fs = m4afiles.mapIndexed { fidx, m4af ->
                            val vfi by lazy {
                                val yid = parse_yid_from_filename_by_最后一个正则匹配区域(m4af.name)!!
                                vfis_yvid_map[yid.id]!!
                            }

                            val tf: File? = run {
                                val keep_original = (m4af in dkbook_files)
                                        || f_is_music_file(m4af)
                                // 30分钟是超出实际长度的。如此情况下 ffmpeg将保持原来长度。
                                val trimdur = when {
                                    keep_original -> Duration.ofMinutes(30).toSeconds()
                                    else -> (vfi.tmp_jkj_dur_clip / vfi.tmp_jkj_ratio).toLong() +
                                            app_jkj_cfg_音频附加部分的时间长度_秒数
                                }

                                //trim file. 此时已经变速，需要进行修正
                                FFMpegUtils.f将视频按照时间截取(
                                    input_file = m4af,
                                    output_file = tmpfs[fidx],
                                    trim_duration = trimdur
                                ) ?: return@run null

                                tmpfs[fidx]

                            }

                            val end_ok = _appOLD.m4afile_good_end
                            val end_bad = _appOLD.m4afile_bad_end

                            val tfs = when {
                                m4af == m4afiles.last() -> {
                                    val e = (1..2).map { end_ok } + (1..2).map { end_bad }
                                    listOf(tf, *e.toTypedArray())
                                }

                                m4af in dkbook_files -> {
                                    listOf(tf, end_ok)
                                }

                                f_is_music_file(m4af) -> {
                                    listOf(tf)
                                }

                                else -> {
                                    when {
                                        vfi.tmp_jkj_dur_clip == vfi.tmp_jkj_dur_original ->
                                            listOf(tf, end_ok)

                                        else -> listOf(tf, end_bad)
                                    }
                                }
                            }
                            tfs
                        }
                            .flatten()
                            .filterNotNull()
                            .also {
                                assert(it.all { file -> file.extension == "m4a" }) { "err24444" }
                            }

                        val prcs = FFMpegUtils.f_concat简单合并多个参数格式完全一致的m4a文件(
                            input_files = fs,
                            output_file = tmpfs.last(),
                        ) ?: return@delete_finally

                        FileUtils.copyFile(tmpfs.last(), tfile, false)

                        run {
                            val etcname = "${today_title}_${mediaid}_etc"
                            val tfile2 = File(tfile.parentFile, "$etcname/${tfile.name}")
                            tfile2.parentFile.makedirsIfNotExist()
                            FileUtils.copyFile(tmpfs.last(), tfile2, false)
                        }
                    }
                }

                fun f_multiple_files(fss: List<File>): Map<String, List<File>> = mapOf(
                    "v1-normal" to fss.sortedBy { it.name },
                    "v2-reversed" to fss.sortedBy { it.name }.reversed(),
                    "v3-random" to fss.shuffled(),
                )

                run {
                    /*
                    后续会根据name重新排序 所以此处的文件所在的顺序并不重要。
                     */
                    val fss = dir_cat_all.listFiles().toList() + dkbook_files
                    val fvs: Map<String, List<File>> = f_multiple_files(fss)

                    fvs.entries.forEachIndexed { idx, (vkey, fs) ->
                        val fname = "${today_title}_${mediaid}_${audio_}_all_$vkey.m4a"
                        val tfile = File(jkj_tdir, "$dir_first_level/$fname")
                        tfile.deleteIgnoreError()
                        /*
                        最开始的设计，并不是希望放在最后面。最开始是希望放在中间或者开头部分。
                        但意外的发现，放在最后也不错。还有提示内容结束的意思。
                        如此对于文件名称中的编号就没有意义了，不会影响这个固定的顺序。
                         */
                        f_join_all_write(m4afiles = fs + listOf(music_items[idx].file), tfile = tfile)
                    }
                }

                fun f_write_by_language(cats: List<String>, book: List<IDkBkgroupMedia>, fname_key: String) {

                    val booka = book.map { book ->
                        bmmap[book.title]!!.map { it.file }
                    }.flatten()

                    val fname = "${today_title}_${mediaid}_${audio_}_$fname_key.m4a"
                    val tfile = File(jkj_tdir, "$dir_first_level/$fname")
                    tfile.deleteIgnoreError()

                    val yids = ffm.entries.filter { it.key in cats }
                        .flatMap { it.value.map { it.ytbid } }.toSet()

                    val fss: List<File> = dir_cat_all.listFiles()
                        .map { _MyTmpFileItem(it) }
                        .filter { it.yid!!.id in yids }
                        .map { it.file } + booka

                    val fvs = f_multiple_files(fss)

                    fvs.entries.forEach { (vkey, fs) ->
                        val fname = "${today_title}_${mediaid}_${audio_}_${fname_key}_$vkey.m4a"
                        val tfile = File(jkj_tdir, "$dir_first_level/$fname")
                        tfile.deleteIgnoreError()
                        f_join_all_write(m4afiles = fs, tfile = tfile)
                    }
                }

                f_write_by_language(
                    media_para.english_cats,
                    books_dbm,
                    fname_key = MediaLang.vEnglish.name.drop(1),
                )

                f_write_by_language(
                    media_para.chinese_cats,
                    listOf(),//mpara.v泛读_book_media_a,
                    // Z 用来明确文件排序。
                    fname_key = "Z" + MediaLang.v中文.name.drop(1),
                )

                Lwrite_bookm4a_to_audio_all_folder@ run {
                    dkbook_files.forEach { ffile ->
                        val tfile = File(dir_cat_all, ffile.name)
                        FileUtils.copyFile(ffile, tfile, false)
                    }
                }

            }

        }

        logOLD.info("step41848 copy all files end. ${new_mp4files.size}")
    }

    L最后记录主要过程@ run {
        val report = para.media_para.info_records.printLines()
        report_file.appendText(report)
    }

    val v删除旧数据 = para.delete_outdated_dir//all_selected_file_size > jkj_每循环极空间额定总量 / 5
    if (v删除旧数据) {
        val RES_tmp = 1
        val RES_delete = 2
        val RES_nothing = 3
        val PreTmp = "_tmp_"
        fun fdir_outdated(f: File): Int {
            val fname = f.name
            val todayn = str_to_dayn_from2000(today_title)!!
            val ddn by lazy {
                str_to_dayn_from2000(
                    when {
                        fname.startsWith(PreTmp) -> fname.drop(PreTmp.length)
                        else -> fname
                    }
                        .take(demo_date_str_a.length)
                )
            }
            val r = when {
                f.isDirectory && fname.startsWith("20") && todayn - ddn!! > app_jkj_DirKeepDay -> RES_tmp
                f.isDirectory && fname.startsWith(PreTmp) && todayn - ddn!! > app_jkj_DirTmpDay -> RES_delete
                else -> RES_nothing
            }
            return r
        }

        //        遍历所有普通文件 将mtime超出的普通file全部删除
        //        根据名称删除目录 此时大概率是空目录。或者说，所有名称不符合要求的目录，都全部删除。
        jkj_tdir.listFiles()// { f -> fdir_outdated(f) }
            .forEach { f ->
                when (fdir_outdated(f)) {
                    RES_tmp -> {
                        DkFileUtils.moveDirectory(f, File(f.parentFile, PreTmp + f.name))
                    }

                    RES_delete -> {
                        delete_directory_quietyly(f)
                    }

                    RES_nothing -> AT3.do_nothing()

                    else -> AT3.never("err53138")
                }
            }

    }

}


fun main2_bad() {
    val customDispatcher = Executors.newFixedThreadPool(6).asCoroutineDispatcher()
    val list = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)

    runBlocking {
        /*
        kotlin中如何使用flow和自定义调度器来并发的执行？
         */
        list.asFlow()
            .flowOn(customDispatcher) // 指定上游操作的调度器
            .map { item ->
                println("Processing $item on ${Thread.currentThread().name}")
                sleep_milliseconds(100)
                item * 20
            }
//            .flowOn(Dispatchers.Default) // 可以指定不同阶段使用不同的调度器
            .flowOn(customDispatcher) // 可以指定不同阶段使用不同的调度器
            .collect { result ->
                println("Collected: $result on ${Thread.currentThread().name}")
            }
    }

    (customDispatcher.executor as? ExecutorService)?.shutdown()
}


fun main3_bad() = runBlocking {
    flowOf(1, 2, 3, 4, 5)
        .flowOn(Dispatchers.IO) // 上游操作在 IO 线程池执行
        .onEach {
            println("Processing $it on ${Thread.currentThread().name}")
            delay(100) // 模拟耗时操作
        }.buffer()
        .flowOn(Dispatchers.IO) // 上游操作在 IO 线程池执行
        .collect { value ->
            println("Collected $value on ${Thread.currentThread().name}")
        }
}

fun main() {
    /*
    只有这个可以真正的并发执行

     */
    runBlocking {
        flowOf(1, 2, 3, 4, 5)
            .flatMapMerge { value ->
                flow {
                    println("Start processing $value on ${Thread.currentThread().name}")
                    delay(1000)
                    emit("Result: $value")
                    println("Finish processing $value")
                }
            }
            .flowOn(Dispatchers.IO) // 指定并发执行的上下文
            .collect { result ->
                println("Collected: $result on ${Thread.currentThread().name}")
            }
    }
}


class _MyTmpFileItem(val file: File) {
    val yid = parse_yid_from_filename_by_最后一个正则匹配区域(file.name)
}

