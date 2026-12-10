package com.takahome.server.p35parser.solr

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.log_info
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdSimple
import com.takahome.server.app_solr_data_version
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.bookmark.FirefoxBKServiceBIfc
import com.takahome.server.p30service.pgsql.COL_ytbid
import com.takahome.server.p30service.pgsql.f_db_query_fsctt
import com.takahome.server.p30service.pgsql.f_pg_query_Mp4MetajsonB
import com.takahome.server.p30service.web.compo.asEpochMillisToLocalDateTime
import com.takahome.server.p30service.web.compo.format_date_simple_10
import com.takahome.server.p33download.jobs.inMillis
import com.takahome.server.p35parser.meili.ScanDocDBType
import com.takahome.server.p35parser.search.YtbDoc2KeyPojo
import com.takahome.server.p35parser.search.YtbVideoDoc
import com.takahome.server.p35parser.search.f_build_docs_and_chash
import com.takahome.server.p35parser.search.log_solr_b
import java.time.LocalDateTime
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds


private val _insert_video_query_last_run = AtomicLong(0)


fun insertSolrDocs(scanType: ScanDocDBType) {
    log_solr_b.log("step67074")
    /*

对于同一个yvid 存在重复下载的情况
    目前的处理策略是，仅仅读取最新的一个。

有两种调用方式。

    每隔5分钟。扫描一次fsctt表格。
        fsitem fsctt都增加update-time字段。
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
    fun f_update(yids: List<YtbIdSimple>) {
        if (yids.isEmpty()) return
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

        val docRepo = SolrRepoIfc.curr
        val H_stored_vids: Map<String, YtbDoc2KeyPojo> =
            docRepo.queryByIds(ids = yids.map { it.id })
                .associateBy { it.id }
        val docdb_yvids = H_stored_vids

        log_info(
            "step79269 read all doc ids ${H_stored_vids.size} " +
                    "time:${(AtSys_now_ms - startms).milliseconds}"
        )

        fun idcttMap(): Map<String, YtbMetaJson> = f_pg_query_Mp4MetajsonB(
            yvids = yids.map { it.id }
        )
            .asSequence()
            .filter { it.mjCtt != null && it.mjCtt!!.isNotEmpty() }
            .associateBy({ it.ytbid!! }) {
                val metaJson: YtbMetaJson = ktx_json_oneline.decodeFromString(
                    YtbMetaJson.Companion.serializer(),
                    String(it.mjCtt!!, Charsets.UTF_8)
                )

                metaJson.tmpMp4Path = "${it.pppath}/${it.pname}/${it.name}"

                metaJson
            }

        fun mjseq(): Sequence<YtbMetaJson> = idcttMap().values.asSequence()

        val ffbk_data = FirefoxBKServiceBIfc.curr
        fun yvds(): Sequence<YtbVideoDoc> = f_build_docs_and_chash(mjseq(), ffbk_data)

        val Amap: Map<String, SolrDocV1> = yvds().associateBy(
            { it.id },
            { it.toSolrDoc() }
        )

        L集合M需要删除@ run {
            //delete it in docdb
            docdb_yvids.keys.asSequence()
                .filter { it !in Amap.keys }
                .let { vids: Sequence<String> ->
                    val Mseq = vids
                    docRepo.deleteDocsSync(Mseq)
                }
        }

        val Nseq = Amap.asSequence()
            .filter { (k, v) -> k !in docdb_yvids.keys }
            .map { it.key }

        val Qseq = Amap.asSequence()
            .filter { (k, v) ->
                val hv = docdb_yvids[k]
                hv != null && (v.chash != hv.chash)
            }
            .map { it.key }

        val batchSize = 1000
        val Uset = (Nseq + Qseq).toSet()
        Uset.chunked(batchSize)
            .forEachIndexed { ckIdx, chk ->
                if (ckIdx % 1 == 0) {
                    log_solr_b.log("step91855 insert docs batch ${ckIdx * batchSize}")
                }
                val value: Sequence<SolrDocV1> = chk.asSequence().map { Amap[it]!! }
                fun docSeq() = value.map { it }
                docRepo.addDocsSync(docSeq().toList())
            }

        log_solr_b.log("step13729 update videos end. ${Uset.size}")
    }

    if (_insert_video_query_last_run.get() == 0L) {
        _insert_video_query_last_run.set(AtSys_now_ms - 0.hours.inMillis)
    }

    val _last_run = _insert_video_query_last_run.get()
    _insert_video_query_last_run.set(AtSys_now_ms)

    AT2.recordCallback(TakaServerLogEvent.v2217_UpdateSolrVideo) {

        val yids: List<YtbIdSimple> = when (scanType) {
            ScanDocDBType.eUpdate -> {
                val span = 6.hours.inMillis
                f_db_query_fsctt(COL_ytbid, utime = _last_run - span)
            }

            ScanDocDBType.eFull -> {
                f_db_query_fsctt(COL_ytbid, utime = 0)
            }
        }
            .map { it.ytbid!!.toYtbIdSimple() }
            .distinct()

        log_solr_b.log("step13729 solr $scanType yids ${yids.size.WTS_} begin")

        yids.chunked(3_000)
            .forEach { ids ->
                f_update(ids)
            }

        log_solr_b.log("step13729 solr $scanType yids ${yids.size.WTS_} end")
    }

}

fun YtbVideoDoc.toSolrDoc(): SolrDocV1 {
    val yd = this
    val mj: YtbMetaJson = this.meta_json
    val mjjstr = run {
        val ov = mj.version
        //暂时用这个数值来影响其chash内容。后续将version字段加到SolrDoc之中 就不需要这么绕弯了。
        mj.version = app_solr_data_version
        val jstr = ktx_json_oneline.encodeToString(mj)
        mj.version = ov
        jstr
    }
    val yij = mj.ytb_info_json.NN("err49703")
    val sdoc = SolrDocV1().apply {
        val s = this@apply

        id = mj.yvid!!
        title = yij.fulltitle
        note = yij.description

        s.metaJson = mjjstr// dkn_json_oneline.encodeToString(mj)

        star = yd.star

        tag = yd.tags

        content = "$title $note"

        //todo chan的名字应该如何取得最新的值？
        chan = yd.ytb_info_json.channel

        chanid = yd.ytb_info_json.channel_id

        ud = yd.ytb_info_json.upload_date_LocalDateTime().toSolrDocDayNumber()


        /*
Item("下载日期", "${file?.lastModified()?.asEpochMillisToLocalDateTime()?.print_date()}"),
         */

        //todo download time
        dd = mj.mtime.asEpochMillisToLocalDateTime().toSolrDocDayNumber()

        duration = yd.ytb_info_json.duration.toInt() / 60

        score = yd.score

        likec = yd.ytb_info_json.like_count


    }

    sdoc.chash = sdoc.cal_chash()

    return sdoc


}

fun LocalDateTime.toSolrDocDayNumber(): Int {
    return this.format_date_simple_10()
        .replace("-", "")
        .toInt()
}

