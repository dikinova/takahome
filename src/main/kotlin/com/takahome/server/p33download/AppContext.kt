@file:Suppress("PropertyName", "FunctionName", "ObjectPropertyName")
@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download


import com.dkn.common.acommon.EStartLevel
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.log_warn
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.server.etc.dateToEpochMillis
import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.download.cmdRunnerDefault
import com.dkn.z_taka_etc1.p42etc.IRepoServiceC
import com.takahome.installer.InstallAppIfc.Companion.RunLevel10_INIT
import com.takahome.server.jcommon.memory.JvmMemoryMonitor
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.pgsql.DatabaseServiceIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p30service.pgsql.PgsqlDataBaseService
import com.takahome.server.p33download.config.AppConfigJson
import com.takahome.server.p33download.config.AppConfigJson.Companion.config_json_pretty
import com.takahome.server.p33download.pojo.ChanId
import com.takahome.server.p33download.redis.AppRedisConfig
import com.takahome.server.p33download.redis.HasRedisClientIfc
import com.takahome.server.p33download.service.RepoServiceBaseIfc
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import com.takahome.server.p33download.starter.app_timer_scheduler_veryslow
import com.takahome.server.p33download.user_data.config.UserConfigJson
import com.takahome.server.p33download.user_data.zqd.app_ssh_params
import com.takahome.server.p33download.zetc.IRepoServiceOLD
import generated.jooq.tables.references.FSITEM
import io.github.reactivecircus.cache4k.Cache
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.redisson.api.RedissonClient
import java.io.File
import java.time.Duration
import java.util.*
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds


class AppContext(
    val fetch_files_url: String?,
    val READ_FileSystem_HEAVY: ReentrantLock = ReentrantLock(),
    val runLevel: AtomicInt = AtomicInt(RunLevel10_INIT),

    val state: TakaAppState = TakaAppState(),
) : HasRedisClientIfc {

    init {
        appctx_init()
    }


    val cmdRunner get() = cmdRunnerDefault

    val corIoScope get() = AT3.corIoScope

    lateinit var monitor: JvmMemoryMonitor

    private fun appctx_init() {

        monitor = JvmMemoryMonitor()

        val memoryReport = 1.minutes
        // 启动监控
        monitor.startMonitoring(
            scope = AT3.corIoScope,
            collectIntervalSeconds = 1,  // 每秒采集一次
            reportIntervalSeconds = memoryReport.inWholeSeconds,   // 每5分钟报告一次
            verbose = false              // 不详细输出每次采集（减少日志）
        )

    }


    val appPara: AppConfigJson get() = getAppPara()

    @Volatile
    var devTmpExcdYvidSet: Set<YtbIdSimple> = setOf()


//    @Volatile
//    private var _table_fsitem_count: Int = -1

    private val _cnts_map = mutableMapOf<String, Long>()


    val tableFsitemCount: Long
        get() {
            val ia = object : GetValueIfc {
                override val key: String = "tableFsitemCount"
                override fun value(): Long {
                    return PgSqlRepoIfc.curr.count_table_fsitem().toLong()
                }
            }
            return readFastCacheSimpleA(_cnts_map, ia)
        }

    val tableFscttCount: Long
        get() {
            val ia = object : GetValueIfc {
                override val key: String = "tableFscttCount"
                override fun value(): Long {
                    return PgSqlRepoIfc.curr.count_table_fsctt().toLong()
                }
            }
            return readFastCacheSimpleA(_cnts_map, ia)
        }


    //    @Volatile
//    private var _table_fsitem_mp4_count: Int = -1
    val tableFsitemMp4Count: Long
        get() {
            val ia = object : GetValueIfc {
                override val key: String = "tableFsitemMp4Count"
                override fun value(): Long {
                    val dsl = PgSqlRepoIfc.curr.curr_dsl()
                    val r = dsl.fetchCount(FSITEM, FSITEM.EXT.eq(ext_mp4))
                    return r.toLong()
                }
            }

            return readFastCacheSimpleA(_cnts_map, ia)

        }


    val user_para: UserConfigJson
        get() {
            return userdata_service.user_para

        }

    /*
    最后成功下载视频的时间戳。
     */
    val last_success_video_timestamp: AtomicLong = AtomicLong(0)

    val repo_service_old: IRepoServiceOLD
        get() {
            check(appPara.dev_para_run_parser) { "err74473 parser not start" }
            return IRepoServiceOLD.curr
        }

    val repo_service_base: RepoServiceBaseIfc get() = PgsqlDataBaseService.curr

    val repo_service: DatabaseServiceIfc get() = PgsqlDataBaseService.curr

    @Deprecated("")
    val repo_service3: IRepoServiceC get() = AT3.never()

    @Deprecated("")
    val repo_service22: IRepoServiceOLD get() = AT3.never()

    val userdata_service: UserDataServiceIfc
        get() {
            return UserDataServiceIfc._curr
        }


    val allow_video_download: Boolean = true

    val loop_dummy_wait: Duration
        get() {
            /*
            这个主要临时使用。用来降低每个loop的运用频率。
            比如下载功能失效的时候，
             */
            return when {
                allow_video_download -> Duration.ofMinutes(10)
                else -> Duration.ofMinutes(60 * 3)
            }
        }

    val vTodayDownloaded: Long get() = repo_service_base.todayDownload.load()


    val envInstance: String get() = appEnvInstance

    val dev100_datetimelimit: Long
        get() {
            return when {
                app_is_prod -> {
                    dateToEpochMillis("2024-12-31")

                }

                else -> {
                    dateToEpochMillis("2026-12-31")

                }
            }
        }

    private val _redisClient by lazy {
        AppRedisConfig.buildRedissonClient(appPara.redis)
    }

    override val redisClient: RedissonClient get() = _redisClient

    val redisHostKey: String
        get() {
            val pa = appPara.redis.url
            val pb = app_ssh_params?.host ?: appEnvInstance
            return "$pa-$pb"
        }


    val timer_schedulers_all: List<ScheduledExecutorService>
        get() {
            val ss = listOf(
                app_timer_scheduler_fast,
                app_timer_scheduler_slow,
                app_timer_scheduler_veryslow
            )
            return ss
        }


    fun stop_all_schedulers() {

        timer_schedulers_all.forEach { it.shutdown() }
//        app_timer_scheduler_fast.shutdown()
    }

    private val videoItemId = kotlin.concurrent.atomics.AtomicLong(0)

    @Synchronized
    fun videoPutDLItem(item: DownloadItem) {
        /*
        如果是，在 Java 中推薦使用 ArrayDeque，它適合實現 FIFO 隊列，通常比 LinkedList 更高效。
            // 入隊：從尾部添加
            queue.offer("A");
            queue.offer("B");
            queue.offer("C");

            // 出隊：從頭部取出
            String item = queue.poll(); // A
            String item2 = queue.poll(); // B

            // 查看隊首，但不移除
            String head = queue.peek(); // C
         */
        val LMT = 100
        item.gid = videoItemId.fetchAndIncrement()
        dlItems.offer(item)

        run {

            val str = videoPrintDLItem()
                .asSequence()
                .map { it.toSimpleStr() }
//                .joinToString("\n")

            state.ytdlp_video_history = str.toList()
        }

        while (dlItems.size > LMT) {
            dlItems.poll()
        }
    }

    @Synchronized
    private fun videoPrintDLItem(n: Int = 10): List<DownloadItem> {
        return getLastN(dlItems, n = n)
    }

    private val dlItems: ArrayDeque<DownloadItem> = ArrayDeque()


    companion object {
        lateinit var _current: AppContext





        @Volatile
        private var _app_para: AppConfigJson? = null


        fun getAppPara(): AppConfigJson {
            /*
            这是不通过appctx访问para的函数。
            第一次调用fetchAppPara 如果出错 将抛出异常。
            之后再次调用，如果出错，仍然记录异常，但是不会更新当前缓存。
             */
            if (_app_para == null) {
                runBlocking(AT3.corIoScope.coroutineContext) {
                    _app_para = fetchAppParaFromCache()
                }
            } else {
                AT3.corIoScope.launch {
                    _app_para = fetchAppParaFromCache()
                }
            }
            return _app_para.NN("err60525 bad app para")
        }

        private suspend fun fetchAppParaFromCache(): AppConfigJson {
            /*
            直接从cache读取 有两个特点
            1. 如果恰好缓存过期 那么将等待重新io完成才能返回
            2 如果io出现异常 数据解析异常等等 异常会传播给调用者。
             */
            fun parseFile(file: File): AppConfigJson {
                val jstr = file.also { file ->
                    ATAssert(file.exists() && file.length() > 0) { "err36785 file not found. $file" }
                }.readText()
                return config_json_pretty.decodeFromString<AppConfigJson>(jstr)
            }

            fun parseMergedFiles(): AppConfigJson {
                /*
                提供合并json的功能 是方便一些自动工具进行配置的更新和覆盖。
                 */
                val jsFiles = AppDirLayout.curr._app_conf_dir.listFilesAsList()
                    .filter { it.name.endsWith(".json") }

                val confFile: File = when {
                    jsFiles.size == 1 -> jsFiles[0]

                    jsFiles.size == 2 -> {
                        //解析再写入 是为了保证json格式的兼容性。
                        val jsconf = File(appDirLayout._app_conf_dir, "config.json")
                        val jstr = config_json_pretty.encodeToString(parseFile(jsconf))
                        val aFile = File(appDirLayout.work_tmp_dir, "config_a.json")
                        aFile.writeText(jstr)

                        val bFile = jsFiles.filter { it != jsconf }[0]

                        val mergedFile = File(appDirLayout.work_tmp_dir, "config_merged.json")
                        mergedFile.deleteIgnoreError()

                        //shallow merged
                        val cmd = """
                            jq -s '.[0] + .[1]' "$aFile" "$bFile" > "$mergedFile"

                        """.trimIndent()
                        appCtx.cmdRunner.run_process_b(cmd = cmd)
                        ATAssert(mergedFile.exists() && mergedFile.length() > 0) { "err39488" }
                        mergedFile
                    }

                    else -> AT3.never("err10548")
                }

                return parseFile(confFile)

            }

            val jstr = _app_obj_cache_slow.get("app_para") {
                parseMergedFiles()
            } as AppConfigJson
            return jstr
        }

        val resourceBundle: ResourceBundle by lazy {
            /*
            ResourceBundle 可以在整個 App 中復用，而且是線程安全的（Thread-safe），很適合做成單例。
            // TKH_LANG

            两个地方的分隔符是不同的
            language tag是-  en-US
            文件名称是下划线 _en_US.properties

             */

            //注意必须是- 不能用下划线
            val enUS = "en-US"
            val lang = System.getenv("TKH_LANG") ?: run {
                log_warn("warn55684 should config env: TKH_LANG")
                enUS
            }
            // zh-CN
            val locale: Locale = Locale.forLanguageTag(lang)
            val bundle = ResourceBundle.getBundle("i18n.messages", locale)
            return@lazy bundle
        }

    }

}


var app_ctx_parse_repo_level: EStartLevel = EStartLevel.level200_normal


val appCtx get() = AppContext._current
val appPara get() = appCtx.appPara
val app_user_para get() = appCtx.user_para

val appBundle get() = AppContext.resourceBundle
fun appBundleMsg(k: String): String = appBundle.getString(k).NN("err26704 $k")


fun AppContext.get_resolution_of_chan(cid: ChanId): Int {
    /*
    todo 支持多个用户的数据
     */
    val ures = appPara.resolution// userdata_service.user_config().resolution
    return userdata_service.channel_lib().get(cid)?.resolution ?: ures
}


val _app_obj_cache_slow: Cache<String, Any> by lazy {
    Cache.Builder<String, Any>()
        .maximumCacheSize(100)
        .expireAfterWrite(5.minutes)
        .build()
}

val _app_obj_cache_fast by lazy {
    Cache.Builder<String, Any>()
        .maximumCacheSize(100)
        .expireAfterWrite(60.seconds)
        .build()
}


interface GetValueIfc {
    val key: String
    fun value(): Long

    companion object {

    }
}

fun readFastCacheSimpleA(cntsMap: MutableMap<String, Long>, ia: GetValueIfc): Long {
    /*
    会马上返回map中的缓存数据。
    但是会有延迟的从cache中读取数据的异步过程。
     */
    AT3.corIoScope.launch {
        val r = _app_obj_cache_fast.get(ia.key) {
            val r = ia.value()
            r
        } as Long
        cntsMap[ia.key] = r
    }
    return cntsMap.getOrDefault(ia.key, -1)
}


fun <T> getLastN(deque: ArrayDeque<T>, n: Int): List<T> {
    require(n >= 0) { "err24114" }
    val it = deque.descendingIterator()

    val buff = mutableListOf<T>()

    var count = 0
    while (it.hasNext() && count < n) {
        val item = it.next()
        buff.add(item)
//        process(item)
        count++
    }
    buff.reverse()
    return buff
}