@file:OptIn(ExperimentalAtomicApi::class)
@file:Suppress("LocalVariableName")

package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.trimToNull
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbIdJava
//import com.takahome.server.jcommon.etc.replaceEnv
import com.takahome.server.p30service.GetMp4fileIfc
import com.takahome.server.p30service.pgsql.RepoType.Companion.toDBColumnValue
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson.Companion.getEnvPassword
import com.takahome.server.p33download.config.AppConfigJson.Companion.replaceEnv
import com.zaxxer.hikari.HikariDataSource
import generated.jooq.tables.daos.FsitemDao
import generated.jooq.tables.pojos.Fsctt
import generated.jooq.tables.pojos.Fsitem
import generated.jooq.tables.records.FsitemRecord
import generated.jooq.tables.references.FSCTT
import generated.jooq.tables.references.FSITEM
import org.jooq.*
import org.jooq.impl.DSL
import java.io.File
import java.util.*
import javax.sql.DataSource
import kotlin.Boolean
import kotlin.Deprecated
import kotlin.Int
import kotlin.Long
import kotlin.OptIn
import kotlin.Pair
import kotlin.String
import kotlin.Suppress
import kotlin.apply
import kotlin.collections.ArrayList
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.collections.arrayListOf
import kotlin.collections.emptyList
import kotlin.collections.first
import kotlin.collections.firstOrNull
import kotlin.collections.isNotEmpty
import kotlin.collections.last
import kotlin.collections.map
import kotlin.collections.mutableListOf
import kotlin.collections.mutableSetOf
import kotlin.collections.sortedBy
import kotlin.collections.toList
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.getValue
import kotlin.lazy
import kotlin.require
import kotlin.run
import kotlin.sequences.Sequence
import kotlin.sequences.chunked
import kotlin.sequences.forEach
import kotlin.text.trimIndent
import kotlin.use

@Suppress("SENSELESS_COMPARISON")
interface PgSqlRepoIfc : GetMp4fileIfc {
    fun addFsitemsSync(
        index: String,
        repotype: RepoType,
        sfiList: Sequence<SimpleFileItem>,
        _dsl: DSLContext? = null,
    ) {
        /*

        使用jooq 如何批量的插入行 比如1000行

        对于数千万文件的目录 将文件 fulllpath 通过sha256计算hash 然后查询数据库根据hash对比来判断文件是否存在
        这是否需要考虑hash碰撞的问题？


         */
//        val batchsize = 1000


        fun insert(dsl: DSLContext, sfiList: List<SimpleFileItem>) {
            val fsis = sfiList.map { sji: SimpleFileItem ->
                require(sji.chash != -1L) { "err98280" }
                val fsi: Fsitem = Fsitem().fromSFI(sji)
                fsi.repotype = repotype.toDBColumnValue
                fsi.updateTime = AtSys_now_ms.toOffsetDateTime()
                fsi.id = null
                Pair(sji, fsi)
            }

            val records = fsis.map { it.second.toRecord() }.toList()
            if (records.isNotEmpty()) {
                dsl.batchInsert(records).execute()
                log_pg_b.log("step50661 batch insert fsitem ${records.size}")
            }
        }


        sfiList.chunked(batchSize).forEach { jstr: List<SimpleFileItem> ->
            when {
                _dsl == null -> {
                    dsl.transaction { configuration ->
                        val dsl = DSL.using(configuration)
                        insert(dsl, jstr)
                    }
                }

                else -> {
                    insert(dsl, jstr)
                }
            }


        }
    }


    fun addFscttDocumentsSync(
        index: String,
        sfiList: Sequence<SimpleFileItem>
    ) {

        val batchsize = 1000

        sfiList.chunked(batchsize).forEach { sfiList ->
            if (sfiList.isEmpty()) {
                return@forEach
            }

            dsl.transaction { configuration ->
                /*
                下面代码都运行在一个transaction之中
                 */

                val dsl = DSL.using(configuration)

                val fsis = sfiList.map { sfi: SimpleFileItem ->
//                    require(sji.chash != -1L) { "err98280" }
                    val fsi = Fsitem().fromSFI(sfi)
                    val fsct = Fsctt()
                    copy_properties(fsi, fsct)

                    fsct.id = null
                    fsct.ctt = sfi.file_ctt!!
                    fsct.updateTime = AtSys_now_ms.toOffsetDateTime()

                    Pair(sfi, fsct)
                }

                val records = fsis.map { it.second.toRecord() }.toList()
                if (records.isNotEmpty()) {
                    dsl.batchInsert(records).execute()
                    log_pg_b.log("step20118 batch insert fsctt ${records.size}")
                }

                LUpdateFsitem@ run {
                    /*
                    update fsitem
                    set ctthash=123123
                    where metauuid = xxxxx
                     */
                    val queries = sfiList.map { sfi ->
                        dsl.update(FSITEM)
                            .set(FSITEM.CTTHASH, sfi.ctthash!!)
                            .set(FSITEM.UPDATE_TIME, AtSys_now_ms.toOffsetDateTime())
                            .where(FSITEM.METAUUID.eq(sfi.metaUuid.toJavaUUID()))
                    }
                    dsl.batch(queries).execute()
                    log_pg_b.log("step20118 batch update fsitem ${queries.size}")
                }

            }

        }


    }


    fun execute_fscontent_cluster() {
        /*
        这是形成物理聚集的效果。
        todo 是否要如此？

         */

        dsl.connection({ connection ->
            connection.createStatement().use { stmt ->
                stmt.execute("CLUSTER fsctt USING fsctt_mtime_idx")
            }
        })
    }

    val sql_DeleteFsctt_SR类型AND不在Fsitem中的行数据: String
        get() {
            return """
  
/*

table a
table b
两个表有共同的字段 metauuid 是双向映射
希望将 b中存在 a中不存在的行删除
如何写pgsql

-- 删除fsctt -SR两种repotype类型的 - 多余的行
-- 已经去掉metauuid的外键限制。如此就不再局限于fsitem中的行的内容。

*/

DELETE FROM fsctt as b
WHERE 
	repotype in ('S','R')
and NOT EXISTS (
    SELECT 1
    FROM fsitem as a
    WHERE a.metauuid = b.metauuid
)
;
            
            
        """.trimIndent()
        }


    val sql_UpdateJcttBasic01: String
        get() {

            return """

-- 用block执行多条语句
               
DO $$
BEGIN
                    

UPDATE fsctt
SET
    jctt = convert_from(ctt, 'UTF8')::jsonb
where 
    ext='json' and jctt is null
	and name not like '\_request\_%'
;

-- duration int4   resolution varchar(20)
UPDATE fsctt
SET
    duration = (jctt -> 'ytb_info_json' ->> 'duration')::integer,
    resolution = jctt -> 'ytb_info_json' ->> 'resolution'
where 
	duration is null and jctt is not null
	and name like '%.meta.json'
;


END
$$;
                    
       
            
        """.trimIndent()

        }

    fun execute_sql_UpdateJcttBasic01() {
        /*


         */
        dsl.connection({ connection ->
            connection.createStatement().use { stmt ->
                stmt.execute(sql_UpdateJcttBasic01)
            }
        })

    }

    fun execute_sql_template(sql: String) {
        dsl.connection({ connection ->
            connection.createStatement().use { stmt ->
                stmt.execute(sql)
            }
        })
    }


//    fun listAllFsitemsHash_hash_a(index: String): List<FsitemHashA>

    fun listAllFsitemsHash_hash_a(index: String): List<FsitemHashA> {
        /*
        这是一个假的sequence 不知道 真的sequence 如何实现。
         */


        val data = mutableListOf<FsitemHashA>()
        select_batch_TblFsitem_basic_a(dsl) { fsi: Fsitem ->
            val yp = FsitemHashA(path = fsi.toPathStrValue(), chash = fsi.chash!!)
            data.add(yp)
            MyDBBoolean(true)
        }
        return data

    }

    fun listAllFsitemsHash_hash_b(): List<FsitemHashB> {
        val data = mutableListOf<FsitemHashB>()
        select_batch_TblFsitem_basic_a(dsl) { fsi ->
            val d = FsitemHashB(
                metauuid = fsi.metauuid!!,
                metauuidArray = fsi.metauuid!!.toByteArray(),
                pathhash = fsi.pathhash!!,
                mtime = fsi.mtime!!.toEpochMillis_(),
                length = fsi.length!!,
            )
            data.add(d)
            MyDBBoolean(true)
        }
        return data
    }

    val tname_fscontent get() = "fscontent"


    fun count_table_fsitem() = dsl.fetchCount(FSITEM)
    fun count_table_fsctt() = dsl.fetchCount(FSCTT)


//    {
//
//        val count = dsl.fetchc
//            .selectCount()
//            .from(FSITEM)
//            .fetchOne(0, Long::class.java)!!
//
//    }

    fun listAllFsitemsHash_fctt_b(): List<FsitemHashB> {
        val data = mutableListOf<FsitemHashB>()
        select_batch_TblFsitem_basic_a(
            dsl,
            orderBy = false
        ) { fsi ->
            val d = FsitemHashB(
                metauuid = fsi.metauuid!!,
                metauuidArray = fsi.metauuid!!.toByteArray(),
                pathhash = fsi.pathhash!!,
                mtime = fsi.mtime!!.toEpochMillis_(),
                length = fsi.length!!,
            )
            data.add(d)
            MyDBBoolean(true)
        }
        return data
    }


    /*

table中增加列
    repotype CHAR(1)
CHECK (status IN ('S', 'R'))

怎么写sql

     */

    fun list_TblFsitem_callback_basic_a(
        repotype: RepoType? = null,
        batchSize: Int? = null,
        cb: (Fsitem, AtomicBoolean) -> Boolean
    ): Long {
        var cnt = 0L// mutableListOf<FsitemHashB>()
        select_batch_TblFsitem_basic_a(
            dsl,
            repoType = repotype,
            batchSize = batchSize,
            //这个函数的orderby 目前是用到的。某些功能要求必须按照这个顺序。
            orderBy = true,
        ) { fsi: Fsitem ->
            //这个函数缺省是no order by
            val cnt_out = AtomicBoolean(true)
            val r = cb(fsi, cnt_out)
            if (cnt_out.load()) {
                cnt += 1
            }
            MyDBBoolean(r)
        }
        return cnt
    }


    fun deleteFsitemsPhysicalSyncOLD(videoIndex: String, mseq: Sequence<Long>) {
        AT3.unsupported()
        mseq.chunked(batchSize).forEach { ids ->
            dsl.transaction { configuration ->
                val dao = FsitemDao(configuration)
                dao.deleteById(ids)
            }
        }
    }

    fun deleteFsitemsPhysicalSync(mseq: Sequence<UUID>) {
        /*
        将同步删除fsctt数据表内容? 已经关闭该功能。
         */
        mseq.chunked(batchSize).forEach { batch ->
            dsl.transaction { configuration ->

                val txdsl = DSL.using(configuration)
                txdsl.deleteFrom(FSITEM)
                    .where(FSITEM.METAUUID.`in`(batch))
                    .execute()

                //同步删除 意义不大 还是的另外专门删除 所以还是别删除了 免得搞复杂 导致表的互锁.最终决定关闭。
                //后来想到一个方案。因为并不需要严格事务，作为异步代码提交即可，完全不用在本事务内执行。此处不需要严格事务保障。
                //干脆放在事务之外 不就可以了 搞什么复杂
                if (true) {
                }
            }

            dsl.deleteFrom(FSCTT)
                .where(FSCTT.METAUUID.`in`(batch))
                .execute()
        }

    }


    @Deprecated("")
    fun deleteFsitemsLogicalSync(
        videoIndex: String,
        mseq: Sequence<Long>,
        _dsl: DSLContext? = null
    ) {
        //这个函数已经废弃。保留只是作为代码的参考
        AT3.unsupported()

        val ms = AtSys_now_ms

        fun fupdate(txDsl: DSLContext, ids: List<Long>) {
            txDsl
                .update(FSITEM)
                .set(FSITEM.MTIME, ms.toOffsetDateTime())
                .where(FSITEM.ID.`in`(ids))
                .execute()
        }

        when {
            _dsl == null -> {

                mseq.chunked(batchSize).forEach { ids ->
                    dsl.transaction { configuration ->
                        val txDsl = DSL.using(configuration)
                        fupdate(txDsl, ids)
                    }
                }

            }

            _dsl != null -> {
                val txDsl = _dsl
                mseq.chunked(batchSize).forEach { ids ->
                    fupdate(txDsl, ids)
                }


            }

            else -> AT3.never()
        }


    }

    /*
    情况fsitem fsctt（这个是级联删除）。
     */
    fun dev_delete_pysical_allfiles()


    fun list_TblFsitems_Uuid(
        repotype: RepoType,
        moreCondition: Condition? = null,
    ): Set<UUID> {
        /*
        这个要求最高的性能

        返回set 只需要分配一次内存。免得占用双倍内存。

        select id,metauuid
        from fsitem
        where repotype=S

         */
        val moreCondition = moreCondition ?: DSL.noCondition()

        val data = mutableSetOf<UUID>()

        dsl.transaction { configuration ->
            val txDsl = DSL.using(configuration)
            val batchSize = 3_000

            val q = txDsl
                .select(FSITEM.METAUUID)
                .from(FSITEM)

            val conRepoType = calConditionRepoType(repotype)

            val p = q
                .where(conRepoType)
                .and(moreCondition)

            p.fetchSize(batchSize)
                .fetchLazy()
                .use { cursor ->
                    for (record in cursor) {
                        val fsi = Fsitem(
//                            id = record[FSITEM.ID],
                            metauuid = record[FSITEM.METAUUID],
                        )

                        data.add(fsi.metauuid!!)
                    }
                }
        }
        return data
    }


    /*
根据 path.hash.mod匹配特定的file item 然后返回
逻辑上是完整的。但是性能考虑上 非常糟糕。
应该改用 mtime

where a = 1 and

*/
    fun listFilesByPathMode(modbase: Int, modv: Int): List<SimpleFileItem>

    fun listFsitemsByMtimeSpan(
        mt_start: Long,
        mt_end_exclusive: Long,
        repotype: RepoType,
    ): List<SimpleFileItem> {
        require(mt_start >= 0)
        require(mt_end_exclusive >= 0)

        val data = mutableListOf<SimpleFileItem>()

        dsl.transaction { configuration ->
            val txDsl = DSL.using(configuration)
            val batchSize = 1000

            val q = txDsl
                .selectFrom(FSITEM)

            val p = when (mt_end_exclusive) {
                0L -> {
                    q
                        .where(DSL.noCondition())

                        .and(FSITEM.REPOTYPE.eq(repotype.toDBColumnValue))
                }

                else -> {
                    q
                        .where(DSL.noCondition())

                        .and(FSITEM.REPOTYPE.eq(repotype.toDBColumnValue))
                        .and(FSITEM.MTIME.ge(mt_start.toOffsetDateTime()))
                        .and(FSITEM.MTIME.lt(mt_end_exclusive.toOffsetDateTime()))
                }
            }


            p.fetchSize(batchSize)
                .fetchLazy()
                .use { cursor ->
                    for (record: FsitemRecord in cursor) {
                        val fsi: Fsitem = record.into(Fsitem::class.java)
                        data.add(fsi.toSFI())
                    }
                }
        }

        return data
    }


    override fun file_mp4(yvid: YtbIdJava): File? {
        fun fsitems(): List<Fsitem> = curr_dsl()
            .selectFrom(FSITEM)
            .where(FSITEM.YTBID.eq(yvid.id))
            .and(FSITEM.EXT.eq(ext_mp4))
            .fetchInto(Fsitem::class.java)

        fun fpath_b() = fsitems()
            .sortedBy { -it.length!! }
            .firstOrNull()
            ?.toSFI()
            ?.path

        return fpath_b()?.toFile()
    }

    val dataSource: DataSource


    companion object {
        val curr: PgSqlRepoIfc by lazy {
            build_repo(appPara.database)
        }

        private val batchSize get() = batchSizeDefault_

        val batchSizeDefault_ = 1000


        private val PgSqlRepoIfc.dsl: DSLContext
            get() {
                return DSL.using(
                    dataSource,
                    SQLDialect.POSTGRES
                )
            }

        fun PgSqlRepoIfc.curr_dsl() = this.dsl

        fun calConditionRepoType(repotype: RepoType?): Condition = when (repotype) {
            RepoType.save -> FSITEM.REPOTYPE.eq("S")
            RepoType.repo -> FSITEM.REPOTYPE.eq("R")
            else -> DSL.noCondition()
        }


        enum class FsitemColumnsType {
            only_ytbid,

            cols10,
        }

        inline class MyDBBoolean(val ok: Boolean) {
            /*
            之所以用这个类 是因为回调需要boolean 这个类太容易产生了 极其容易产生bug
             */
        }


        fun select_batch_TblFsitem_basic_a(
            dsl: DSLContext,
            columnsType: FsitemColumnsType? = null,
            repoType: RepoType? = null,
            orderBy: Boolean = false,
            batchSize: Int? = null,
            cb: (Fsitem) -> MyDBBoolean
        ) {

            val batchSize = batchSize ?: batchSizeDefault_
            val columnsType = columnsType ?: FsitemColumnsType.cols10

            dsl.transaction { configuration ->
                val txDsl = DSL.using(configuration)

                val select = when (columnsType) {

                    FsitemColumnsType.only_ytbid -> {
                        txDsl.select(
                            FSITEM.YTBID,
                        )
                    }

                    FsitemColumnsType.cols10 -> {
                        txDsl.select(
                            FSITEM.ID,
                            FSITEM.PATHHASH,
                            FSITEM.METAUUID,
                            FSITEM.MTIME,
                            FSITEM.LENGTH,
                            FSITEM.CHASH,
                            FSITEM.YTBID,
                            FSITEM.EXT,
                            FSITEM.PPPATH,
                            FSITEM.PNAME,
                            FSITEM.NAME,
                        )
                    }


                }

                val query = select.from(FSITEM)

                val conditionRepoType = calConditionRepoType(repotype = repoType)

                val filteredQuery = query
                    .where(DSL.noCondition())
                    .and(conditionRepoType)

                //为了优化查询 已经创建 b-tree联合索引
                val orderedQuery = when {
                    orderBy -> filteredQuery.orderBy(FSITEM.MTIME, FSITEM.PATHHASH)
                    else -> filteredQuery
                }

                orderedQuery
                    .fetchSize(batchSize)
                    .fetchLazy()
                    .use { cursor ->
                        for (record: Record in cursor) {

//                            val pppath = record.getOrNull(FSITEM.PPPATH)
//                            val pname = record.getOrNull(FSITEM.PNAME)
//                            val name = record.getOrNull(FSITEM.NAME)

                            val fsi = Fsitem(
                                id = record.getOrNull(FSITEM.ID),
                                pathhash = record.getOrNull(FSITEM.PATHHASH),
                                metauuid = record.getOrNull(FSITEM.METAUUID),
                                mtime = record.getOrNull(FSITEM.MTIME),
                                length = record.getOrNull(FSITEM.LENGTH),
                                chash = record.getOrNull(FSITEM.CHASH),
                                //------------------------
                                ytbid = record.getOrNull(FSITEM.YTBID),
                                pppath = record.getOrNull(FSITEM.PPPATH),
                                pname = record.getOrNull(FSITEM.PNAME),
                                name = record.getOrNull(FSITEM.NAME),
//                                path = if(pppath!=null) "$pppath/$pname/$name" else null// record.getOrNull(FSITEM.PATH),
                                ext = record.getOrNull(FSITEM.EXT),
                            )

                            val _continue = cb(fsi)
                            if (_continue.ok) {
                                //
                            } else {
                                break
                            }
                        }
                    }
            }


        }


        inline fun <T> Record.getOrNull(field: Field<T>): T? {
            val actualField = field(field) ?: return null
            return get(actualField)
        }

        fun run_batch_fsctt_basic_a(
            dsl: DSLContext,
            orderby: Boolean = false,
            cb: (Fsctt) -> MyDBBoolean
        ) {
            dsl.transaction { configuration ->
                /*
                下面代码都运行在一个transaction之中
                 */

                val txDsl = DSL.using(configuration)

                val batchSize = 1000

//                val table = DSL.table(DSL.name(tableName))
//
//                val fid = table.field("ID", Long::class.java)
//                val fpath = table.field("PATH", String::class.java)
//                val fpathhash = table.field("PATHHASH", Long::class.java)
//                val fmetauuid = table.field("METAUUID", UUID::class.java)
//                val fmtime = table.field("MTIME", Long::class.java)
//                val flength = table.field("LENGTH", Long::class.java)
//                val fchash = table.field("CHASH", Long::class.java)


                val query = txDsl.select(
                    FSCTT.ID,
                    FSCTT.PPPATH,
                    FSCTT.PNAME,
                    FSCTT.NAME,
                    FSCTT.PATHHASH,
                    FSCTT.METAUUID,
                    FSCTT.MTIME,
                    FSCTT.LENGTH,
                    FSCTT.CHASH,
                ).from(FSCTT)


                //为了优化查询 已经创建 b-tree联合索引
                val orderedQuery = when {
                    orderby -> query.orderBy(FSCTT.MTIME, FSCTT.PATHHASH)
                    else -> query
                }

                orderedQuery
                    .fetchSize(batchSize)
                    .fetchLazy()
                    .use { cursor ->
                        for (record in cursor) {
                            val fsi = Fsctt(
                                id = record[FSCTT.ID],
                                pppath = record[FSCTT.PPPATH],
                                pname = record[FSCTT.PNAME],
                                name = record[FSCTT.NAME],
                                pathhash = record[FSCTT.PATHHASH],
                                metauuid = record[FSCTT.METAUUID],
                                mtime = record[FSCTT.MTIME],
                                length = record[FSCTT.LENGTH],
                                chash = record[FSCTT.CHASH],
                            )
                            val goon = cb(fsi)
                            if (goon.ok) {
                                //
                            } else {
                                break
                            }
                        }
                    }
            }


            /*

             */
        }


        fun build_repo(p: JdbcPara? = null): PgSqlRepoIfc {

            val jpdefault = JdbcPara._default

            val dataSource = HikariDataSource().apply {
                jdbcUrl = jpdefault.jdbcUrl// "jdbc:postgresql://localhost:5432/takahome_app_prod"
                username = jpdefault.username//"postgres"
                password = jpdefault.password//"postgres"

                if (p != null) {
                    // "jdbc:postgresql://localhost:5432/takahome_app_dev"
                    jdbcUrl = p.jdbcUrl.replaceEnv()
                    username = p.username?.trimToNull() ?: jpdefault.username
                    password = p.password?.trimToNull() ?: getEnvPassword()
                }

                log_info("step66652 jdbcUrl: $jdbcUrl")

                maximumPoolSize = 33
            }

            return PgSqlRepoImpl(dataSource)
        }
    }


}


//这个多元组 代表一个文件 其中有重要的mtime len两个属性
class FileMtimeLen(val pathhash: Long, val mtime: Long, val length: Long)
class FSPan(val start: Long, val end: Long)

fun faa(fs: Sequence<FileMtimeLen>, n: Int): List<Long> {
    /*
    函数参数fs 是文件集合的基本信息 fs是按照mtime的升序排列的（非严格单调）。

    返回列表，是n个mtime数值的集合。代表了将所有文件按照mtime的一个划分。划分为大概n个时间段。
    划分的基本方法，是首先尽量保证每个时间段内，文件的sum size大概相等。
     */
    return emptyList()
}

fun fab(fs: ArrayList<Long>, n: Int): ArrayList<Long> {
    require(n > 0) { "n must be greater than 0" }
    /*
    函数参数fs 表示在某个时刻(epoch ms毫秒)发生了一个事件。fs是按照时间的升序排列的（非严格单调）。

    返回列表，是多个数值的集合，元素个数并不是严格固定的。代表了将所有时间按照time的一个划分。划分为大概n个时间段。
    划分的基本方法，是首先尽量保证每个时间段内，发生的事件的个数大概相等。

    请实现这个函数。
     */
    return arrayListOf()
}

fun fab22(fs: List<Long>, n: Int): List<Long> {
    require(n > 0) { "n must be greater than 0" }

    if (fs.isEmpty()) {
        return ArrayList()
    }

    // 实际最多只能划分成 fs.size 个非空区间
    val parts = minOf(n, fs.size)

    val result = ArrayList<Long>(parts + 1)

    // 第一个边界
    result.add(fs.first())

    for (i in 1 until parts) {
        // 理想情况下，第 i 个边界应该在这个位置附近
        val targetIndex = (fs.size.toLong() * i / parts).toInt()

        // 不要把相同时间戳拆开：
        // 向后找到这个时间戳结束的位置
        var index = targetIndex

        if (index >= fs.size) {
            index = fs.size - 1
        }

        val time = fs[index]

        while (index < fs.size && fs[index] == time) {
            index++
        }

        // 如果这个边界已经超过最后一个元素，就没有新的区间
        if (index < fs.size) {
            result.add(fs[index])
        }
    }

    // 最后一个边界
    if (result.last() != fs.last()) {
        result.add(fs.last())
    }

    return result
}



