package com.takahome.server.p33download.repo

import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbRepoDItem

interface IBagHasSomeMp4 {
    /*
    来自mp4文件的数据
    是视频id的集合
     */
//    val yvids_mp4: Set<YtbId>
    val yvids_mp4: Map<YtbIdJava, SimpleFileItemJava>


    /*
    来自ct-xxxx folder之中数据
    是视频id的集合
     */
    val yvids_ctfolder: Set<YtbIdJava>
    val cc文件FAmp4: Set<YtbRepoDItem>

    val cc目录DV: Set<YtbRepoDItem>


}