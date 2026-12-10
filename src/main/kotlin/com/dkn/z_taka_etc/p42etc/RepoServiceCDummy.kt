package com.dkn.z_taka_etc.p42etc

import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.jvm.ytbtool.download.VFileItem

class RepoServiceCDummy : RepoServiceCIfc {
    override fun repo_init100() {
        TODO("Not yet implemented")
    }

    override val core_mkk: List<VFileItem>
        get() = TODO("Not yet implemented")
    override val repo_base_core: YtbRepoBag
        get() = TODO("Not yet implemented")
    override val repo_dest_core: YtbRepoBag
        get() = TODO("Not yet implemented")
    override val all_sfis: List<SimpleFileItemJava>
        get() = TODO("Not yet implemented")
    override val dest_sfis: List<SimpleFileItemJava>
        get() = TODO("Not yet implemented")
    override val mkk_ytbids: Set<String>
        get() = TODO("Not yet implemented")
    override val core_cc文件FA: Set<YtbRepoDItem>
        get() = TODO("Not yet implemented")
    override val video_aaa: Set<YtbRepoDItem>
        get() = TODO("Not yet implemented")
//    override val core_mp4s: Set<YtbRepoDItem>
//        get() = TODO("Not yet implemented")

    override fun refresh_save_sync() {
        TODO("Not yet implemented")
    }

    override fun reload_all() {
        TODO("Not yet implemented")
    }

    override fun dest_video_dirs(): Set<YtbRepoDItem> {
        TODO("Not yet implemented")
    }

//    override val v今日完成的总下载量: Long
//        get() = TODO("Not yet implemented")
//    override val all_yvids: Set<YtbId>
//        get() = TODO("Not yet implemented")

}