package com.takahome.server.p30service.pgsql

import com.dkn.dkmp.ytb.ext_json
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import generated.jooq.tables.pojos.Fsctt
import generated.jooq.tables.pojos.FsyidTa
import generated.jooq.tables.pojos.VMp4MetajsonB
import generated.jooq.tables.records.FsyidTaRecord
import generated.jooq.tables.references.FSCTT
import generated.jooq.tables.references.FSYID_TA
import generated.jooq.tables.references.V_MP4_METAJSON_B
import org.jooq.impl.DSL

data class COLType(val v: Int)

val COL_ytbid = COLType(1)
val COL_Ytbid_Ctt = COLType(2)


fun f_db_query_fsctt(
    colType: COLType,
    utime: Long = 0,
    yvids: List<String>? = null,
): List<Fsctt> {
    require(utime >= 0)
    ATAssert(yvids == null) { "err82498" }

    val repo = PgSqlRepoIfc.curr

    val data = repo.curr_dsl()
        .let { dsl ->
            when (colType) {
                COL_ytbid -> {
                    dsl.select(FSCTT.YTBID)
                }

                COL_Ytbid_Ctt -> {
                    AT3.unsupported()
                    dsl.select(FSCTT.YTBID, FSCTT.CTT)
                }

                else -> AT3.never()
            }
        }
        .from(FSCTT)
        .where(
            when (utime) {
                0L -> DSL.noCondition()
                else -> FSCTT.UPDATE_TIME.ge(utime.toOffsetDateTime())
            }
        )
        .and(
            when (yvids) {
                null -> {
                    DSL.noCondition()
                }

                else -> {
                    FSCTT.YTBID.`in`(yvids)
                }
            }
        )
        .and(FSCTT.EXT.eq(ext_json))
        .and(FSCTT.NAME.like("%.meta.json"))
        .orderBy(FSCTT.YTBID.asc(), FSCTT.MTIME.asc())
        .fetchInto(Fsctt::class.java)

    return data

}

fun f_pg_query_Mp4MetajsonB(
    yvids: List<String>,
): List<VMp4MetajsonB> {
    if (yvids.isEmpty()) {
        return emptyList()
    }

    val repo = PgSqlRepoIfc.curr

    lateinit var data: List<VMp4MetajsonB>
    repo.curr_dsl().transaction { configuration ->
        val dsl = DSL.using(configuration)
        //清空临时表 并插入数据
        dsl.truncate(FSYID_TA).execute()
        ATAssert(dsl.fetchCount(FSYID_TA) == 0) { "err59621" }
        dsl.batchInsert(
            yvids.asSequence()
                .map { FsyidTa(it) }
                .map { FsyidTaRecord(it) }
                .toList()
        ).execute()
        ATAssert(dsl.fetchCount(FSYID_TA) == yvids.size) { "err32385" }

        //从视图获取数据 该视图依赖于上述的临时表 临时表用来限制该视图的数据查询范围。
        data = dsl.selectFrom(V_MP4_METAJSON_B)
            .fetchInto(VMp4MetajsonB::class.java)

    }
    return data
}


/*

pgsql中
可否创建一个视图va 视图va依赖于一个unlogged table TB
然后在java代码中 在事务之中 创建一个同名的临时表TB （企图对unlogged table TB进行shadow） 然后读取视图va
如此的目的是 视图va可以正常使用和调试 同时在java代码的事务中 临时表TB也不会干扰到其他事务


不加 -h 时，Avail 列输出的是以 KB 为单位的纯数字，方便脚本计算。
df --output=avail ./ | tail -1



 */