@file:Suppress("RemoveSingleExpressionStringTemplate")

package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.size_1MB
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.bcommon.dk_ignore_exception
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p33download.jobs.inMillis
import generated.jooq.tables.pojos.Fsitem
import generated.jooq.tables.references.FSCTT
import generated.jooq.tables.references.FSITEM
import org.apache.commons.codec.digest.DigestUtils
import org.jooq.impl.DSL
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

interface UpdateFscttF114JobIfc {


    private fun f_calculate_batch_size(items: MutableList<Fsitem>): Int {
        //从items尾部找到匹配的工作量数据
        val N = 1000 //总文件数量
        val SUM = size_1MB //读取的总字节数 1000* 1KB大概

        var n = 0
        var sum = 0L
        for ((_idx, item) in items.asReversed().withIndex()) {
            n += 1
            sum += item.length!!
            if (n >= N || sum >= SUM) break
        }
        return n
    }


    private fun fList_noctt(): MutableList<Fsitem> {
        //返回结果按照mtime升序排列
        val repo = PgSqlRepoIfc.curr
        val dbs = PgsqlDataBaseService.curr

        val CFsitems: MutableList<Fsitem> = mutableListOf()
        val batchsize = 10_000

        val conExt = when {
            dbs.fsctt_exts.isEmpty() -> DSL.noCondition()
            else -> FSITEM.EXT.`in`(dbs.fsctt_exts)
        }

        lateinit var result: MutableList<Fsitem>
        repo.curr_dsl().transaction { configuration ->
            val txDsl = DSL.using(configuration)
            val r = txDsl
                .select(FSITEM.asterisk())
                .from(FSITEM)
                .leftJoin(FSCTT)
                .on(FSITEM.METAUUID.eq(FSCTT.METAUUID))
                .where(FSCTT.ID.isNull)
                .and(FSITEM.LENGTH.lt(dbs.fsctt_sizeLMT))
                .and(conExt)
                //获取最近的文件信息
                .orderBy(FSITEM.MTIME.desc())
                .limit(batchsize)
                .fetchInto(Fsitem::class.java)

            result = r
        }

        result.asReversed()
            .asSequence()
            .forEach {
                CFsitems.add(it)
            }

        return CFsitems

    }

    fun updateFsctt() {
        /*
        这个函数的运行时间很短，一般不超过5秒钟。
        在empty的情况下，大概3秒钟就可以结束。

                可以不进行区分 save repo之类。按照mtime进行即可。

            fsitem 集合A
            fsctt 集合B

            E=A-B 最多保留 100K 个文件信息即可。按照mtime降序排列。

            积累文件个数 1000个
            size sum 1M
                读取文件内容，同时产生hash
                copy repotype
                就形成事务，进行处理。
                    只有insert （删除部分不用考虑，会自动级联进行）
                    同时 根据metauuid 更新fsitem对应的行，将ctthash写入该行

                    update fsitem
                    set ctthash=123123
                    where metauuid = xxxxx

                然后核算时间资源是否足够。很简单即可。
         */
        AT2.recordCnt(TakaServerLogEvent.v2264_DBFscttJob_Begin, msg = AT3.dt_datetime_str_logger())

        val repo = PgSqlRepoIfc.curr

        fun batch_generator(): Sequence<List<Fsitem>> = sequence {
            val items: MutableList<Fsitem> = mutableListOf()// fList_noctt()

            while (true) {
                if (items.size < 10) {
                    //剩余数据直接废弃 重新从数据库之中获取。不能尾部添加，否则会导致数据重复。
                    items.clear()
                    items.addAll(fList_noctt())
                }

                if (items.isEmpty()) {
                    AT2.recordCnt(
                        TakaServerLogEvent.v2264_DBFscttJob_Empty,
                        msg = "${AT3.dt_datetime_str_logger()}"
                    )
                    break
                }

                val batchN = f_calculate_batch_size(items)
                val batch = items.takeLast(batchN)
                ATAssert(batch.isNotEmpty()) { "err94264" }
                //从mutableList中移除尾部元素
                items.subList(items.size - batchN, items.size).clear()
                yield(batch)
            }
        }

        val jobstart = AtSys_now_ms
        val timeResource = profileValue(33.minutes, 11.seconds)

        repo.execute_sql_template(repo.sql_DeleteFsctt_SR类型AND不在Fsitem中的行数据)

        var totalcnt = 0

        for (batch in batch_generator()) {
            if (AtSys_now_ms - jobstart >= timeResource.inMillis) {
                //job时间用完
                log_pg_b.log("step85602 job no more time")
                break
            }

            ATAssert(batch.isNotEmpty()) { "err28710" }

            val sfis: List<SimpleFileItem> = batch.mapNotNull { fsi ->
                dk_ignore_exception(loge = log_pg_b) {
                    val sfi: SimpleFileItem = fsi.toSFI()
                    val file = fsi.toPathStrValue().toFile()
                    if (!file.exists()) {
                        null
                    } else {
                        val content = file.readBytes()
                        sfi.file_ctt = content
                        sfi.repotype = fsi.repotype!!

                        /*
                        注意  com.github.houbb.heaven.util.secrect.Md5Util.md5(empty array)有bug
                        不能处理 empty array
                         */
                        sfi.ctthash = DigestUtils.md5(content)

                        sfi
                    }

                }.first
            }

            repo.addFscttDocumentsSync("", sfis.asSequence())
            totalcnt += sfis.size
            log_pg_b.log("step96443 fsctt insert ${sfis.size}")
        }

        if (totalcnt > 0) {
            repo.execute_sql_UpdateJcttBasic01()
        }

        val dtstr = AT3.dt_str_simple_a
        AT2.recordCnt(TakaServerLogEvent.v2264_DBFscttJob_End, msg = "$dtstr $totalcnt")

        log_pg_b.log("step46511 fsctt job insert $totalcnt")

    }


}

fun Fsitem.toPathStrValue(): String {
    check(pppath != null) { "err13115" }
    return "$pppath/$pname/$name"
}