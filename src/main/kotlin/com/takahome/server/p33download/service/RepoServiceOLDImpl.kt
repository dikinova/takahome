@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.service

import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.repo.IBuildRepoCorePara2026
import com.takahome.server.p33download.repo.YtbRepoBag2026
import com.takahome.server.p33download.repo.ytb_build_core_202630_heavy
import com.takahome.server.p33download.zetc.RepoServiceOLDIfc
import okio.withLock
import java.io.File
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi


open class RepoServiceOLDImpl : RepoServiceOLDIfc {
    override lateinit var repos_bag: YtbRepoBag2026
    override lateinit var save_bag: YtbRepoBag2026

    private lateinit var all_yvids_mp4_: Set<YtbIdJava>

    private lateinit var all_yvids_: Set<YtbIdJava>


    override val MP4ids: Set<YtbIdJava>
        @Synchronized
        get() {
            return all_yvids_mp4_
        }

    override fun service_init() {
        check(!_inited) { "err90355" }
        _inited = true

        reload_all()
    }

    @Volatile
    private var _inited = false

    override fun refresh_save_sync() {
        ATAssert(_inited) { "must inited" }

        /*
        这是更新save目录的扫描。
        一般来说这个目录不会太大。放在锁外部 可以减小锁住的时间段。也不会造成太大的内存占用。

         */
        val _save_bag = ytb_build_core_202630_heavy(
            para = object : IBuildRepoCorePara2026 {
                override val scan_dirs: List<File> = listOf(appDirLayout.work_save_dir)
            },
            repoMetas = appDirLayout.all_repo_metas_cache30
        )

        synchronized(this@RepoServiceOLDImpl) {
            save_bag = _save_bag
            all_yvids_mp4_ = save_bag.yvids_mp4.keys + repos_bag.yvids_mp4.keys
            all_yvids_ = listOf(save_bag, repos_bag)
                .flatMap { listOf(it.yvids_mp4.keys, it.yvids_ctfolder) }
                .flatten().toSet()
        }


    }

    //    @Synchronized
    override fun reload_all() {
        appCtx.readFileSystemHeavy.withLock {

            val _repos_bag = ytb_build_core_202630_heavy(
                para = object : IBuildRepoCorePara2026 {
                    override val scan_dirs: List<File> = appDirLayout.repos_dirs
                },
                repoMetas = appDirLayout.all_repo_metas_cache30
            )

            synchronized(this@RepoServiceOLDImpl) {
                repos_bag = _repos_bag
            }

            LCheckYvid@ run {
                val a = appPara.dev_para_check_yvid.toSet()
                val b = (repos_bag.yvids_mp4.keys + repos_bag.yvids_ctfolder).asSequence().map { it.id }.toSet()
                val c = a - b
                ATAssert(c.isEmpty()) { "err33332 some video not found. ${c.joinToString(", ")}" }
            }

            refresh_save_sync()

        }


    }

    private val _todayDownload: AtomicLong = AtomicLong(0L)

    override val todayDownload: AtomicLong
        get() {
            ATAssert(_inited) { "must inited" }
            return _todayDownload
        }

//    override val all_yvids: Set<YtbId>
//        @Synchronized
//        get() {
//            ATassert(_inited) { "must inited" }
//            return all_yvids_
//        }

    override val core_mp4s: Set<YtbRepoDItem>
        @Synchronized
        get() {
            ATAssert(_inited) { "must inited" }
            return repos_bag.cc文件FAmp4 + save_bag.cc文件FAmp4
        }

    @Synchronized
    override fun file_mp4(yvid: YtbIdJava): File? {
        ATAssert(_inited) { "must inited" }

        /*
        给定一个yvid
        找到一个对应的mp4文件
        （可能存在多个，此时简化处理，随便找到一个即可）
        todo 后续对规则进行明确
         */

        fun fmp4(bag: YtbRepoBag2026, yvid: YtbIdJava): File? {
            val tf = bag.yvids_mp4[yvid] ?: return null
            return tf.file
        }

        val fa by lazy { fmp4(save_bag, yvid) }
        val fb by lazy { fmp4(repos_bag, yvid) }
        return fa ?: fb
    }

    @Synchronized
    override fun all_metajson_seq(): Sequence<YtbMetaJson> {
        val a = save_bag.yvidToMetaJsonMap.values.asSequence()
        val b = repos_bag.yvidToMetaJsonMap.values.asSequence()
        return sequenceOf(a, b).flatten()
    }

    @Synchronized
    override fun snapshot(): RepoServiceOLDIfc {
        ATAssert(_inited) { "must inited" }

        val old = this

        class MyRepoServSnap : RepoServiceOLDImpl() {
            override fun service_init() {
                AT3.unsupported()
            }

            override fun reload_all() {
                AT3.unsupported()
            }

            override fun refresh_save_sync() {
                AT3.unsupported()
            }
        }

        val r = MyRepoServSnap().apply {
            repos_bag = old.repos_bag
            save_bag = old.save_bag
            all_yvids_ = old.all_yvids_
            all_yvids_mp4_ = old.all_yvids_mp4_

        }

        return old

        /*
        20260921 此处原来用了snap的数据 用来保存状态。现在感觉这样把结构破坏了。关闭了这种方式。后续还需要处理该问题。
            service不能作为状态保存，应该另外用对象存储状态。

         */
//        return r
    }


    companion object {


    }


}



