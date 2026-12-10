package com.takahome.server.p35parser.meili

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.log_info
import com.dkn.dkmp.ytb.ext_json
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdSimple
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.bookmark.FirefoxBKServiceBIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p30service.pgsql.toOffsetDateTime
import com.takahome.server.p33download.jobs.inMillis
import com.takahome.server.p35parser.meili.MeiliSearchServiceIfc.Companion._insert_video_query_last_run
import com.takahome.server.p35parser.meili.etc.MeilisearchIdFetcher
import com.takahome.server.p35parser.search.YtbDoc2KeyPojo
import com.takahome.server.p35parser.search.YtbVideoDoc
import com.takahome.server.p35parser.search.f_build_docs_and_chash
import com.takahome.server.p35parser.search.log_solr_b
import generated.jooq.tables.pojos.Fsctt
import generated.jooq.tables.pojos.FsyidTa
import generated.jooq.tables.pojos.VMp4MetajsonB
import generated.jooq.tables.records.FsyidTaRecord
import generated.jooq.tables.references.FSCTT
import generated.jooq.tables.references.FSYID_TA
import generated.jooq.tables.references.V_MP4_METAJSON_B
import org.jooq.impl.DSL
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

enum class ScanDocDBType {
    eUpdate, eFull,
}

fun f_insert_meili_docsV2(scanType: ScanDocDBType) {
    log_solr_b.log("step67074")


    /*

对于同一个yvid 存在重复下载的情况
    目前的处理策略是，仅仅读取最新的一个。

有两种调用方式。

    每隔5分钟。扫描一次fsctt表格。
        fsitem fsctt都增加 update-time 字段。
        通过 update_time 获取最新的数据，进行处理。
        update-time建立index

        其实通过mtime也是可以的？

        每次运行的时候，查询之前，记录本次查询的时刻值。
            初次运行，设置缺省值为 now-24h

            select
            ytbid
            from fsctt
            where
                update-time >= T
                and ext = 'json'
                and name like '%.meta.json'
            order by ytbid


    每隔300分钟 进行一次全量扫描。
        此时参数为空值。自己从fsctt中查询出yvid进行操作。

在 video-index中保存 YtbVideoDoc 对象。
        接口需要传入需要更新的yvid-list
            从fsctt中查询对应的metajson
                获取最新的metajson
            构造YVD对象
            跟meili读取的ctthash对比
            将需要处理的数据进行更新

    然后将数据更新到meili-db之中。

 */

    data class COLType(val v: Int)

    val COL_ytbid = COLType(1)
    val COL_Ytbid_Ctt = COLType(2)

    val repo = PgSqlRepoIfc.curr
    fun fquery_fsctt(
        colType: COLType,
        utime: Long = 0,
        yvids: List<String>? = null,
    ): List<Fsctt> {
        require(utime >= 0)
        ATAssert(yvids == null) { "err82498" }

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

    fun f_query_Mp4MetajsonB(
        yvids: List<String>,
    ): List<VMp4MetajsonB> {
        if (yvids.isEmpty()) {
            return emptyList()
        }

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

            //从视图获取数据
            data = dsl.selectFrom(V_MP4_METAJSON_B)
                .fetchInto(VMp4MetajsonB::class.java)

        }
        return data
    }


    fun f_update(yids: List<YtbIdSimple>) {
        if (yids.isEmpty()) return
        val ss = app_meili_search_service

        /*
        只有不存在的数据 才插入
            暂时没有实现数据更新。
        否则就跳过
        全部读出，找出不存在的数据，然后批量插入。
        多余的数据，批量删除。
         */

        /*
    firefox的数据也应该插入数据库
    为了避免内存累积?
    暂时不写入db之中。

    文件系统中的数据集合A

    meili中的集合H


    集合M = H - A，通过id计算相等，需要删除。
    集合N = A - H 通过id计算相等，需要增加。更新api即可。

    集合Q A交集H，并且chash不一致，需要更新。
    集合P A交集H（通过id计算），并且chash一致，不用处理。

    集合U = N+Q


         */
        val startms = AtSys_now_ms
        val H_stored_vids: Map<String, YtbDoc2KeyPojo> =
            MeilisearchIdFetcher.getAllDocKeys(
                index = ss.video_index,
                ids = yids.map { it.id }
            ).associateBy { it.id }
        log_info("step22001 read all meili-ids ${H_stored_vids.size} time:${(AtSys_now_ms - startms).milliseconds}")

        fun idcttMap(): Map<String, YtbMetaJson> = f_query_Mp4MetajsonB(yids.map { it.id })
            .asSequence()
            .filter { it.mjCtt != null && it.mjCtt!!.isNotEmpty() }
            .associateBy({ it.ytbid!! }) {
                val mjpojo: YtbMetaJson = ktx_json_oneline.decodeFromString(
                    YtbMetaJson.Companion.serializer(),
                    String(it.mjCtt!!, Charsets.UTF_8)
                )

                mjpojo.tmpMp4Path = "${it.pppath}/${it.pname}/${it.name}"

                mjpojo
            }

        fun mjseq(): Sequence<YtbMetaJson> = idcttMap().values.asSequence()

        val ffbk_data = FirefoxBKServiceBIfc.curr
        fun yvds(): Sequence<YtbVideoDoc> = f_build_docs_and_chash(mjseq(), ffbk_data)

        val Amap: Map<String, YtbVideoDoc> = yvds().associateBy { it.id }

        L集合M需要删除@ run {
            //delete it in meili
            H_stored_vids.keys.asSequence()
                .filter { it !in Amap.keys }
                .let { vids ->
                    val Mseq = vids
                    ss.deleteDocsSync(ss.video_index, Mseq)
                }
        }

        val Nseq = Amap.asSequence()
            .filter { (k, v) -> k !in H_stored_vids.keys }
            .map { it.key }

        val Qseq = Amap.asSequence()
            .filter { (k, v) ->
                val hv = H_stored_vids[k]
                hv != null && (v.chash != hv.chash)
            }
            .map { it.key }

        val ckSize = 1000
        val Uset = (Nseq + Qseq).toSet()
        Uset.chunked(ckSize)
            .forEachIndexed { ckIdx, chk ->
                if (ckIdx % 1 == 0) {
                    log_solr_b.log("step44911 insert docs batch ${ckIdx * ckSize}")
                }
                val value: List<YtbVideoDoc> = chk.map { Amap[it]!! }
                val jstr = ktx_json_oneline.encodeToString(value)
                ss.video_index.addDocuments(jstr).waitTaskFinished()
            }

        log_solr_b.log("step39560 update videos end. ${Uset.size}")

    }

    if (_insert_video_query_last_run.get() == 0L) {
        _insert_video_query_last_run.set(AtSys_now_ms - 24.hours.inMillis)
    }

    val _last_run = _insert_video_query_last_run.get()
    _insert_video_query_last_run.set(AtSys_now_ms)

    AT2.recordCallback(TakaServerLogEvent.v2216_UpdateMeiliVideo) {

        val yids = when (scanType) {
            ScanDocDBType.eUpdate -> {
                fquery_fsctt(COL_ytbid, utime = _last_run)
            }

            ScanDocDBType.eFull -> {
                fquery_fsctt(COL_ytbid, utime = 0)
            }
        }
            .map { it.ytbid!!.toYtbIdSimple() }
            .distinct()

        log_solr_b.log("step39560 $scanType yids ${yids.size.WTS_} begin")

        yids.chunked(3_000)
            .forEach { ids ->
                f_update(ids)
            }

        log_solr_b.log("step39560 $scanType yids ${yids.size.WTS_} end")

    }

}