@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.zetc

import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.takahome.server.p30service.GetMp4fileIfc
import com.takahome.server.p33download.repo.YtbRepoBag2026
import kotlin.concurrent.atomics.ExperimentalAtomicApi


interface RepoServiceOLDIfc : GetMp4fileIfc, RepoServicebaseOLD {


    val core_mp4s: Set<YtbRepoDItem>


    val MP4ids: Set<YtbIdJava>



//    fun mp4_r_para_init(): Long

    fun service_init()

    fun reload_all()

//    override val todayDownload: AtomicLong


    val repos_bag: YtbRepoBag2026
    val save_bag: YtbRepoBag2026

    /*
    返回所有的metajson对象
     */
    fun all_metajson_seq(): Sequence<YtbMetaJson>


    /*
    为了防止数据更新 保持数据一致性 将自身进行数据clone
     */
    fun snapshot(): RepoServiceOLDIfc


    companion object {
        lateinit var curr: RepoServiceOLDIfc
    }


}


