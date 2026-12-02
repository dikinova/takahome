package com.takahome.server.p33download.zetc

import com.takahome.server.p33download.service.RepoServiceBaseIfc


interface IRepoServicebaseOLD : RepoServiceBaseIfc {

//    val v今日完成的总下载量: Long


    /*
    包括mp4文件中的yvid 以及 目录中的yvid（其中有部分是下载失败的yvid）
     */
//    val all_yvids: Set<YtbId>

//    override fun all_yvids_sequence(): Sequence<String> {
//        return this.all_yvids.map { it.id }.asSequence()
//    }

    /*
        已经下载到目录之中的 良好的mp4文件。
        什么是良好的？

         */
//    val core_mp4s: Set<YtbRepoDItem>

}