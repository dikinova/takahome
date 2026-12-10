@file:Suppress("SpellCheckingInspection")
@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.z_taka_etc.p42etc

import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.wrapAsList
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.etc.app_repo_scan_dirs_all
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.download.VFileItem
import com.takahome.server.p30service.etc.app_work_save_dir
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.repo.IBagHasSomeMp4
import com.takahome.server.p35parser.BuildRepoCoreParaIfc
import com.takahome.server.p35parser.build_simple_core_para_2025a
import java.io.File
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement


class RepoServiceImplOther(
    val today_download: AtomicLong = AtomicLong(),

    ) : RepoServiceCIfc {


    override fun repo_init100() {
        AT2.assert_(RepoServiceCIfc._inted_flag.load() == 0) { "err85707" }
        _load_dirs_base()
        refresh_save_sync()

        if (true) {
            AT2.assert_("err99648") {
                true
//                base_core.cc文件FAmp4.asSequence().map { it.yid }.toSet().containsAll(app_repo_yvid_probe探针数据)
            }
        }

        RepoServiceCIfc._inted_flag.fetchAndIncrement()


    }

    fun assureInited() = AT2.assert_(RepoServiceCIfc._inted_flag.load() > 0) { "err95393 not inted" }

    override val core_mkk: List<VFileItem>
        @Synchronized
        get() {
            assureInited()
            return base_mkk + dest_mkk
        }


    override val all_sfis: List<SimpleFileItemJava>
        @Synchronized
        get() {
            assureInited()
            return repo_base_core.all_sfis + repo_dest_core.all_sfis
        }
    override val dest_sfis: List<SimpleFileItemJava>
        @Synchronized
        get() {
            assureInited()
            return repo_dest_core.all_sfis
        }

    override val core_cc文件FA: Set<YtbRepoDItem>
        @Synchronized
        get() {
            assureInited()
            return repo_base_core.cc文件FA + repo_dest_core.cc文件FA
        }

    override val video_aaa: Set<YtbRepoDItem>
        get() {
            /*


集合
    L5
    english



	集合
		L4-todo

		高赞的

		learn english相关 方法相关

			似乎应该给出一个相关的channel集合？
			可以来源于一些url

			或者创造一个标签 L4-english

			内容和标题都是english

		最后生成一个yvid集合。成为一个静态集合。

		然后拷贝到ff中全部打开。
             */
            TODO("Not yet implemented")
        }

//    override val core_mp4s: Set<YtbRepoDItem>
//        @Synchronized
//        get() {
//            assureInited()
//            return repo_base_core.FGoodmp4 + repo_dest_core.FGoodmp4
//        }


    override val mkk_ytbids: Set<String>
        get() {
            assureInited()
            return core_mkk.map { it.ytbid }.toSet()
        }

//    override val v今日完成的总下载量: Long
//        get() {
//            assureInited()
//            return today_download.get()
//        }
//    override val all_yvids: Set<YtbId>
//        get() = TODO("Not yet implemented")

    override fun refresh_save_sync() = run {
        /*
        因为有可能多个线程调用。所以需要做同步。
         */
        assureInited()
        fun _load_destdir(): Pair<YtbRepoBag, List<VFileItem>> {
            val dpair = f_build_core_simple_202509a(
                app_work_save_dir().wrapAsList(),
                fetch_files_url = null,
                verbose = 30,
            )
            return dpair
        }

        val dpair = _load_destdir()

        synchronized(this) {
            repo_dest_core = dpair.first
            dest_mkk = dpair.second

            L更新今日下载@ run {

                val cores: List<IBagHasSomeMp4> = listOf(repo_base_core, repo_dest_core)

//                val alldown = f_cal_今日下载数据(cores)
//
//                today_download.set(alldown)
            }
        }


    }


    override fun reload_all() {
        TODO("Not yet implemented")
    }

    @Synchronized
    override fun dest_video_dirs(): Set<YtbRepoDItem> {
        assureInited()
        return repo_dest_core.cc目录DV
    }

    fun _load_dirs_base(): Pair<YtbRepoBag, List<VFileItem>> {
        assureInited()
        val scandirs = app_repo_scan_dirs_all().filter { it != app_work_save_dir() }
        val bpair = f_build_core_simple_202509a(
            scan_dirs = scandirs,
            fetch_files_url = appCtx.fetch_files_url,
        )
        repo_base_core = bpair.first
        base_mkk = bpair.second
        return bpair
    }


    override lateinit var repo_base_core: YtbRepoBag
    lateinit var base_mkk: List<VFileItem>

    override lateinit var repo_dest_core: YtbRepoBag
    lateinit var dest_mkk: List<VFileItem>

    init {

    }

    companion object {
    }


}


fun f_build_core_simple_202509a(
    scan_dirs: List<File>,
    verbose: Int = 50,
    fetch_files_url: String? = null,
): Pair<YtbRepoBag, List<VFileItem>> {

    val start = AT3.fepochMS()
    val core_cfg = BuildRepoCoreParaIfc.build_simple_core_para_2025a(
        scan_dirs = scan_dirs,
        fetch_files_url = fetch_files_url,//  MyAppContext.fetch_simple_files_default,
        verbose = verbose
    )
    val core = ytb_read_repo_core_2025(core_cfg)
    core_Analyse10_202509(core)

    val MKK = run_demo_MKK(scan_dirs = scan_dirs, core = core)
    val end = AT3.fepochMS()
    log2_debug("step49274 build core. time:${(end - start) / 1000}s")
    return Pair(core, MKK)
}


