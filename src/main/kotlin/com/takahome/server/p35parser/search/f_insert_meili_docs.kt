package com.takahome.server.p35parser.search

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.log_info
import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.dkmp.ytb.pojo.YtbVideoInfoJson
import com.dkn.jvm.bcommon._app_get_logger
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.meilisearch.sdk.Client
import com.meilisearch.sdk.model.DeleteTasksQuery
import com.takahome.server.p30service.bookmark.FirefoxBKServiceBIfc
import com.takahome.server.p30service.etc.app_plist_dir
import com.takahome.server.p35parser.log_parser_b
import com.takahome.server.p35parser.meili.app_meili_search_service
import com.takahome.server.p35parser.meili.waitTaskFinished
import org.slf4j.Logger
import java.io.File


val app_logger_solr: Logger by lazy { _app_get_logger(s = "meili") }

val log_solr_a by lazy { app_logger_solr.atInfo() }
val log_solr_b by lazy { app_logger_solr.atInfo() }

fun f_insert_meili_docs(ymjs: List<YtbMetaJson>) {
    /*

关于yvid重复的情况
    下载是有可能重复下载的（比如在下载程序有bug的情况下）。
    对于重复下载，给予统计数据上的报警。
    此处处理策略
        将下载失败的去掉。
        对于下载成功的多个视频，获取最新的一个视频 保存到meili之中。


在 video-index中保存 YtbVideoDoc 对象。
    每5分钟扫描一次 fsitem 看是否有新的meta-json产生。
        内存中记录最近的mtime

        接口需要传入需要更新的yvid-list
            从fsctt中查询对应的metajson
                获取最新的metajson
            构造YVD对象
            跟meili读取的ctthash对比
            将需要处理的数据进行更新

    然后将数据更新到meili-db之中。


    //获得firefox bookmark的数据

 */

    log_info("step76943 ymjs ${ymjs.size.WTS_}")

    val ss = app_meili_search_service

    if (false) {
        ss.chan_index.deleteAllDocuments().waitTaskFinished()
    }

    if (true) {
        ss.plist_index.deleteAllDocuments().waitTaskFinished()
        ATAssert(ss.listAllYtbPList().count() == 0) { "err74215" }

        val plistDir = app_plist_dir
        val plistfiles: List<File> = plistDir.listFilesAsList()
            .filter { it.name.endsWith(".json") }
            .sortedBy { it.name }
            .also {
                log_info("step42226 find plist files ${it.size}")
            }

        plistfiles
            .mapIndexedNotNull { idx, file ->
//                log_parser_b.log("step86058 file {} {}", idx, file)
                log_parser_b.log("step77370 file $idx $file")
                val plmeta = ktx_json_oneline.decodeFromString(PListMeta.Companion.serializer(), file.readText())
                if (plmeta.videos.isEmpty()) {
                    null
                } else {
//                    log_parser_b.log("step88459 file {} {}", idx, file)
                    log_parser_b.log("step17661 file $idx $file")

                    val yvij =
                        ktx_json_oneline.decodeFromString(
                            YtbVideoInfoJson.Companion.serializer(),
                            plmeta.videos[0].output_line
                        )

                    plmeta.title = yvij.playlist_title.orEmpty()
                    plmeta
                }
            }
            .map { listOf(it) }
//            .chunked(11)
            .forEach { chunk: List<PListMeta> ->
                val jstr = ktx_json_oneline.encodeToString(chunk)
                ss.plist_index.addDocuments(jstr).waitTaskFinished()
            }
    }

    /*

    todo 获得所有的列表数据 然后 insert meili-server

    获得所有的channel的基础数据 然后insert-server


     */


}

fun f_build_docs_and_chash(
    ymjs: Sequence<YtbMetaJson>,
    fromBookmakk: FirefoxBKServiceBIfc,
): Sequence<YtbVideoDoc> {
    var star5Cnt = 0
    var downloadingCnt = 0
    var allCnt = 0
    val yvds2 = ymjs
        .map { ymj: YtbMetaJson ->
            allCnt += 1
            val yvid = ymj.yvid!!

            YtbVideoDoc(
                id = ymj.yvid!!,
                title = ymj.ytb_info_json!!.title,
                meta_json = ymj,
                ytb_info_json = ymj.ytb_info_json!!,
                file_path = ymj.tmpMp4Path.NN("err62267"),
                star = fromBookmakk.getTagStar(yvid) ?: 0,
                tags = fromBookmakk.getTags(yvid.toYtbIdJava()),
                score = fromBookmakk.getTagScore(yvid.toYtbIdJava()) ?: 0,
                tag_downloading = fromBookmakk.checkTagDownload(yvid.toYtbIdJava()),
            ).also { vdoc ->
                if (vdoc.star == 5) {
                    star5Cnt += 1
                }
                if (vdoc.tag_downloading) {
                    downloadingCnt += 1
                }
            }.also { vdoc ->
                vdoc.chash = vdoc.cal_chash()
            }

        }

    log_info(
        "step64302 convert docs. " +
                "all: ${allCnt} " +
                "star5: $star5Cnt " +
                "downloading: $downloadingCnt " +
                ""
    )
    return yvds2
}


fun f_meili_clear_tasks_database(client: Client) {
    /*

不知道为何 自动清除task database的功能没有正常工作。
此处每次都手动清除。

雖然 Meilisearch 有 automatic task deletion，但我仍然建議 production 環境自己做定期清理。
例如每天：

DELETE /tasks?statuses=succeeded,failed,canceled
這個操作刪的是 task history，不是 index 裡面的 documents。Meilisearch 本身也提供 /tasks 的 deletion API。
     */
    val query = DeleteTasksQuery()
    query.statuses = listOf<String>(
        "succeeded",
        "failed",
        "canceled"
    ).toTypedArray()

    client.deleteTasks(query).waitTaskFinished(client)
}

