@file:Suppress("RemoveSingleExpressionStringTemplate")

package com.takahome.server.p33download.service

import com.dkn.common.acommon.*
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.scan.fetchMetadataIntoSFI
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.bcommon.random_number_str
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.dkn.jvm.ytbtool.parse_dir_parts_from_dir_name
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.FileFilterMySimple202609
import com.takahome.server.p30service.pgsql.app_logger_pgdev
import com.takahome.server.p30service.pgsql.log_pg_b
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.jobs.inMillis
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import kotlinx.serialization.Serializable
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.absoluteValue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@Serializable
data class LogItem(
    val yvid: String,
    val downok: Boolean,
    val file_mtime: Long = -1
) {
    companion object {

    }
}

interface ScanDirAndSaveInfoIfc {

    private val scanInterval: Duration
        get() {
            /*
            原来设计是，这个时间要非常注意。尽量不要超过10分钟。
            后来发现完全没有必要这么高的频率。
            todo 这个类的工作方式需要修正。下载视频成功之后 马上添加到此类buffer之中。
            内存中完全可以保存最近下载的1000个items。所以 这个保存周期 完全不需要这么高的频率。

             */
            return profileValue(30.minutes, 2.minutes)
        }

    private val file_keep_duration get() = 12.hours

    private val file_keep_number get() = 10

    private val file_keep_dir get() = appDirLayout.work_file_dir

    private val dir_yvid_log
        get() = file_keep_dir
            .let { File(it, "yvid_log") }
            .makedirsIfNotExist()


    private val FILEVER get() = "V2"
    private fun load_history() {
        /*
        仅仅需要路径信息 不需要file attr信息
         */

        L读取历史数据文件@ run {
            val files: List<File> = dir_yvid_log.listSequence_WalkAllFilesAndDirs()
                .filter {
                    it.isFile
                            && it.name.endsWith(".jsln")
                            && it.name.contains(FILEVER)
                }
                .sortedBy { it.lastModified() }
                .toList()
                .let { fs ->
                    if (fs.isEmpty()) {
                        app_logger_pgdev.warn("warn89982 empty data")
                        return@let emptyList()
                    }
//                    val a = fs[0]
//                    val b = fs.last()
                    val c = fs.maxBy { it.length() }
//                    listOf(a, b, c).distinct()
                    listOf(c).distinct()
                }

            val yvidMap = mutableMapOf<String, MutableList<LogItem>>()
            val IgnoreSpan = 60.minutes.inMillis

            val now = AtSys_now_ms
            val Ms1hour = 1.hours.inMillis
            val keepSpanStart = now - (appPara.dev_para_yvidlog_keep_span_hours * Ms1hour).toLong()
            ATAssert(keepSpanStart <= now) { "err19373" }

            for (file in files) {
                file.useLines { lines ->
                    lines.forEach { line ->
                        val ln = line.trimToNull() ?: return@forEach

                        val logItem = ktx_json_oneline
                            .decodeFromString(LogItem.serializer(), ln)

                        //mtime间隔在1个小时内的 都不用重复保存
                        val data = yvidMap.getOrPut(logItem.yvid) { mutableListOf() }
                        val inKeepSpan = logItem.file_mtime >= keepSpanStart
                        if (inKeepSpan
                            && data.find {
                                (it.file_mtime - logItem.file_mtime).absoluteValue < IgnoreSpan
                            } == null
                        ) {
                            data.add(logItem)
                        } else {
                            //ignore
                        }
                        // 处理 yvid
                    }
                }
            }

            yid_set = yvidMap.values.flatten().toSet()

            AT2.recordCnt(TakaServerLogEvent.v2266_DBSaveYidRefreshEnd, msg = "${yvidMap.size.WTS_}")
            log_pg_b.log("step76412")

        }

    }

    private fun runjob_all() {
        /*
s
         */



        L删除过期文件@ run {
            val file_keep_duration = profileValue(file_keep_duration, 30.minutes)
            val deadline = AtSys_now_ms - file_keep_duration.inMillis

            val all = dir_yvid_log.listSequence_WalkAllFilesAndDirs()
                .filter { it.isFile }
                .sortedBy { it.lastModified() }
                .toList()
            val keepa = all.takeLast(file_keep_number)
            (all.toSet() - keepa.toSet())
                .asSequence()
                .filter { it.lastModified() < deadline }
                .forEach { it.deleteIgnoreError() }

            log_pg_b.log("step34521")
        }

        val write_ids = mutableSetOf<String>()

        L保存本次数据文件@ run {
            val fname = "yvidcache_${FILEVER}_${AtSys_now_ms}_${random_number_str(4)}.jsln"
            val tfile = File(dir_yvid_log, fname)
            tfile.bufferedWriter(bufferSize = size_1KB.toInt() * 100)
                .use { writer ->
                    val itemSeq = appDirLayout.work_save_dir
                        .listSequence_WalkAllFilesAndDirs()
                        .map { it.fetchMetadataIntoSFI() }
                        .filter { (it, sfi) -> FileFilterMySimple202609.filter_sfi(it, sfi) }
                        .filter { (it, sfi) ->
                            sfi.isNormalFile
                                    && it.name.startsWith("_result_")
                                    && it.name.endsWith(".json")
                        }.mapNotNull { (file, sfi) ->
                            val yvid = parseYtbItemFromStrLine(file.absolutePath)
                                .NN("err89573")
                                .ytbid!!
                            val downok = parse_dir_parts_from_dir_name(file.parentFile.name)!!
                                .ok!!
                            val item = LogItem(yvid = yvid, downok = downok, file_mtime = file.lastModified())
                            item
                        }

                    itemSeq.forEach { item: LogItem ->
                        val ln = ktx_json_oneline.encodeToString(item)
                        writer.write(ln)
                        writer.write("\n")

                        if (write_ids.size < 1000) {
                            //仅仅作为代码校验 保留少数的数据
                            write_ids.add(item.yvid)
                        }
                    }

                }

            log_pg_b.log("step69714")
        }

        load_history()

    }


    var yid_set: Set<LogItem>


    fun service_init() {

        load_history()

        if (yid_set.isEmpty()) {
            appLogger.warn("warn87735 empty yid-set")
        }

        app_timer_scheduler_slow.scheduleWithFixedDelay(
            catchAllRunnable {
                AT2.recordCallback(keybase = TakaServerLogEvent.v2255_YvidLogWriteRead) {
                    runjob_all()
                }
            },
            scanInterval.inSeconds, scanInterval.inSeconds, TimeUnit.SECONDS
        )


    }


    /*

    内部有自己的工作线程和任务管理。

    周期的工作

        扫描目标目录，删除过期的文件。

        扫描特定的源目录 save-dir

            _result_1785385271315_[bZeL1IDM4PM].json
            从目录名称可知是否成功

            将结果保存到目标文件
            将解析出来的yvid保存到特定的日志文件之中

            work/file/yvid_log/

                yvidcache_V1_3324324234.jsln

        从目录中寻找到多个文件 读取这些文件的数据的合集

            最早1个和最晚1个，其余就是文件最大的1个。

            将结果加载到内存作为缓存
                读取结果之后 设置变量即可。很容易做到线程安全。

                这个结果将 混入到 yvid-集合之中。哪怕有幻觉，也没有关系。


    service-init

        同步的方式，完成上述的工作

        初始化线程和线程池。启动周期任务。


    完成之后，可以去掉数据库中的delete字段。
    将repo的逻辑删除功能去掉。改成物理删除。

     */
    companion object {
        lateinit var curr: ScanDirAndSaveInfoIfc
            private set

        fun build_curr(): ScanDirAndSaveInfoIfc {
            curr = object : ScanDirAndSaveInfoIfc {
                /*
                外部读取该数据。内部对数据进行定期更新。
                 */
                @Volatile
                override var yid_set: Set<LogItem> = emptySet()
            }
            return curr
        }
    }
}