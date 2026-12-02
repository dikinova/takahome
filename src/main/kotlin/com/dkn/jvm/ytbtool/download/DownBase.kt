package com.dkn.jvm.ytbtool.download

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.log_debug
import com.dkn.common.acommon.log_warn
import com.dkn.jvm.bcommon.dk_ignore_exception
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.dkn.jvm.ytbtool.YtbInfoJsonJava
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.fasterxml.jackson.module.kotlin.convertValue
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
data class PQueryListItem(
    val id: String,
    val webpage_url: String = "",
    var channel_id: String = "",
    val channel_url: String = "",
    val channel: String = "",
//    可能title也是没有内容的？
    val title: String = "",
) {

    /*
    保留原始的下载指令的输出行内容
     */
    var output_line: String = ""

    fun check(): Boolean {
        val ok = id.isNotEmpty()
                && channel_id.isNotEmpty()
                && channel.isNotEmpty()
        return ok
    }

    companion object {
        val ParFmt =
            "id=%(id)s, webpage_url=%(webpage_url)s, channel_id=%(channel_id)s, channel=%(channel)s, channel_url=%(channel_url)s, title=%(title)s"

        val PartN = 6

        fun parse_item(ln: String): PQueryListItem? =
            dk_ignore_exception(
                msg = ln, loge = logOLD.atWarn(),
            ) {

                assert(ln.isNotEmpty())
                logOLD.trace("step16141 $ln")

                val version = 1
                when (version) {
                    0 -> {
                        assert("1,2,3".split(",", limit = 2)[1] == "2,3")

                        val lmap: Map<String, String> = ln.split(",", limit = PartN)
                            .associate {
                                val (k, v) = it.split("=", limit = 2)
                                    .map { it.trim() }
                                Pair(k, v)
                            }

                        val mapper = jacksonObjectMapper()
                        val user: PQueryListItem = mapper.convertValue(lmap)
                        return@dk_ignore_exception user
                    }

                    1 -> {
                        /*
2026-03-21 22:34:55.091 INFO  [com.takahome.installer.main] foo - step41766 ln:WARNING: [youtube:tab] YouTube said: This playlist type is unviewable.

                         */
                        val tpt_length = "WARNING: [youtube:tab] YouTube said".length
                        val tptkey = "[youtube:tab]"

                        when {
                            ln.trim().take(tpt_length).contains(tptkey) -> {
                                log_warn("step11969 parse item bad. ln:$ln")
                                return@dk_ignore_exception null
                            }

                            else -> {

                                log_debug("step41766 ln:$ln")
                                val r = ktx_json_oneline.decodeFromString<PQueryListItem>(ln)
                                r.output_line = ln
                                return@dk_ignore_exception r
                            }
                        }

                    }

                    else -> AT3.never()
                }


            }.first


    }

}


data class VFileItem(val sfile: SimpleFileItemJava, val ytbid: String) {
    var tmp_yri: YtbRepoDItem? = null
    var tmp_info: YtbInfoJsonJava? = null

    var tmp_jkj_ratio: Double = -1.0
    var tmp_jkj_dur_clip: Long = -1
    var tmp_jkj_dur_original: Long = -1
    var tmp_jkj_fname: String? = null
    var tmp_idx: Int = -1

    fun to_simplestr(): String {
        return "ytbid:$ytbid dur_original:$tmp_jkj_dur_original trimto:$tmp_jkj_dur_clip ratio:$tmp_jkj_ratio fname:${sfile.name}"
    }
}


val cmdRunnerDefault by lazy { CmdRunnerIfc.defaultCmdRunner }

val ytb_fname_maxbytes: Int
    get() {
        //最好是偶数
        return 160
    }