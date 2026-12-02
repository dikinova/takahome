package com.takahome.server.p35parser

import com.dkn.common.acommon.*
import com.dkn.jvm.bcommon.thread_sleep
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.parse_to_ytb_item
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.web.compo.compo_video_card
import com.takahome.server.p30service.web.html.IGenCtx
import com.takahome.server.p35parser.solr.IVideoSearchDoc
import com.takahome.server.p35parser.solr.MyLuQueryEval
import com.takahome.server.p35parser.solr.SearchParserDemo3
//import com.takahome.server.p35parser.solr.test_old.IVideoSearchDoc
//import com.takahome.server.p35parser.solr.test_old.MyLuQueryEval
import com.typesafe.config.ConfigFactory
import io.ktor.util.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.hocon.Hocon
import org.apache.lucene.queryparser.classic.QueryParser
import java.io.File
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.seconds


@Serializable
class MyQueryJson(
    val yvids: String? = null,
    val query: String? = null,
) {
    /*

 hocon格式

# 这是单行注释，完全支持！
// 这种注释也可以

server {
  host = localhost  # 字符串不需要加引号
  port = 8080       # 换行即隔开，末尾无需逗号
}

database {
  # 变量引用：直接复用上面的 server 节点
  url = "jdbc:mysql://"${server.host}":3306/mydb"

  # 三引号原生多行文本，不需要 \n 转义！
  description = """
  This is a
  multi-line
  text.
  """
}

     */

    companion object {

    }

}

@OptIn(ExperimentalAtomicApi::class)
class WebService2 {

    private var sfij: Map<YtbIdJava, YtbMetaJson> = emptyMap()


    val sfij_size get() = sfij.size

    @Synchronized
    fun updateSFIJ(sfij: List<YtbMetaJson>) {
        /*
        更新缓存数据。该数据将对外提供web服务。

         */
        this.sfij = sfij.associateBy { it.yvid!!.toYtbIdJava() }//  .map { it.yvid!!.toYtbID() to it }.toMap()

        LCheck@ run {
            assert(this.sfij.values.all { it.ytb_info_json != null }) { "err60559" }
        }

    }

    @Synchronized
    fun getYMJById(id: YtbIdJava): YtbMetaJson? {
        return this.sfij[id]
    }

    val started = AtomicBoolean(false)

    fun start_loop_search_demo() {
        /*
        启动一个线程
        每隔5秒钟 检查文件
        如果发现 /mnt/q/tmpx/xx.query.json文件发生变更
        则执行查询，将结果保存到
        /ytb_video/tmp/xx.query.json.md文件之中。


        hocon格式

        query = """


        """

query自动搜索目录:

        */


        val map_file_mtime = mutableMapOf<File, Long>()

        fun loop() {

//            assert(started.load().not()) { "err87475" }

            AT2.assert_(query_dir_demo.exists() && query_dir_demo.isDirectory) { "warn18604" }


//            AT2.record_cnt(MyServerLogEvent.v2200_QueryLoopStart)
            if (sfij.isEmpty()) {
                AT2.recordCnt(TakaServerLogEvent.v2218_QueryLoopEmpty)
                return
            }
            val files: List<File> = query_dir_demo.listFilesAsList()
                .filter { it.name.endsWith(".query.hocon") }

            val qfiles: List<File> = files.filter { it.lastModified() > (map_file_mtime[it] ?: 0) }

            files.forEach { map_file_mtime[it] = it.lastModified() }

            qfiles.forEach { qfile ->

                // 1. 使用 Typesafe Config 解析 HOCON
                val config = ConfigFactory.parseString(qfile.readText())
                val qobj: MyQueryJson = Hocon.decodeFromConfig(MyQueryJson.serializer(), config)

                fun String.escape() = QueryParser.escape(this)

                val qstr: String = when {
                    qobj.yvids?.trimToNull() != null -> {
                        qobj.yvids!!.trim().splitLinesSimple2025aTextPreprocessor()
                            .mapNotNull { it.parse_to_ytb_item()?.ytbid?.toYtbIdJava() }
                            .let { yids ->
                                yids.map { "yvid:${it.id.escape()}" }
                                    .joinToString(" OR ")
                            }
                    }

                    else -> qobj.query!!
                }

                val tts = query_videos(qstr).map { ymj ->
                    compo_video_card(ymj.yvid!!.toYtbIdJava(), IGenCtx.all_false_a)
                }
                val dtstr = AT3.dt_datetime_str_logger(noColon = true)
                val fdir = File("${app_index_video_path}/tmp/query/${qfile.name}_$dtstr.html")
                fdir.parentFile.mkdirs()

                val ofile = fdir// File(fdir, "readme.md")
                ofile.writeText("")

                tts.forEach { tt ->
                    ofile.appendText(tt)
                    ofile.appendText("\n")
                }

                ofile.appendText("query: ${qstr.escapeHTML()}")

            }

            if (qfiles.isNotEmpty()) {
                AT2.recordCnt(TakaServerLogEvent.v2218_QueryLoopNotEmpty).log_info()
            } else {
                AT2.recordCnt(TakaServerLogEvent.v2218_QueryLoopEmpty)
            }

//            AT2.record_cnt(MyServerLogEvent.v2201_QueryLoopEnd).log_info()

        }

        thread(start = true, isDaemon = true) {
            while (true) {
                runCatching { loop() }.onFailure { dkn_log_error(it) }
                thread_sleep(5.seconds)
            }
        }

        started.store(true)
    }


    fun query_videos(queryStr: String): List<YtbMetaJson> {
        log_info("step99107 querystr: $queryStr")


        fun String.clean规范化(): String {
            return this.trim().lines()
                .map { it.trim() }
                .filter { !it.startsWith("#") && !it.startsWith("//") }
                .joinToString("\n")
        }

        /*
            缺省按照 mtime 升序排列
             */
        val MaxN = 1000
        val query = SearchParserDemo3.getLuceneQuery10(queryStr.clean规范化())
        val qeval = object : MyLuQueryEval {}

        val sfij = this.sfij.values.asSequence()

        val ods = sfij//.asSequence()
            .filter { sfi: YtbMetaJson ->
                val doc = object : IVideoSearchDoc {
                    override val id: String
                        get() = sfi.ytb_info_json!!.id
                    override val title: String
                        get() = sfi.ytb_info_json!!.title
                    override val tags: List<String>
                        get() = TODO("Not yet implemented")
                    override val yvid: YtbIdJava = sfi.yvid!!.toYtbIdJava()
                    override val chanid: YtbIdJava? = sfi.ytb_info_json.NN("err36976").channel_id!!.toYtbIdJava()
                }
                qeval.eval(query, doc)
            }
            .sortedBy { it.sjij_mtime() }
            .take(MaxN)
            .toList()

        return ods

    }


    fun gen_test_simple01() {
        /*
        根据某个条件 eval求解出合适的结果 然后保存到特定文件。

SearchParserDemo3

         */

        val ids = """
            
(        
yvid:XWKLqUjR6UI OR
yvid:vxXJL2HgS_A OR
yvid:Rl_ues8G5Hc OR
yvid:XJPJjMNLZno OR
yvid:ZhGuQFrFdq8 OR
yvid:GYevAzSMbJA OR
yvid:QZTVZdo9AOU      
) OR
 
//ypid:PLQpUuQlEGfDg8_80G65fA9eXbO2jwNl6J OR

(
chanid:UC3AeXGhuw3clnWa2Awb7PnQ OR
chanid:UCcabrECSYGJo_wMHeFFAROQ OR
chanid:UC3CyLGv6U7vdWg-BEOefbGw OR
chanid:UCH4nweZvu29up-fHmG19ZyA OR
chanid:UC3AeXGhuw3clnWa2Awb7PnQ OR
chanid:UCBD69nZPJRjgJ1QxJ2TCHVw OR
chanid:UCAPQ1Je5zwacpnoEU0dfDJw OR
chanid:UC2PfMJ_Ll5P7wqGqmPH1aDQ OR
chanid:UCDObXWvXCTo-JIinnv99Gxg OR
chanid:UCCrXeokNlAkHIP9ENy7wuIg 
)

           
            
        """.trim()

        val queryStr = ids//ids.map { "yvid:$it" }.joinToString(" OR ")

        val tts = query_videos(queryStr).map { ymj ->
            compo_video_card(ymj.yvid!!.toYtbIdJava(), IGenCtx.all_false_a)
        }

        val dtstr = AT3.dt_datetime_str_logger(noColon = true)

        val fdir = File("${app_index_video_path}/tmp/gen_test_simple01/readme.md")
        fdir.parentFile.mkdirs()

        val ofile = fdir// File(fdir, "readme.md")
        ofile.writeText("")

        tts.forEach { tt ->
            ofile.appendText(tt)
            ofile.appendText("\n")
        }

        ofile.appendText(dtstr.escapeHTML())


    }

    companion object {
        val curr = WebService2()

        val query_dir_demo = File("/mnt/q/tmpx")


    }

}


object SearchDemoStr {
    val demo01 = """
        
(        
yvid:XWKLqUjR6UI OR
yvid:vxXJL2HgS_A OR
yvid:Rl_ues8G5Hc OR
yvid:XJPJjMNLZno OR
yvid:ZhGuQFrFdq8 OR
yvid:GYevAzSMbJA OR
yvid:QZTVZdo9AOU      
)         
        
    """.trimIndent().trim()
}


fun YtbMetaJson.sjij_mtime() = this.tmpSFIJ_N.mtime


