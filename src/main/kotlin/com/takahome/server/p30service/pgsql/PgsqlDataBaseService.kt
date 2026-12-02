@file:OptIn(ExperimentalAtomicApi::class)
@file:Suppress("ReplaceSizeZeroCheckWithIsEmpty")

package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.FsitemColumnsType
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.MyDBBoolean
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.etc.f_cal_Downloaded_fromSaveDir
import com.takahome.server.p33download.jobs.CatchAllRunnable.Companion.catchAllRunnable
import com.takahome.server.p33download.jobs.IMyWrapper
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.service.ScanDirAndSaveInfoIfc
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import com.takahome.server.p33download.starter.app_timer_scheduler_veryslow
import com.takahome.server.p33download.zetc.MyLoggingThreadFactory
import com.takahome.server.p35parser.JobRunnerSimpleA
import com.takahome.server.p35parser.etc.etc03.f_generate_soft_links
import com.takahome.server.p35parser.etc.etc03.f_time_TodayZero_EpochMillis
import generated.jooq.tables.pojos.Fsitem
import generated.jooq.tables.pojos.VYtbid
import generated.jooq.tables.references.V_YTBID
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds


interface InitCommonParaIfc {
    val startDownloader: Boolean

    val startJobs: Boolean get() = true


    companion object {
        val allfalse = object : InitCommonParaIfc {
            override val startDownloader: Boolean
                get() = false

        }
    }
}


class PgsqlDataBaseService(val repo: PgSqlRepoIfc) : DatabaseServiceIfc {


    lateinit var save_dbrunner: JobRunnerSimpleA
    var save_dbrunner_inited = false
    lateinit var repo_dbrunner: JobRunnerSimpleA


    private fun service_init(para: InitCommonParaIfc) {
        /*
        设置 todaydownload的初始化的数值


         */


        //-----------
        _demo_ytbids = f_demo_yvids_()
        run L周期更新demo_ytbids@{
            val period = profileValue(5, 2).minutes
            app_timer_scheduler_fast.scheduleWithFixedDelay(
                catchAllRunnable {
                    _demo_ytbids = f_demo_yvids_()

                },
                period.inSeconds, period.inSeconds, TimeUnit.SECONDS
            )
        }


        when {
            !para.startDownloader -> {
                return
            }

            else -> {
                //continue
            }
        }


        log_pg_b.log("step51644")
        ScanDirAndSaveInfoIfc.build_curr().service_init()

        log_pg_b.log("step63569")

        if (!app_is_prod && appPara.dev_para_clear_db_when_start) {
            repo.dev_delete_pysical_allfiles()
            ATAssert(repo.count_table_fsitem() == 0) { "err57406" }
            ATAssert(repo.count_table_fsctt() == 0) { "err93889" }
        }

        save_dbrunner = JobRunnerSimpleA(
            debounceDuration = profileValue(5, 1).minutes// if (app_is_prod) 5.minutes else 1.minutes
        ).apply {
            if (false) {
                val _executor = Executors.newScheduledThreadPool(
                    1,
                    MyLoggingThreadFactory()
                )
            }

            val period = profileValue(30, 3).minutes
            start(
                logger = app_logger_pgdev,
                executor = app_timer_scheduler_fast,
                delay = period,
                period = period,
                job = { para ->
                    IMyWrapper.wrap(
                        key = "F100_save_job",
                        errDuration = 44.seconds,
                        reThrow = false,
                    ) {
                        F100_save_job(para)

                    } ?: ""
                }
            )
        }
        save_dbrunner_inited = true

        repo_dbrunner = JobRunnerSimpleA(
            debounceDuration = profileValue(30, 1).minutes// if (app_is_prod) 30.minutes else 1.minutes
        ).apply {
            val repo_job = { para: String ->
                IMyWrapper.wrap(
                    key = "F110_repo_job",
                    errDuration = 11.minutes,
                    reThrow = false,
                ) {
                    F110_repo_job(para)

                } ?: ""
            }

            start(
                logger = app_logger_pgdev,
                executor = app_timer_scheduler_slow,
                delay = profileValue(66, 1).minutes,// if (app_is_prod) 5.minutes else 1.minutes,
                period = profileValue(66, 1).minutes,//if (app_is_prod) 3.minutes else 1.minutes,
                job = repo_job
            )
        }

        log_pg_b.log("step59079")

        save_dbrunner.runSync("")

        log_pg_b.log("step59079")

        val cmda = ktx_json_oneline.encodeToString(
            MyJobPara.jobpara_jump_gatefile
        )

        when {
            repo.count_table_fsitem() < 1 -> {
                repo_dbrunner.runSync(cmda)
            }

            else -> {
                repo_dbrunner.runAsync(cmda)
            }
        }


        run {

            run L周期调度file_video_yvid_links@{
                val delay = profileValue(30.minutes, 5.minutes)
                val period = profileValue(300.minutes, 10.minutes)
                app_timer_scheduler_veryslow.scheduleWithFixedDelay(
                    catchAllRunnable {
                        AT2.recordCallback(TakaServerLogEvent.v2270_FileVideoSoftLinks) {
                            f_generate_soft_links()
                        }
                    },
                    delay.inSeconds, period.inSeconds, TimeUnit.SECONDS
                )

            }

            run L周期调度目录数据扫描检查@{
                val delay = profileValue(22.minutes, 5.minutes)
                val period = profileValue(300.minutes, 10.minutes)
                app_timer_scheduler_veryslow.scheduleWithFixedDelay(
                    catchAllRunnable {
                        AT2.recordCallback(TakaServerLogEvent.v2269_CheckVideoDir) {
                            /*
                            运行一次大概30分钟。
                             */
                            CheckVideoDir_fs_fsitem_pnames()
                        }
                    },
                    delay.inSeconds, period.inSeconds, TimeUnit.SECONDS
                )

            }

        }

        log_pg_b.log("step18385")

        todayDownload_.store(f_cal_Downloaded_fromSaveDir())

        log_pg_b.log("step71225")


    }

    fun ftodaydownload_from_db(): Long {
        val startms = f_time_TodayZero_EpochMillis()
        var sum = 0L
        repo.list_TblFsitem_callback_basic_a() { fsitem, _ ->
            if (fsitem.mtime!!.toEpochMillis_() >= startms) {
                sum += fsitem.length!!
            }
            true
        }
        return sum
    }

    override fun all_yvids_sequence(): List<String> {
        val a = all_yvids_from_database().join_dir_SAVE_yidset()
        val b = appCtx.devTmpExcdYvidSet.asSequence().map { it.id }
        /*
        如果环境变量存在 则需要
         */
        return (a + b).toList()
    }

    override fun all_yvids_from_database(): Sequence<String> {
        /*
       要求较高性能
       select ytbid
       from fsitem
        */
        //简化写法 理论上可以优化 只需要1列 yvid即可。不需要where orderby
        val ids = mutableSetOf<String>()
        PgSqlRepoIfc.select_batch_TblFsitem_basic_a(
            dsl = repo.curr_dsl(),
            columnsType = FsitemColumnsType.only_ytbid,
            repoType = null,
            orderBy = false,
            batchSize = 100_000,
        ) { fsi ->
            ids.add(fsi.ytbid.NN("err51032"))
            MyDBBoolean(true)
        }

        return ids.asSequence()//.asSequence()//.join_dir_SAVE_yidset()
    }


    private val todayDownload_: AtomicLong = AtomicLong(0)

    override val thisSpanDownload: AtomicLong = AtomicLong(0)

    override val todayDownload: AtomicLong
        get() {
            return todayDownload_
        }

    override fun refresh_save_sync() {
        if (save_dbrunner_inited) {
            save_dbrunner.runSync("")
        }

    }

    override fun core_mp4s_sfi(limitSize: Int): Sequence<SimpleFileItem> {
        require(limitSize >= 0)
        /*
        可以优化 仅仅获取mp4 数据行
         */
        val limitSize = if (limitSize == 0) Int.MAX_VALUE else limitSize

        val sfis = mutableListOf<SimpleFileItem>()
        val batchSize = minOf(1000, limitSize)

        repo.list_TblFsitem_callback_basic_a(
            batchSize = batchSize
        ) { fsi, _ ->

            val r = when {
                sfis.size >= limitSize -> false

                else -> {
                    when {
                        fsi.ext.NN("err29536") != ext_mp4 -> {

                        }

                        else -> {
                            val sfi = fsi.toSFI()
                            sfis.add(sfi)
                        }
                    }
                    true
                }

            }

            r

        }

        return sfis.asSequence()
    }

    fun Sequence<String>.join_dir_SAVE_yidset(): Sequence<String> {
        return this + scaner_dir_SAVE.yid_set.asSequence().map { it.yvid }
    }

    override fun MP4ids_ids(limitSize: Int): Sequence<String> {
        val dbyids = core_mp4s_sfi(limitSize).map { it.ytb_ytbid!! }
        return dbyids
    }

    override fun list_cttdir_names(): Sequence<String> {
        /*
        简单实现。可以进一步优化。
        原来还读取数据库。感觉太麻烦了，增加db的数据量。
        改成，直接从save-dir扫描，获得所有目录名称。没有数据就返回空集。
         */
        var VER = 2
        when (VER) {
            2 -> {
                return appDirLayout.work_save_dir
                    .listSequence_WalkAllFilesAndDirs()
                    .filter { it.isDirectory }
                    .map { it.name }


            }

            1 -> {
                val dirnames = mutableSetOf<String>()
                repo.list_TblFsitem_callback_basic_a { fsi: Fsitem, _ ->
                    val name = fsi.toPathStrValue().toFile().parentFile!!.name
                    dirnames.add(name)
                }
                return dirnames.asSequence()
            }

            else -> AT3.never()
        }

    }

    val scaner_dir_SAVE: ScanDirAndSaveInfoIfc get() = ScanDirAndSaveInfoIfc.curr

    override fun refresh_repo_dir_async() {
        val cmda = ktx_json_oneline.encodeToString(
            MyJobPara.jobpara_jump_gatefile
        )
        repo_dbrunner.runAsync(cmda)
    }


    private fun f_demo_yvids_(): List<YtbIdJava> {
        val ypojos = repo.curr_dsl()
            .selectFrom(V_YTBID)
            .limit(20)
            .fetchInto(VYtbid::class.java)

        return ypojos.map { it.ytbid!!.toYtbIdJava() }


    }

    @Volatile
    private var _demo_ytbids: List<YtbIdJava> = emptyList()

    override fun demo_yvids(): List<String> {
        return _demo_ytbids.map { it.id }

    }

    companion object {

        /*
        kotlin中 一个lateinit var  希望是final 是否可以表达
         */
        @Volatile
        lateinit var curr: DatabaseServiceIfc
            private set

        val curr_initialized get() = ::curr.isInitialized

        fun build_curr(para: InitCommonParaIfc) {
            check(::curr.isInitialized.not()) { "err36895" }
            val repo = PgSqlRepoIfc.curr
            val s = PgsqlDataBaseService(repo)
            s.service_init(para)
            curr = s
        }
    }

}


fun Long.toOffsetDateTime(): OffsetDateTime {
    return OffsetDateTime.ofInstant(
        Instant.ofEpochMilli(this),
        ZoneOffset.UTC
    )
}

fun OffsetDateTime.toEpochMillis_(): Long {
    return toInstant().toEpochMilli()
}