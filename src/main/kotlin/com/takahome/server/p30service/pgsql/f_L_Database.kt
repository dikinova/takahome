@file:OptIn(ExperimentalAtomicApi::class)
@file:Suppress("ReplaceSizeZeroCheckWithIsEmpty")

package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.config.AppConfigJson
import com.takahome.server.p33download.etc.f_cal_Downloaded_fromSaveDir
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.jobs.inMillis
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.msg.renameToNameDropFirstChars
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import com.takahome.server.p33download.starter.app_timer_scheduler_veryslow
import generated.jooq.tables.daos.FsitemDao
import generated.jooq.tables.records.VMp4MetajsonMoreRecord
import generated.jooq.tables.references.V_MP4_METAJSON_MORE
import java.io.File
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

fun f_L_Database() {

    val fast = app_timer_scheduler_fast
    val slow = app_timer_scheduler_slow

    val verySlow = app_timer_scheduler_veryslow

    run L更新today下载数据@{

        val delay = profileValue(10, 10).minutes
        fast.scheduleWithFixedDelay(
            catchAllRunnable {
                val bs = f_cal_Downloaded_fromSaveDir()
                appCtx.repo_service_base.todayDownload.store(bs)
            },
            delay.inSeconds, delay.inSeconds, TimeUnit.SECONDS
        )


    }


    fun Duration.adjustByJobspanRatio(): Duration {
        return this.inMillis.let {
            (AppConfigJson.getEnvJobspanRatio() * it).toLong()
                .coerceAtLeast(1000 * 10)
                .milliseconds
        }
    }



    run L更新fsctt@{
        /*
        这个更新周期开始是固定30分钟。后来发现对于测试来说，过于反应迟钝。没有fsctt的有效更新，就没有solr数据。
        也许可以在5分钟之后（fsitem的数据大致是更新了），此时就可以决定这个周期是多少了。
        所以简单的修改了initRun的时间为5分钟左右。

        val initDelay=profileValue(5.minutes, 30.seconds)

         */

        val period = profileValue(30, 2).minutes.adjustByJobspanRatio()

        slow.scheduleWithFixedDelay(
            catchAllRunnable {
                AT2.recordCallback(keybase = TakaServerLogEvent.v2255_UpdateFsctt) {
                    val f114 = object : UpdateFscttF114JobIfc {}
                    f114.updateFsctt()
                }
            },
            period.inSeconds / 3, period.inSeconds, TimeUnit.SECONDS
        )

    }


    L生成视频文件@ if (false) {

        val TimeLmt = 30.minutes

        fun fjob() {

            /*
            找到分辨率超过720的文件
            生成低分辨率文件
             */

            val repo = PgSqlRepoIfc.curr
            val dsl = repo.curr_dsl()

            val endTime = AtSys_now_ms + TimeLmt.inMillis

            fun f_mp4uuid_seq(): Sequence<UUID> {
                val records = repo.curr_dsl()
                    .select(V_MP4_METAJSON_MORE.MP4_UUID)
                    .from(V_MP4_METAJSON_MORE)
                    .where(V_MP4_METAJSON_MORE.RESOLUTION_MIN.lt(480))
                    .fetchInto(VMp4MetajsonMoreRecord::class.java)
                return records.asSequence()
                    .map { it.mp4Uuid!! }
            }

            val mp4uuids = f_mp4uuid_seq().toSet()
            log_pg_b.log("step84272 find mp4uuids ${mp4uuids.size}")

            for (mp4uuid in mp4uuids) {
                val start = AtSys_now_ms
                if (start > endTime) {
                    break
                }

                lateinit var sfiList: List<SimpleFileItem>

                dsl.transaction { configuration ->
                    val dao = FsitemDao(configuration)

                    val rs = dao.fetchByMetauuid(mp4uuid)
                        .map { it.toSFI() }

                    ATAssert(rs.size in 0..1)
                    sfiList = rs
                }

                if (sfiList.size == 0) {
                    continue
                }

                val sfi = sfiList[0]

                val mp4file = sfi.path.toFile()
                if (!mp4file.exists()) {
                    appLogger.warn("warn28953 mp4file does not exist")
                    continue

                }

                val VER = "V20"
                val CODE = "r480"
                //文件名称前面添加_符号 表示是临时文件
                val tmpFile = File(
                    appDirLayout.app_index_tmp_dir,
                    "_" + "_gen_${CODE}_${VER}_mu-${sfi.metaUuid.toHexString()}_r-480.mp4"
                ).deleteIgnoreError()
                if (tmpFile.renameToNameDropFirstChars().exists()) {
                    log_pg_b.log("step84272 file exists ${sfi.metaUuid.toHexString()}")
                    continue
                }

                AT2.recordCnt(TakaServerLogEvent.v2272_GenMp4 + "_Begin")

                val r = FFMpegUtils.f_mp4_视频规范化为H264_480p_音频不变_不填充(mp4file, tmpFile)
                when {
                    r != null -> {
                        ATAssert(tmpFile.length() > 0)
                        tmpFile.renameToNameDropFirstChars()
                        AT2.recordCnt(
                            key = TakaServerLogEvent.v2272_GenMp4 + "_End",
                            msg = "${AT3.dt_str_simple_a} ${(AtSys_now_ms - start).milliseconds}"
                        )
                    }

                    else -> {
                        val msg = "step84272 ffmpeg error ${mp4file}"
                        log_pgdev_a.log(msg)
                        AT2.recordCnt(
                            key = TakaServerLogEvent.v2272_GenMp4 + "_Error",
                            msg = msg
                        )

                    }
                }

            }


        }

        val delay = profileValue(333.minutes, 2.minutes)
        //目前还控制不了这个运行时间 都放在veryslow之中运行
        verySlow.scheduleWithFixedDelay(
            catchAllRunnable {
                fjob()
            },
            delay.inSeconds / 2, delay.inSeconds, TimeUnit.SECONDS
        )


    }


}