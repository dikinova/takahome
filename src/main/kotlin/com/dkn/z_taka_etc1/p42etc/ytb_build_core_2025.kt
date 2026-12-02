@file:Suppress("LocalVariableName")

package com.dkn.z_taka_etc1.p42etc

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.*
import com.dkn.dkmp.ytb.*
import com.dkn.jvm.bcommon.*
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.delete_directory_quietyly
import com.dkn.jvm.bcommon.file.f_my_cleandir
import com.dkn.jvm.bcommon.file.scan.IScanFilesFilterA
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.f_扫描多文件的目录常用模式B_linux_2025OLD
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.*
import com.dkn.jvm.ytbtool.YtbMetaJson.Companion.fname_match_MetaInfoJsonFile_olda
import com.dkn.jvm.ytbtool.YtbMetaJson.Companion.fname_match_SimpleMetaJsonFile
import com.github.houbb.heaven.util.util.RandomUtil
import com.takahome.server.jcommon.*
import com.takahome.server.p30service.etc.work_cache_dir
import com.takahome.server.p33download.service.is_ytb_repo_meta_info_json
import com.takahome.server.p33download.starter.app_list_repo_files_timeout
import com.takahome.server.p35parser.BuildRepoCoreParaIfc
import com.takahome.server.p35parser.RulesType
import com.takahome.server.z_taka_etc3.deprecated.*
import org.apache.commons.io.FileUtils
import java.io.*
import java.util.concurrent.atomic.AtomicInteger

class ExtCloc(val ext: String, var fcnt: Int, var lencnt: Long)


fun ytb_read_repo_core_2025(para: BuildRepoCoreParaIfc): YtbRepoBag {
    AT2.assert_(false) { "err71654" }
    fun log_info(s: Any) = para.log_info(s)

    val startcore = AT3.fepochSecs_double()
    val level_ge_normal = para.run_level >= EStartLevel.level200_normal

    val scan_dirs = para.scan_dirs
    assert(scan_dirs.isEmpty() || scan_dirs.isNotEmpty()) { "err99731" }
    assert(scan_dirs.distinctBy { it.name }.size == scan_dirs.size) { "err34638" }

    log_info("step100 read-core start scandirs:${scan_dirs}")

    if (para.readonly_mode.not() && para.tmp_clean_outdir) {
        AT3.unsupported()
        log_info("start clean outdir ${para.outdir}")
        f_my_cleandir(para.outdir)
    }

    log_info("step110 read-core start scan dirs. level:${para.run_level}")

    val dirs_name_key = para.scan_dirs_namekey()
    val core_cache_file = File(work_cache_dir(), "cache_repo_core_$dirs_name_key.data")
    val core_cache_flag_file = File(work_cache_dir(), "cache_repo_core_$dirs_name_key.flag")

    when {
        /*
        todo
        如果有缓存文件 就直接可以返回了？
        这里的设计是需要修改的。因为core是根据不同的repo分割的。
        随着repo分开，原来的设计就已经落后和不匹配了。
        客观的将，可以勉强适配多个repo，只需要在每个item中增加一个root-dir如此就基本能够适配。

         */
        para.read_core_cache_file && core_cache_file.exists() && core_cache_flag_file.exists() -> {
            if (false)
                core_cache_file.inputStream().use { ins ->
                    val core = JSON.parseObject<YtbRepoBag>(ins, YtbRepoBag::class.java)
                    return core
                }

            if (true)
                ObjectInputStream(FileInputStream(core_cache_file)).use {
                    val core = it.readObject() as YtbRepoBag
                    return core
                }
        }
    }


    /*
    从文件系统中加载文件元数据，以及部分json等文本文件的文件数据。使用了缓存文件cache30文件。
     */
    val all_sfis: List<SimpleFileItemJava> = para.fetch_all_sfis()//基本是null 几乎没有使用
        ?: scan_dirs.flatMap { scan_dir ->

            val dir_sfis: List<SimpleFileItemJava> =
                f_扫描多文件的目录常用模式B_linux_2025OLD(
                    /*
                    有时候磁盘会非常繁忙，此时读取的时间就会比较长。甚至会超时而失败。
                     */
                    scanFilter = object : IScanFilesFilterA {
                        override val timeoutMillis: Long = app_list_repo_files_timeout.toMillis()
                        override val scan_dir: File = scan_dir// para.repo_dir

                        override val cache_file: File = para.fs_cachefile(scan_dir).NN("err71527")

                        override val catchfile_force_update: Boolean = para.dev_cachefile_force_update

                        override fun auto_load_file_content_filter(sfi: SimpleFileItemJava): Boolean {
                            /*
                             _meta[xxx].info.json

                             _simple_[xxxx].meta.json

                             */
                            fun fa(): Boolean = sfi.isNormalFile && sfi.file.fname_match_SimpleMetaJsonFile()
                            fun fb(): Boolean = sfi.isNormalFile && sfi.file.name.endsWith(".md5")

                            val oka = fa() || fb()
                            return when {
                                app_is_prod -> oka//fa()//return false
                                !app_is_prod -> oka
                                else -> AT3.never()
                            }

                        }

                        override fun file_filter_before(sfi: SimpleFileItemJava): Boolean {
                            //临时使用 暂时没有任何数据
                            val noa = para.tmp_bad_keywords.any { kw -> sfi.file.path.contains(kw) }

                            val file = sfi.file
                            val oka = true // file.extension !in cfg.dev_filter_exts
                            val okb = file.parent != null

                            val noB = file.name.startsWith("__")
                            val tmpOK =
                                FnPD.PD15_目录路径中不存在_tmp_之类的目录(file.parentFile.absolutePath.drop(scan_dir.absolutePath.length))
                            return oka && okb && !noa && !noB && tmpOK
                        }

                        override fun file_filter_after(item: SimpleFileItemJava): Boolean {
                            when {
                                item.isNormalFile -> {
                                    val oka = !item.ext.isNullOrEmpty()
                                    return oka
                                }

                                item.isDir -> {
                                    return true
                                }

                                else -> throw RuntimeException("err889")
                            }
                        }

                        override val dev_max_lines_lmt: Int
                            get() = para.dev_LMAX

                    }
                )

            dir_sfis

        }

    AT2.assert_(all_sfis.all { it.root_dir != null }) { "err55148" }

    log_info("step 112 end scan dirs. sfisize:${all_sfis.size}")







    when {

        para.rulesType == RulesType.ruleA -> {

            /*
            找到所有mp4文件
             */

            val repo_bag = f_handle_RulesA(all_sfis)

            return repo_bag
        }

        else -> {
            AT3.do_nothing()
        }

    }


    val all_dfitems_map: SFIMap = all_sfis.associateBy { it.file }


    if (level_ge_normal) {
        val cnt = f_normalize_name_所有文件名称规范化(
            all_sfis,
            auto_rename = para.v允许对文件名称进行规范化
        )
        log_info("step30974 cnt:$cnt")
        assert(cnt == 0) { "err8811 bad names. 如果已经自动规范化，则重启app即可。cnt:$cnt" }
    }


    /*
    全量的完成扫描一遍文件，大概要10分钟。
    因为这个工作很耗时间 所以应该作为一个预制的深度扫描，并固定扫描成果。
    可以做成自动化的过程。自动判断是否需要重新扫描。如此可以在大量不需要重新扫描的情况下，加快进度。
     */

    log_info("step 120 size: ${all_sfis.size}")

    if (level_ge_normal) {
        fun direxts(fs: List<SimpleFileItemJava>): Map<String, AtomicInteger> {
            /*
            json 69 jpg 1424 webap 1176 description 63 map4 62
             */
            val m = mutableMapOf<String, AtomicInteger>()
            fs.asSequence().filter { it.isNormalFile }.forEach {
                val c = m.getOrPut(it.ext!!) { AtomicInteger(0) }
                c.getAndIncrement()
            }
            return m.toMap()
        }

        val m: Map<String, AtomicInteger> = direxts(all_sfis)
        log_info(m)
    }

    log2_debug("step 130")

    val items_all: List<YtbRepoDItem> = all_sfis.asSequence()
        .filter { f_文件名称是_Checksum_md5(it.name).not() }
//        .filter { f_文件名称是md5sums_txt(it.name).not() }
//        .filter { f_绝对路径包含字符串hashpower(it.path).not() }
//        .filter { f_文件名称是否hashw开头(it.name).not() }
//        .filter { if (para.tmp暂时忽略plists目录) f_绝对路径包含字符串plists(it.path).not() else true }
        .mapIndexed { idx, sfi ->
            assert("." !in sfi.ext.orEmpty())
            val pit = sfi.fetch_prent_item(all_dfitems_map)
            YtbRepoDItem(
                idx = idx,
//                file = sfi.file,
                isNormalFile = sfi.isNormalFile,
                length = sfi.length, //
                iv = parse_yvid(sfi, pit),
                ip = parse_ypip(sfi, pit),
                p_iv = parse_yvid(pit, null),
                p_ip = parse_ypip(pit, null),
                ext = sfi.ext,
                sfi = sfi
            ).apply {

            }
        }
        .toList()

    log_info("step 144 items_all created.")

    val cc目录DA: Set<YtbRepoDItem> = items_all.asSequence()
        .filter { it.sfi.isDir && it.sfi.name.startsWith(para.ytb_dir_header_CT20) }
        .toLinkedHashSet()

    val cc目录DA_dirs = cc目录DA.asSequence().map { it.file }.toLinkedHashSet()

    val cc目录DA_dirs_map: Map<File, YtbRepoDItem> = cc目录DA.associateBy { it.file }

    //    assert(cc目录DA.all { it.dfi.name.contains(".").not() }) { "err1130" }
    if (level_ge_normal)
        assert(cc目录DA.all { DirNameParts.parse_dir_name(it.sfi.name) != null }) { "err1173" }

    /*
     */
    val cc文件FA = run {
        val faset = items_all.asSequence()
            .filter {
                it.isNormalFile
                        && it.file.parentFile in cc目录DA_dirs
                        && it.ext != null
                        && it.ext.isNotBlank()
//                        && FnPD.f_PD15_绝对路径中不存在_tmp_之类的目录(it.file)
            }
            .filter {
                /*
                有时候有其他文件生成 比如 .part 文件。
                此时直接忽略。
                加上这个过滤器 后面就不需要再断言了
                 */
                pd_断言R30_文件扩展名在清单范围内(it.file)
            }
            .toSet()

//        L_断言R30@ if (level_ge_normal) {
//            /*
//            不应该有其他的文件。建议删除这些文件。甚至有时候可以直接删除目录。
//             */
//            faset.filter { !pd_断言R30_文件扩展名在清单范围内(it.file) }.let {
//                assert(it.isEmpty()) {
//                    val m = "err61859 " + it.map { it.file }.printLines() +
//                            it.map { it.file.parentFile }.printLines()
//                    m.writeToTmpFile("r30")
//                }
//            }
//        }

        L_断言R40@ if (level_ge_normal) {
            /*
            可以从文件名称中 提取到 yid

             */
            faset.filter { parse_yid_from_filename_by_最后一个正则匹配区域_old(it.sfi.name) == null }
                .let {
                    assert(it.isEmpty()) {
                        val m = "err71476 " + it.map { it.file }.printLines() +
                                it.map { it.file.parentFile }.printLines()

                        m.let { it.writeToTmpFile("r40") }
                    }
                }
        }

        faset
    }
    val cc集合EA = (cc目录DA + cc文件FA).asSequence().toLinkedHashSet()


    if (level_ge_normal) {
        cc集合EA.forEach { it.check() }
        assert(cc集合EA.all { it.file.absolutePath.contains('"').not() }) {
            "err2239"
        }
    }


    L校验路径不相互包含@ if (level_ge_normal) {
        fun f_good_path(f: File): Boolean {
            val pats = f.absolutePath.toString().split(File.separator)
            val r = pats.none { it.startsWith(ytb_dir_header_CT20) }
            return r
            //        assert(){"err1127 $pats"}
        }
        assert(f_good_path(File("/mnt/c/x/y/z")))
        assert(f_good_path(File("/mnt/ct-2023-22/x/y/z")).not())

        cc目录DA_dirs.forEach { f -> assert(f_good_path(f.parentFile)) { "err1133 $f" } }

        val idcss = ytb_idchars_my.joinToString("")
//        log_debug("idchars $idcss")

        assert(cc目录DA.all { f_checkdirname(it.file) })

        assert(cc目录DA.all { it.yid != null })
    }



    L_检查目录DA没有重复元素@ if (level_ge_normal) {

        val bada = cc目录DA.groupBy { it.yid }
            .entries.asSequence()
            .filter { it.value.size > 1 }
            .toList()

        if (bada.isNotEmpty()) {
            val tfile = File(
                para.app_download_dest_tmp_dir_(),
                "out_${AT3.fepochMS()}.tmp"
            )

            bada.map { (k, vs) ->

                if (false && vs[0].iv_is_not_null) {
                    // size>1, iv is not null, keep the last
                    vs.dropLast(n = 1)
                        .forEach { yri ->
                            assert(yri.file.isDirectory)
                            delete_directory_quietyly(yri.file)
//                            yri.file.deleteIgnoreError()
                        }

                }
                val es = listOf("\n#yid=$k") + vs.map { it.file.absolutePath }
                es.joinToString("\n")
            }.forEach {
                tfile.appendText(it)
            }

            throw MyReloadException(" step40523 bad-size:${bada.size} ${tfile.absolutePath}")
        }

        assert(cc目录DA.size == cc目录DA.map { it.yid!! }.toSet().size)
    }

    val cc文件FMP: Map<File, List<YtbRepoDItem>> = run {
        /*
        关于FMP的key-set
            是所有FA中的文件的父目录。所以必然是DA的子集（某些DA中的目录是空目录，那么就不在此集合中）
        关于value
            是对应的文件是同一个父目录之中的。

        //    m文件FMP      同一个父目录下的所有文件的map。子元素包括目录和普通文件。
        //    父目录集合是DA集合的子集，因为某些目录中没有文件。 子元素集合是FA集合 因为所有的文件都是有父目录的。
         */
        cc文件FA.groupBy { it.file.parentFile!! }
    }

    val cc文件FAmp4 = run {
        /*
        排除在 ok-no的目录之下的mp4文件
         */
        cc文件FA.asSequence().filter { yri ->
            var ok = yri.ext == ext_mp4
            ok = ok && run {
                val dpt: DirNameParts = parse_dir_parts_from_dir_name(yri.file.parentFile.name)!!
                dpt.ok ?: false
            }
            ok
        }.toSet()
    }

    if (level_ge_normal) {

        L断言同样yvid的mp4文件不会存在同样父目录之下@ run {

            val yid_fm = cc文件FAmp4.groupBy { yri -> Pair(yri.file.parentFile!!, yri.yid!!) }

            yid_fm.values.asSequence().filter { it.size > 1 }.toList().let { ys ->

                if (ys.isNotEmpty() && false) {
                    ys.forEach { it.drop(1).forEach { it.file.deleteIgnoreError() } }
                    AT3.never()
                }

                assert(ys.isEmpty()) { "err20962 ${ys.map { it.drop(1).map { it.file }.printLines() }.printLines()}" }
            }

        }
    }


    //----------------------------至此 比较核心的集合构造完毕


    val cc目录DV = cc目录DA.asSequence().filter { it.iv != null }.toSet()
    val cc目录DV_files: Set<File> = cc目录DV.asSequence().map { it.file }.toSet()

    val cc目录DP = cc目录DA.asSequence().filter { it.ip != null }.toSet()
    val cc目录DP_files = cc目录DP.asSequence().map { it.file }.toSet()

    val cc目录DVE = run {
        /*
        这个判断标准是很简化的。作用不大。
        DVE中的目录，下面不存在mp4文件。

         */
        //        每个video目录正常情况下 至少存在一个mp4文件，否则日志报警。

        val pfsa = cc文件FAmp4.asSequence()
            .map { it.file.parentFile!! }
            .toSet()
        val bad = cc目录DV.asSequence().filter { it.file !in pfsa }.toSet()

        if (bad.isNotEmpty() && false) {
            log_info(
                "err1196 DVE ${bad.size} begin" + bad.map { it.to_simple_str() }.printLines() + "\nDVE end"
            )
        }

        bad
    }

    val cc目录DVLa: Set<YtbRepoDItem> = run {
        /*

         */
        cc文件FMP.asSequence()
            .mapNotNull { (k: File, vs: List<YtbRepoDItem>) ->
                val k_in_dv = k in cc目录DV_files
                val mp4s = vs.filter { pd_文件扩展名是mp4(it.file) }
                val infojsons = vs.filter { pd_文件扩展名是infojson(it.file) }

                val ok = k_in_dv && mp4s.size == 1 && infojsons.size == 1

                if (ok) cc目录DA_dirs_map[k]!! else null

            }.toSet()
    }


    val cc目录DPE = cc目录DP.asSequence()
        .filter {
//            必须要有list.txt文件 至少一个
            val bada = it.file.listFiles { f, name -> name.endsWith(".list.txt") }
                .filter {
                    assert(it.readText().isNotBlank()) { "$it" }
                    true
                }
                .isEmpty()
//            必须要有 xxx[yyyy].info.json文件
            val badb = it.file.listFiles { f ->
                f.is_ytb_repo_meta_info_json()
            }.isEmpty()

            bada || badb
        }.toSet()

    val id列表PA = cc目录DP.asSequence().map { it.ip!! }.toSet()
    val id视频VF = cc目录DV.asSequence().map { it.iv!! }.toSet()

    val cc文件FV = cc文件FA.asSequence().filter { it.file.parentFile in cc目录DV_files }.toSet()
    val cc文件FP = cc文件FA.asSequence().filter { it.file.parentFile in cc目录DP_files }.toSet()

    L检查有必要改名文件@ if (level_ge_normal) run {

        if (para.readonly_mode) return@run

        if (para.run_level == EStartLevel.level100_fast) {
            return@run
        }

        log_info("step2241")
        //        ` $ # @ & 替换为'
        var c = 0

        cc文件FA.forEach {
            val nn = replace_file_name1002(it.file.name)
            //            val nn = it.file.name.replace(reg1001, "'")
            if (nn != it.file.name) {
                log_info("move file ${it.file} $nn")
                FileUtils.moveFile(it.file, File(it.file.parentFile, nn))
                c += 1
            }
        }
        assert(c == 0) { " step2263 need rerun. bad names $c" }

        cc目录DA.forEach {
            //            return@forEach
            //            val nn = it.file.name.replace(reg1001, "'")
            val nn = replace_file_name1002(it.file.name)
            if (!para.readonly_mode && nn != it.file.name) {
                log_info("move directory ${it.file} $nn")
                //                val cmd=""" mv  """
                FileUtils.moveDirectory(it.file, File(it.file.parentFile, nn))
                c += 1
            }
        }
        if (c > 0) {
            throw MyReloadException(" step2261 need rerun. bad names $c")
        }

    }

    if (level_ge_normal) {
        cc目录DA.groupBy({ it.yid!! }, { it.sfi })
            .filter { it.value.size > 1 }.let { kv ->
                val dfis = kv.values.map { it.dropLast(1) }.flatten()
                val tmp自动删除 = para.tmp_自动删除有问题文件
                if (para.readonly_mode.not() && tmp自动删除) {
                    /*
                        某些情况下 文件名称中有特殊字符 无法通过文件名称在shell中通过命令 删除。
                         */
                    dfis.forEach { it.file.deleteIgnoreError() }
                }
                assert(dfis.isEmpty()) {
                    "err1158 ${dfis.asSequence().to_editor_lines_c()} ${kv.toList().take(5)} "
                }
            }
    }


    //    DA中是不可能包括scan-dir的
//    assert(cc目录DA_dirs.contains(para.repo_dir).not())


    //    --------------------------------------------------------------------------------


    fun f_querynames() {
        val s = cc集合EA.asSequence()
            .filter { it.sfi.name.contains(Regex("""\s""")) }
            .toList()
        if (s.isNotEmpty()) {
            val msg = s.asSequence().map { it.sfi }.to_editor_lines_c()
            return
            logmsg_info(msg)
            assert(false)
        }
    }

    if (level_ge_normal) {
        f_querynames()
    }

    if (level_ge_normal) {
        cc文件FA.filter { ytb_file_filter_RA_类似mp4文件的名称格式(it.sfi) }.let { RAfs ->
            RAfs.filter { it.yid == null }.takeIf { it.isNotEmpty() }?.let { dfs ->
                val msg = dfs.asSequence().map { it.sfi }.to_editor_lines_c()
                logOLD.warn("err2200 $msg")

                val tmp自动删除 = para.tmp_自动删除有问题文件
                if (para.readonly_mode.not() && tmp自动删除) {
                    dfs.forEach { it.file.deleteIgnoreError() }
                }
            }

            val bs = RAfs.filter { di ->
                val rv = di.file.name
                //                    val idstr = it.file.nameWithoutExtension.takeLast(ytbidlen
                // + 2)
                val mvs = reg_yvid_or_ypid_original_bracket_b.findAll(rv).toList()
                val ok = mvs.size >= 1
                //                    assert(mvs.size >= 1) { "err182 $mvs ${it.file}" }
                val yid = mvs.last().value.drop(1).dropLast(1)
                if (yid.length > YvidLen) {
                    assert(yid in id列表PA) { "err2218 $yid ${di.file}" }
                }
                !ok
            }
            assert(bs.isEmpty()) {
                "err1182 ${bs.size} ${
                    bs.asSequence().map { it.sfi }.to_editor_lines_c()
                }"
            }
        }
    }

    if (level_ge_normal) {
        cc文件FA.filter { ytb_file_filter_RB_某种request文件(it.sfi) }.let { dis ->
            assert(dis.all { it.yid != null }) { "err2229" }
        }
    }

    val id视频VV = cc文件FA.asSequence().mapNotNull { it.iv }.toSet()
    val id视频VV2 = cc文件FA.asSequence()
        .filter { it.isNormalFile && it.ext == ext_mp4 }
        .mapNotNull { it.iv }
        .toSet()
    val id视频VP = cc文件FA.asSequence()
        .filter {
            it.isNormalFile && it.file.parentFile in cc目录DA_dirs && it.iv != null
        }
        .map { it.iv!! }
        .toSet()
    val id视频VG = id视频VV - id视频VF
    val id视频VA = id视频VV + id视频VF

    val msga =
        "DPA:${cc目录DA.size} FPV:${cc文件FA.size} PA:${id列表PA.size} VV:${id视频VV.size} " +
                "VF:${id视频VF.size} VG:${id视频VG.size} VA:${id视频VA.size}"

    val calc = f_calc_文件数量基本统计(cc文件FA.asSequence().map { it.sfi })

    /*
    文件名称 最大字节数量 189 最大字符数量 126
    目录名称 最大字节数量 (48, 131) 最大字符数量 (48, 103)
    考虑方案一 最大字节140 最大字符110

    名称长度限制（字节限制 150

     */
    val vLen元素名称最长字节数量 = cc集合EA
        .map { it.file.name.toByteArray(Charsets.UTF_8).size }
        .let {
            Pair(it.minOrNull() ?: 0, it.maxOrNull() ?: 0)
        }
    val vLen元素名称最长字符数量 = cc集合EA
        .map { it.file.name.length }
        .let {
            Pair(it.minOrNull() ?: 0, it.maxOrNull() ?: 0)
        }

    val v重复多余的文件 = f_calc_重复多余的文件个数(cc文件FA)

    val vaa总字节 = calc.first.sumOf { it.lencnt }
    val vbb总文件 = calc.first.sumOf { it.fcnt }

    val info_basic =
        """

Set<DItem>

目录DA        所有pv目录  ${cc目录DA.size}
目录DV        video目录集合 ${cc目录DV.size}
目录DVE       video目录中的不正常目录 ${cc目录DVE.size}
                DVE集合中的目录，下面不存在mp4文件。可能是这些视频不存在，没有权限，等等原因。不能简单删除。
                可以删除，强迫重新下载。
目录DVLa      video目录。其中正好有1个mp4文件 正好有1个info-json文件。 ${cc目录DVLa.size}

目录DP        plist目录集合   ${cc目录DP.size}
目录DPE       plist目录中的不正常目录 ${cc目录DPE.size}

文件FA        pv目录下的所有普通文件   ${cc文件FA.size}
文件FAmp4     pv目录下的所有mp4文件   ${cc文件FAmp4.size}

元素EA        DA+FA

Set<String>

id列表PA      pv目录名称的ypid集合  ${id列表PA.size}
id视频VF      pv目录名称的yvid集合 ${id视频VF.size}

id视频VV      pv目录下的普通文件名称的非空的yvid集合 ${id视频VV.size}
id视频VV2     pv目录下的mp4文件名称的yvid集合 ${id视频VV2.size}
id视频VP      plist目录下的普通文件名称的非空的yvid集合 ${id视频VP.size}

id视频VG      = VV - VF ${id视频VG.size}
            VG对应的yvid需要创建目录，然后把文件拷贝过去

id视频VA      = VV + VF ${id视频VA.size}
            来自目录和文件中的yvid集合        

VF与VV交集 ${id视频VV.intersect(id视频VF).size}
VF-VV ${(id视频VF - id视频VV).size}
VF与VP交集 ${(id视频VF intersect id视频VP).size}
VF-VP ${(id视频VF - id视频VP).size}

文件统计信息 总量 ${"%,22d".format(vbb总文件)}文件, ${"%,22d".format(vaa总字节)}字节
${calc.second}

文件名称 最大字节数量 ${vLen元素名称最长字节数量} 最大字符数量 ${vLen元素名称最长字符数量}
重复文件情况 ${v重复多余的文件}
        
        
    """
            .trimIndent()
            .trim()

    log_info("\n$info_basic")

    log2_debug("step 160")

    val yvid_all = id视频VA//.toList().toSet()

    val yvid_sa_不在任何plist中 = run {
        val sin = cc文件FA.asSequence()
            .filter { it.isNormalFile && it.iv != null }.map { it.iv!! }.toSet()
        yvid_all - sin
    }

    if (level_ge_normal) {
        assert(yvid_sa_不在任何plist中.size == (id视频VF - id视频VP).size) {
            "err2297 ${yvid_sa_不在任何plist中.size}"
        }
    }

    val yvid_sb_在某个plist中 = run {
        val sa = yvid_sa_不在任何plist中.toSet()
        yvid_all - sa
    }

    if (level_ge_normal) {
        assert(yvid_sa_不在任何plist中.intersect(yvid_sb_在某个plist中).isEmpty()) { "err309" }
    }

    val yiv_sx = yvid_sa_不在任何plist中.take(para.tmp_number_LMT_video) + yvid_sb_在某个plist中

    val ypid_list = id列表PA.toList().sorted()

    log2_debug("ivcnt ${yvid_all.size} ipcnt ${ypid_list.size}")

    if (false) {
        val ig_tmpa = cc集合EA.groupBy({ DGroupKey(it.p_ip, it.iv) }, { it })
    }

    log2_debug("step 163")

    /*
    获取其下面的所有 yvid即可
     */
    val ig_pip = cc集合EA.groupBy({ it.p_ip }, { it })
    val ig_ip = cc集合EA.groupBy({ it.ip }, { it })

    log2_debug("step 165")

    /*
    如果有目录，那么目录 item也会在其中。
    也有可能没有目录。
     */
    val ig_id = cc集合EA.groupBy({ it.iv }, { it })

    log2_debug("step 168")

    val plists = ypid_list.asSequence()
        .map { ip: String ->
            val dit = ig_ip.get(ip)!!
            if (dit.size != 1) {
                //            log_warn("err328 是否存在重复？ $ip ${dit.size}")
                return@map null
            }
            //        assert(dit.size == 1) { "err328 是否存在重复？ $ip ${dit.size}" }
            val dfile = dit[0]
            //            mp4文件的顺序是很重要的？？ 所以应该从何处获得这个顺序？ 应该从json文件中？？ todo
            if (ig_pip.containsKey(ip).not()) {
                //todo 原来是assert 后来注释掉 有重要影响吗？
//                assert(false) { "err332 $ip" }
                log_info("bad situation? err322 $ip")
                return@map null
            }
            YtbRepoList(
                yid = ip,
                src目录 = dfile,
                srcMp4Items = ig_pip.get(ip)!!.filter { it.ext == ext_mp4 }
            )
        }
        .filterNotNull()
        .toList()

    val pvideos = yiv_sx.asSequence()
        .map { iv: String ->
            val dit = ig_id.get(iv)!!
            val srcfiles = dit.asSequence()
                .filter { it.isNormalFile }
                .distinctBy { it.file.name }
                .toList()

            val mp4n = srcfiles.count { it.ext == ext_mp4 && it.length > 0 }
            if (true && mp4n == 0) {
                //            log_warn("err356 mp4文件数量不对 $iv $mp4n")
                return@map null
            }

            val dv = YtbRepoVideo(
                yid = iv,
                src目录 = dit.firstOrNull { it.isNormalFile.not() },
                src文件 = srcfiles,
            )

            dv.src文件.asSequence()
                .filter { it.file.fname_match_MetaInfoJsonFile_olda() }
                .lastOrNull()
                ?.let {
                    return@let
//                    一次读取大量文件 性能太慢
                    val tt = it.file.readText()
                    val ymj = JSON.parseObject(tt, YtbMetaJson::class.java)
                    dv.metajson = ymj
                }

            dv
        }
        .filterNotNull()
        .toList()

    /*
对应的mp4文件 中加载对应的metainfo文件的内容
    if (sfi.file.fname_match_MetaInfoJsonFile()) {
        val json = sfi.file_ctt!!.decodeToString()
        val ymj = JSON.parseObject(json, YtbMetaJson::class.java)
        this.metajson = ymj
    }
 */


    val core = YtbRepoBag(
        all_sfis = all_sfis,
        cc目录DA = cc目录DA,
        cc目录DV = cc目录DV,
        cc目录DVE = cc目录DVE,
        cc目录DP = cc目录DP,
        cc目录DPE = cc目录DPE,
        cc文件FA = cc文件FA,
        cc文件FAmp4 = cc文件FAmp4,
        cc文件FV = cc文件FV,
        cc文件FP = cc文件FP,
        cc文件FMP = cc文件FMP,
        cc集合EA = cc集合EA,
        id列表PA = id列表PA,
        id视频VF = id视频VF,
        id视频VV = id视频VV,
        id视频VV2 = id视频VV2,
        id视频VP = id视频VP,
        id视频VA = id视频VA,
        id视频VG = id视频VG,
        info_basic = info_basic,
        plists = plists,
        pvideos = pvideos,
//        para = para,
    ).apply {
//        this.para = para
    }

    assert(EStartLevel.level300_slowest > EStartLevel.level250_slow)
    if (para.run_level >= EStartLevel.level250_slow) {
        f_查询mp4文件格式的异常(core)
        if (para.readonly_mode.not()) {
            AtSys.unimplemented()
            f_维护基本目录(para, core)
        }
    }

    run {

        if (false)
            core_cache_file.outputStream().use { ots ->
                JSON.writeTo(ots, core)
            }

        if (true) {
            core_cache_flag_file.deleteIgnoreError()
            ObjectOutputStream(FileOutputStream(core_cache_file)).use {
                it.writeObject(core)
            }
            core_cache_flag_file.writeText("ok")
            sleep_milliseconds(1000)
            log_info("step63550 write core-cache-file ${core_cache_file.length()} $core_cache_file")

        }


    }

    val endcore = AT3.fepochSecs_double()
    log_info("step62216 handle-core end. secs:${(endcore - startcore).toInt().WTS_}")

    return core
}

private fun f_handle_RulesA(
    all_sfis: List<SimpleFileItemJava>,
): YtbRepoBag {


    /*
    RulesA

    主要用于下载模块的搜索规则。


        无论是目录还是文件 如果是__开头
                name.startswith __

                has-tmp
                或者是 _tmp_目录 或者是 父目录之中有_tmp_

                    那么就完全忽略。
                    这个规则不包括ContentRoot及其父目录。




        mp4文件必须在有效目录内。
            其父目录是ct-20开头
            所有有效目录的名称都是ct-20开头

        mp4文件的名称必须符合正则表达式
            该正则表达式也用于提取yvid
            所有有效目录之下的mp4文件，命名都必须符合规则。




        最后，返回的数据集中，只有mp4文件对应的元素。

        这是最宽松的数据返回。

             */


    val all_sfis_map: SFIMap = all_sfis.associateBy { it.file }


    val mp4items = all_sfis.asSequence()
        .filter { sfi -> sfi.ext_lowercase == "mp4" && sfi.file.parentFile.name.startsWith(CT20Prefix) }
        .mapNotNull { sfi ->
            val yvid = parse_yid_from_filename_by_最后一个正则匹配区域(sfi.name) ?: return@mapNotNull null
            sfi
        }.mapIndexed { idx, sfi ->

            assert("." !in sfi.ext.orEmpty())
            val pit = sfi.fetch_prent_item(all_sfis_map)
            YtbRepoDItem(
                idx = idx,
                isNormalFile = sfi.isNormalFile,
                length = sfi.length, //
                iv = parse_yvid(sfi, pit),
                ip = parse_ypip(sfi, pit),
                p_iv = parse_yvid(pit, null),
                p_ip = parse_ypip(pit, null),
                ext = sfi.ext,
                sfi = sfi
            )

        }.toSet()


    val repo_bag = YtbRepoBag(
        all_sfis = mp4items.map { it.sfi },
        cc文件FAmp4 = mp4items
    )

    return repo_bag
}


fun String.writeToTmpFile(key: String): File {
    val r = RandomUtil.randomNumber(5)
    val file = File("out-$key-${AT3.fepochMS()}-${r}.tmp")
    file.writeText(this)
    val msg = "step71744 write tmp file. key:$key, file:$file"
    log2_debug(msg)
    return file
}

typealias SFIMap = Map<File, SimpleFileItemJava>

fun SimpleFileItemJava.fetch_prent_item(sfim: SFIMap): SimpleFileItemJava {
    val parent = this.file.parentFile
    if (sfim.containsKey(parent)) {
        return sfim.get(parent)!!
    } else {
        return parent.to_SimpleFileItemJava()
    }
}