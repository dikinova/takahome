package com.takahome.server.p30service.pgsql

import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.app_work_save_dir
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.starter.app_timer_scheduler_veryslow
import generated.jooq.tables.references.FSITEM
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jooq.Condition
import org.jooq.impl.DSL
import java.util.*
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.seconds


@ExperimentalAtomicApi
fun pg100BaseLoad(repotype: RepoType) {

    /*
        [过程 F100]将fs跟fsitem对比 save-dir
            repotype==save 进行过滤
            获得数据 delete-ids insert-ids (此时完全固化核心状态） id==metauuid

            启动事务
                直接执行 delete-ids
                    因为有 deleted字段，改为 update-ids。
                执行 insert-ids



20260922 目前来看，这个还有较大优化空间。
    可以两次遍历。
    第一次只需要path 不需要file attrs
    第二次对于具体需要的数据 再次遍历并获取attrs
    如此的话 可能性能更好。但是这个细节，还需要核实，存在极大的失败和时效的风险。暂时1年内不再考虑此问题。

    对于大量小文件的samba共享目录，进行遍历，
    两种遍历方法，
    方法1是仅仅读取file path 不调用attrs
    方法2是读取path的同时也调用attrs
    这两种情况的性能差距有多大

20261006 现在repo运行一次 大概需要27分钟。

     */
    val repo = PgSqlRepoIfc.curr

    val rootDir = when (repotype) {
        RepoType.save -> app_work_save_dir()
        RepoType.repo -> appDirLayout.app_repo_base
    }

    val splitN: Int = when (repotype) {
        RepoType.save -> 1
        RepoType.repo -> {
            val n = repo.count_table_fsitem()
            val BASE = 30_000 * 10
            (n / BASE) + 1
        }
    }.also {
        ATAssert(it >= 1) { "err96266" }
    }

    fun seq_mod() = (0..<splitN).asSequence()

    seq_mod().forEach { mv ->
        val mv = mv.toLong()

        log_pg_b.log("step85873 splitN:$splitN mv:$mv")

        /*
        metauuid相等 === (path,mtime,length)完全一致

        文件系统中的数据集合A
        database中的集合D

        集合M = D - A，通过id计算相等，需要从DB中删除。delete db
        集合N = A - D 通过id计算相等，需要增加。insert db。

        集合Q A交集D，并且chash不一致，需要更新。delete db, then, insert db。此处为空集。因为metauuid已经匹配。
        集合P A交集D（通过id计算），并且chash一致，不用处理。

        集合U = N+Q 这都是需要更新的（更新+增加）

        为了降低内存占用 进行两次遍历。尽量减少直接使用集合存储数据。

         */

        fun Long.toEpochMinutes() = this / (1000L * 60)

        fun buildAMapSeq(): Sequence<SimpleFileItem> {
            return filesSeqSimple202609(rootDir)
                .map { it.second }
                .filter { it.mtime.toEpochMinutes() % splitN == mv }
        }

        //    val AMap: Map<UUID, SimpleFileItem> = build_AMap_seq().associateBy { it.metaUuid.toJavaUUID() }
        val AMap_keys: Set<UUID> = buildAMapSeq().map { it.metaUuid.toJavaUUID() }.toSet()

        /*
        按照mtime epoch minutes进行分桶
         */
        val mtimeCon: Condition = run {
            /*
            CREATE INDEX ... ON fsitem ((floor(extract(epoch from mtime) / 60)::bigint % 3));
            这是pgsql中计算 epoch minutes

            为了性能 可以建立 expression index?没法建
            这种表达式索引 只能是静态分桶。这里是动态分桶，就没法通过表达式索引完成了。

             */
            val epochMinuteBucket = DSL.field(
                "floor(extract(epoch from {0}) / 60)",
                Long::class.java,
                FSITEM.MTIME
            )
            val mtimeCon = epochMinuteBucket.mod(splitN).eq(mv)
            mtimeCon
        }

        val DMap_keys: Set<UUID> = repo.list_TblFsitems_Uuid(
            repotype = repotype,
            moreCondition = if (splitN == 1) DSL.noCondition() else mtimeCon
        )

        val _DMap: Map<UUID, UUID> by lazy {
            /*
            这个过程的性能如何加快？
            repotype

            select id,metauuid
            from fsitem
            where repotype=S

            list_TblFsitems_IdAndUuid():List<SimpleFileItem>

             */
            repo.list_TblFsitems_Uuid(repotype)
                .associateBy({ it }, { it })
//            .associateBy { it.metauuid!! }

        }

        val MKeys = DMap_keys - AMap_keys
        val NKeys = AMap_keys - DMap_keys

        val QKeys = run {
            return@run emptySet<UUID>()
        }

        log_pg_b.log("step75078 A:${AMap_keys.size} D:${DMap_keys.size} M:${MKeys.size} N:${NKeys.size}")

        val dsl = repo.curr_dsl()

        var acc = 0
        if (NKeys.isNotEmpty()) {
            buildAMapSeq()
                .filter { it.metaUuid.toJavaUUID() in NKeys }
                .chunked(1000)
                .forEach { sfis ->

                    dsl.transaction { configuration ->
                        val txDsl = DSL.using(configuration)
                        //集合N需要insert
                        val sfiList: Sequence<SimpleFileItem> = sfis.asSequence()
                        repo.addFsitemsSync(
                            "",
                            repotype = repotype,
                            sfiList = sfiList,
                            _dsl = txDsl
                        )

                    }
                    acc += sfis.size

                    log_pg_b.log("step75078 end insert. acc:${acc} N:${NKeys.size}")
                }
        }

        //集合M需要从DB中删除
        if (MKeys.isNotEmpty()) {
            repo.deleteFsitemsPhysicalSync(mseq = MKeys.asSequence())
        }

        when {
            repotype == RepoType.save && MKeys.isNotEmpty() -> {
                /*
                此时save文件减少。大概率是拷贝到repo 所以发出异步调动
                 */
                AT3.corIoScope.launch {
                    if (PgsqlDataBaseService.curr_initialized) {
                        //异步提交 避免service-init中调用形成循环调用 造成初始化问题
                        appCtx.repo_service.refresh_repo_dir_async()
                    }
                }
            }
        }

        log_pg_b.log("step75078 end all. mv:$mv SplitN:$splitN N:${NKeys.size}")

        if (!app_is_prod || repotype == RepoType.save) {
            if (false) {
                AT3.corIoScope.launch {
                    delay(3.seconds)
                    app_timer_scheduler_veryslow.submit {
                        fcheck_核实DB与FS是完全同步的(
                            files_seq = filesSeqSimple202609(rootDir).map { it.second },
                            repotype = repotype
                        )
                    }
                }
            }

        }
    }


}