package com.dkn.jvm.ytbtool

import com.dkn.common.acommon.channel_title_lmt
import com.dkn.common.acommon.reg_spaces
import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import com.dkn.common.acommon.trimToNull
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert

fun String.parse_CListMD_to_channel_pairs_simple_b(): List<YtbChannelInfo> {
    /*
UCxxxx,xxxxx
    title是必须的

cid=xxx,cname=xxxx,...atid=xxxx
    atid不是必须的

     */
    val r: List<YtbChannelInfo> = this.trimIndent()
        .splitLinesSimple2025aTextPreprocessor()
        .map { ln ->

            when {
                ln.startsWith("UC") -> {
                    val sp = ln.split(",", limit = 2).map { it.trim() }
                    val cname: String = if (sp.size == 1) "" else sp[1]
                    ATAssert(cname.isNotBlank()) { "err74938 cname is empty. $ln" }
                    YtbChannelInfo(
                        id = sp[0],
                        title = cname,
                        atid = null,
                    )
                }

                ln.startsWith("cid=") -> {
                    val pm = ln.split(",")
                        .mapNotNull { it.trimToNull() }
                        .associate { lp ->
                            val (k, v) = lp.split("=", limit = 2)
                            k to v
                        }

                    YtbChannelInfo(
                        id = pm["cid"]!!,
                        title = pm["cname"]!!,
                        atid = pm["atid"],
                    )

                }

                else -> AT3.never("err90506 bad. line:$ln")
            }
        }
        .onEach {
            it.title = it.title.to_normalized_filename_v2026()
                .replace(reg_spaces, "")
                .take(channel_title_lmt)

            it.check_a()
        }

    return r

}