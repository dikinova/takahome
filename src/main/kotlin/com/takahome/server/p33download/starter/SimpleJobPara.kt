package com.takahome.server.p33download.starter

import com.dkn.common.acommon.IToSimpleStr
import com.dkn.jvm.ccommon.WTS_
import com.takahome.server.p33download.DownloadPhraseConfig
import kotlin.time.Duration.Companion.milliseconds

interface JobParaIfc {

    val v下载总时间限制毫秒: Long
    val v下载总字节限制: Long

    val phConfig: DownloadPhraseConfig



}

class SimpleJobPara(
    //单位毫秒 总的运行时间的上限
    val timeLmt: Long,
    //单位 字节数量 总的下载数据的上限
    val sizeLmt: Long,
    override val phConfig: DownloadPhraseConfig,
) : JobParaIfc, IToSimpleStr {

    override val v下载总时间限制毫秒: Long = timeLmt
    override val v下载总字节限制: Long = sizeLmt

    override fun toSimpleStr(): String {
        return "timeLmt: ${timeLmt.milliseconds}, sizeLmt: ${sizeLmt.WTS_}"
    }

    override fun toString(): String {
        return toSimpleStr()
    }

}

data class JobResult(
    val downSize: Long,//下载的网络数据字节数
)

enum class PhraseCode {

    PhraseL,
    PhraseM,
    PhraseN
}

