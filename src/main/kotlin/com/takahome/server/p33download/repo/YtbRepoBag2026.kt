package com.takahome.server.p33download.repo

import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.YtbRepoDItem

class YtbRepoBag2026(
    override val yvids_mp4: Map<YtbIdJava, SimpleFileItemJava>,

    override val cc目录DV: Set<YtbRepoDItem>,

    override val cc文件FAmp4: Set<YtbRepoDItem>,

    override val yvids_ctfolder: Set<YtbIdJava>,

    /*
    通过 mp4 file 找到的所有对应的YtbMetaJson对象
     */
    val yvidToMetaJsonMap: Map<YtbIdJava, YtbMetaJson>


) : IBagHasSomeMp4 {

}