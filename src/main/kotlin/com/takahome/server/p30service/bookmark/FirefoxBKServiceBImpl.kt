package com.takahome.server.p30service.bookmark

import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.jvm.ytbtool.toYtbIdSimple
import java.io.File

class FirefoxBKServiceBImpl(
    override val file: File?,
    val userRoot: FFBookMarkItem?,
    val tagcntMap: Map<String, Int>,
    val scoreMap: Map<YtbIdSimple, Int>,
    override val ytbIds: Set<YtbIdJava>,
    private val ytbIdMap: Map<YtbIdJava, YtbIdJava>,
    private val audioSet: Set<YtbIdJava>,
    private val downloadSet: Set<YtbIdJava>,
) : FirefoxBKServiceBIfc {
    override fun checkTagAudio(yvid: YtbIdJava): Boolean {
        return audioSet.contains(yvid)
    }

    override fun checkTagDownload(yvid: YtbIdJava): Boolean {
        return downloadSet.contains(yvid)
    }

    override fun getTags(yvid: YtbIdJava): List<String> {
        return ytbIdMap[yvid]?.tmpTags ?: emptyList()
    }

    override fun getTagStar(yvid: String): Int? {
        return ytbIdMap[yvid.toYtbIdJava()]?.tmpTagStar
    }

    override fun getTagScore(yvid: YtbIdJava): Int? {
        return scoreMap[yvid.id.toYtbIdSimple()]
//        TODO("Not yet implemented")
    }

    override fun tagCnts(): List<TagCnt> {
        return tagcntMap.entries.asSequence()
            .map { TagCnt(it.key, it.value) }
            .sortedBy { it.tag }
            .toList()
    }
}