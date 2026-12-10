package com.takahome.server.p30service.bookmark

import com.dkn.common.acommon.NN
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import com.takahome.server.p33download.user_data.zxxx.app_read_ffbk_file
import generated.jooq.tables.pojos.VPname
import generated.jooq.tables.references.V_PNAME
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes


data class TagCnt(val tag: String, val cnt: Int)


interface FirefoxBKServiceBIfc {
    /*
    跟 ffbk相关的服务的使用注意：
    这个类的数据是可能随时更新的。所以后来增加了wrapper 用来进行数据的自动更新

     */


    /*

     */
    val ytbIds: Set<YtbIdJava>

    /*
    对应的ffbk file
     */
    val file: File?


    /*
    如果对应的yvid在ffbk文件中存在 并且有 L-audio tag 则返回true
    否则 返回false
     */
    fun checkTagAudio(yvid: YtbIdJava): Boolean


    /*
    如果对应的yvid在ffbk文件中存在 并且有 L-downloading 返回true
    否则 返回false
     */
    fun checkTagDownload(yvid: YtbIdJava): Boolean


    /*
    返回这个yvid对应的tag列表。
    去掉重复。
    如果没有 或者bookmark中不存在 则返回空集。
     */
    fun getTags(yvid: YtbIdJava): List<String>


    /*
    返回这个yvid对应的star。
    如果不存在 则返回null
     */
    fun getTagStar(yvid: String): Int?


    /*
    score数值在 -1 - 999 之间。
    -1表示没有手动打分。 0-999是手动打分的数值。
    null表示书签中不存在该url。

     */
    fun getTagScore(yvid: YtbIdJava): Int?


    /*
    返回所有的tag的title and cnt计数。
    比如
    L-388 1234，
    L-4 123，
    L-audio 1234,
    music 2345,

     */
    fun tagCnts(): List<TagCnt>


    companion object {

        lateinit var curr: FirefoxBKServiceBIfc
            private set

        fun buildCurr(): FirefoxBKServiceBIfc {
            val servProxy = FirefoxBKServiceProxy(serv = get_FFBKServiceB())
            val period = profileValue(10.minutes, 1.minutes)
            app_timer_scheduler_fast.scheduleWithFixedDelay(
                catchAllRunnable {
                    servProxy.serv = get_FFBKServiceB()
                    curr.writeFile()
                    AT2.record_reset(
                        key = TakaServerLogEvent.v2251_FfbkYtbIds,
                        v = servProxy.ytbIds.size,
                        t = true,
                    )
                },
                period.inSeconds, period.inSeconds, TimeUnit.SECONDS
            )
            curr = servProxy
            curr.writeFile()
            return curr
        }


        private class FirefoxBKServiceProxy(
            @Volatile
            var serv: FirefoxBKServiceBIfc,
        ) : FirefoxBKServiceBIfc {
            override val ytbIds: Set<YtbIdJava> get() = serv.ytbIds
            override val file: File? get() = serv.file

            override fun checkTagAudio(yvid: YtbIdJava): Boolean {
                return serv.checkTagAudio(yvid)
            }

            override fun checkTagDownload(yvid: YtbIdJava): Boolean {
                return serv.checkTagDownload(yvid)
            }

            override fun getTags(yvid: YtbIdJava): List<String> {
                return serv.getTags(yvid)
            }

            override fun getTagStar(yvid: String): Int? {
                return serv.getTagStar(yvid)
            }

            override fun getTagScore(yvid: YtbIdJava): Int? {
                return serv.getTagScore(yvid)
            }

            override fun tagCnts(): List<TagCnt> {
                return serv.tagCnts()
            }

        }

    }

}


private fun get_FFBKServiceB(): FirefoxBKServiceBIfc {
    val us = appCtx.userdata_service
    val usconf = us.user_config()
    val bkfile = UserDataServiceIfc.app_read_ffbk_file()
        .NN("err42093")

    val ffbk_servb: FirefoxBKServiceBIfc = parseFirefoxBookmark(
        para = object : FirefoxBookmarkParserParaIfc {
            override val firefoxBookmarkFile: File = bkfile
            override val excludeByTags: Set<String> = usconf.firefox_ignore_tags
            override val downloadingTags: Set<String> = usconf.firefox_download_tags
            override val rootTitle: String = usconf.bookmarkRoot
        },
        userStar = appPara.sys_para_span_star_default
    )

    return ffbk_servb
}


fun FirefoxBKServiceBIfc.writeFile() {

    val inst = appEnvInstance
    val ofile = File(appDirLayout.app_index_publicInfo_dir, "$inst-ffbk.txt")


    /*
    没有下载 NA
    完成下载（存在至少一个正常的mp4文件） NB
    其他 NC

     */
    val _ytbids: Set<YtbIdJava> = ytbIds

    val pns: List<VPname> = run {
        val pgrepo = PgSqlRepoIfc.curr
        val r = pgrepo.curr_dsl()
            .select(V_PNAME.YTBID, V_PNAME.DOWNOK)
            .from(V_PNAME)
//            .selectFrom(V_PNAME)
            .fetchInto(VPname::class.java)
//        r.asSequence()
        r
    }

    fun vpns(): Sequence<VPname> = pns.asSequence()
    fun vpnsNA() = _ytbids - vpns().map { it.ytbid!!.toYtbIdJava() }.toSet()
    fun vpnsNB() = vpns()
        .filter { it.downok!! }
        .map { it.ytbid!!.toYtbIdJava() }
        .filter { it in _ytbids }
        .toSet()

    val NA = vpnsNA()
    val NB = vpnsNB()
    val NC = _ytbids - NA - NB


    fun scoreCnt(): Sequence<String> {
        val r = _ytbids.asSequence()
            .map {
                val score = getTagScore(it).NN("err66035")
                Pair(score, it)
            }
            .groupBy({ it.first }, { it.second })
            .asSequence()
            .sortedBy { it.key }
            .map { "score:${it.key} cnt:${it.value.size}" }
        return r
    }


    fun tagcntstr() = tagCnts().asSequence()
        .sortedBy { it.tag }
        .map { "${it.tag} ${it.cnt}" }
        .joinToString("\n")

    val ctt = """
        
gen ${AT3.dt_str_simple_a}      

ffbk文件名称？ 
${file?.name}
        
L1-L5各有多少个?

各有多少个没有下载 已经下载 完成下载的？
没有下载NA ${NA.size}
完成下载NB ${NB.size}
其他NC ${NC.size}

有哪些tag 每个tag的元素有多少个？

tag music有多少个        

tags cnt
${tagcntstr()}

score cnt
${scoreCnt().joinToString("\n")}

        
        
    """.trimIndent().trim()

    ofile.writeText(ctt)


}

