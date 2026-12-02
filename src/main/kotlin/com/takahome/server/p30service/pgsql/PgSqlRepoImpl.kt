package com.takahome.server.p30service.pgsql

import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.jvm.bcommon.app_is_prod
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p35parser.search.IDocKeyPojo
import generated.jooq.tables.pojos.Fsctt
import generated.jooq.tables.pojos.Fsitem
import generated.jooq.tables.records.FscttRecord
import generated.jooq.tables.records.FsitemRecord
import generated.jooq.tables.references.FSCTT
import generated.jooq.tables.references.FSITEM
import org.jooq.impl.DSL
import java.util.*
import javax.sql.DataSource


data class FsitemHashA(val path: String, override val chash: Long) : IDocKeyPojo {
    override val id get() = path
}

class FsitemHashB(
    val metauuid: UUID,
    val metauuidArray: ByteArray,
    val pathhash: Long,
    val mtime: Long,
    val length: Long
) {

}

fun Fsitem.toRecord() = FsitemRecord(this)

fun Fsctt.toRecord() = FscttRecord(this)


class PgSqlRepoImpl(override val dataSource: DataSource) : PgSqlRepoIfc {


//    override fun listAllFsitemsHash_hash_a(index: String): List<FsitemHashA> {
//        /*
//        这是一个假的sequence 不知道 真的sequence 如何实现。
//         */
//
//
//        val data = mutableListOf<FsitemHashA>()
//        select_batch_TblFsitem_basic_a(dsl) { fsi: Fsitem ->
//            val yp = FsitemHashA(path = fsi.toPathStrValue(), chash = fsi.chash!!)
//            data.add(yp)
//            MyDBBoolean(true)
//        }
//        return data
//
//    }


    override fun listFilesByPathMode(modbase: Int, modv: Int): List<SimpleFileItem> {
        /*
        这个函数和功能还要保留。因为对path进行分区 是最节省内存和容易的方式，不需要读取attr和mtime
        因此是最简单和最高性能的方式。

         */
//        AT3.unsupported()
        val data = mutableListOf<SimpleFileItem>()
        val dsl = curr_dsl()
        dsl.transaction { configuration ->
            val txDsl = DSL.using(configuration)
            val batchSize = 1000
            txDsl
                .selectFrom(FSITEM)
                .where(DSL.noCondition())
                .and(
                    DSL.condition(
                        "{0} % {1} = {2}",
                        FSITEM.PATHHASH,
                        modbase,
                        modv
                    )
                )
                .fetchSize(batchSize)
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


    override fun dev_delete_pysical_allfiles() {
        ATAssert(!app_is_prod)
        val dsl = curr_dsl()
        dsl.deleteFrom(FSITEM).execute()
        dsl.deleteFrom(FSCTT).execute()

    }
}

interface IFileMetaSimpleA {
    val mtime: Long
    val length: Long
}

class DaySizeSum(
    //这个是最早的mtime
    val mtimMin: Long,
    // sumSize  中的pair，first表示 当日的开始的时刻，second代表当日时间范围内的文件sum of size.日期是用utc时区计算。
    val sumSize: List<Pair<Long, Long>>,
) {
}

fun f_parse_mtime(fs: Sequence<IFileMetaSimpleA>): DaySizeSum {
    /*
    实现函数，kotlin jvm开发。
    遍历一次文件元数据的列表。
    返回
        最早的mtime
        按照从早到晚的时间顺序，每日的文件size的汇总
     */
    AT3.unimplemented()
}





