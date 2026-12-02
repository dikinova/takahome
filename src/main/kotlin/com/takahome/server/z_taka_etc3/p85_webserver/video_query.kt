package com.takahome.server.z_taka_etc3.p85_webserver

//import com.dkn.akmp.ytb.UserResItem
import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.*
import com.dkn.dkmp.ytb.IServiceUIKmp
import com.dkn.dkmp.ytb.QueryRequest
import com.dkn.dkmp.ytb.QueryResult
import com.dkn.dkmp.ytb.UserResItem
import com.dkn.jvm.bcommon.toJsonStringPretty_fastjson2
import com.dkn.jvm.dcommon.AT3
import com.dkn.z_taka_etc1.p42etc.IFilesService
import com.dkn.z_taka_etc1.p42etc.gbs
import com.takahome.server.jcommon.MyGuidJava
import com.takahome.server.jcommon.UserResItemJava
import com.takahome.server.jcommon.compare_UserResItemKmp_dir_java
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import kotlinx.serialization.json.Json

fun ipr(s: Any) = if (true) log_info(s) else log_debug(s)

fun f_videos_query(
    cfg: ConfigUnknownCIfc,
    fs: IFilesService,
    su: IServiceUIKmp,
    req: QueryRequest,//
): QueryResult {
    ipr("step28115 videos-query ${req}")


    val ytb_allitems: List<UserResItem> = gbs.api_service.list_all_repoitems()


    val riskmp = ytb_allitems//fs.list_all_resitems(req.datasource)
    ipr("step29409 ${riskmp.size}")


    val all_datasource_eles: List<UserResItemJava> =
        f_simple_cvt2(riskmp)//.map { f_simple_cvt(it) }// faa(riskmp)


    val qvalue = req

    var items_left_u100_dirs: List<UserResItemJava> = listOf()
    var items_right_u102_urls: List<UserResItemJava> = listOf()

    when {

        req.datasource == EDatasourceType.firefox_bookmark -> {
            AT3.unimplemented()

            val elestagm: Map<String, List<UserResItemJava>> = mapOf()
            all_datasource_eles.asSequence()
                .map { urit -> urit.tag_list().map { kw -> Pair(kw, urit) } }
                .flatten()
                .groupBy({ it.first }, { it.second })

            val dirs = elestagm.keys.asSequence()
                .map { tag ->
                    UserResItemJava(
                        guid = MyGuidJava.fromTag(tag),// "bmktag-${tag}",
                        title = tag,
                        type = EUserResItem.dir,
                        datasource = EDatasourceType.firefox_bookmark,
                        children = elestagm[tag]!!.toMutableList()
                    )

                }

            val higher_orders: List<String> = ffbmk_tags_LLs +
                    "todo TODO".trim().split(reg_spaces)
            val lower_orders = "ok OK".trim().split(reg_spaces)

            items_left_u100_dirs = dirs.asSequence()
                .filter { it.type == EUserResItem.dir }
                .sortedWith(compare_UserResItemKmp_dir_java)
                // 特定的LL2等标签排在最前面
                .sortedBy {
                    when {
                        it.title in higher_orders -> 0
                        it.title in lower_orders -> 1000
                        else -> 500
                    }
//                        if (it.title in higher_orders) 0 else 1
                }
                .take(cfg.NMax)
                .toList()
        }

        else -> {
            items_left_u100_dirs = all_datasource_eles.asSequence()
                .filter { true || it.type == EUserResItem.dir }
                .sortedWith(compare_UserResItemKmp_dir_java)
                .take(cfg.NMax)
                .toList()
        }
    }

    val dir_guids: Map<MyGuidJava, UserResItemJava> = items_left_u100_dirs.associateBy { it.guid }
    ipr("dir_guids ${dir_guids.size}")

    val children_guids: Lazy<Set<MyGuidJava>> = lazy {
        setOf()
//        dir_guids[MyGuidJava(req.dir_guid.value)]!!
//            .children
//            .map { it.guid }
//            .toSet()
    }

    fun f_match_query(mri: UserResItemJava, children_guids: Lazy<Set<MyGuidJava>>): Boolean {
        var ok = true
        val dir_ok: Boolean = when {
            qvalue.dir_guid == null -> true
            else -> {
                when {
                    qvalue.datasource == EDatasourceType.firefox_bookmark -> {
                        mri.guid in children_guids.value
                    }

//                            else -> qvalue.curr_dir_guid == mri.tmpParentGuid
                    else -> {
                        mri.guid in children_guids.value
                    }
                }
            }
        }


        val keywords_ok =
            if (qvalue.keywords.isEmpty()) {
                true
            } else {
                qvalue.keywords.any { w ->
                    val wl = w.lowercase()
                    wl in su.item_title(mri.yvid!!).orEmpty().lowercase()
                            || wl in mri.yvid!!.lowercase()
                }
            }

        val score_ok = if (qvalue.score == null) true else true

        return dir_ok && keywords_ok && score_ok
    }


//        items_right_u102_urls = listOf()
    val rs102: List<UserResItemJava> = all_datasource_eles.asSequence()
        .filter { it.type == EUserResItem.url }
        .filter { true || it.tmpParentGuid == null || it.tmpParentGuid in dir_guids }
        .filter { mri -> true || f_match_query(mri, children_guids) }
        .sortedWith(compare_UserResItemKmp_dir_java)
        .sortedBy { if (!su.items_random_order) 0 else it.ctime.hashCode() }
        .toList()

    items_right_u102_urls = rs102

    val qr = QueryResult(
        eles = ytb_allitems,// f_simple_cvt(all_datasource_eles),
        items_left_u100_dirs = f_simple_cvt(items_left_u100_dirs),
        items_right_u102_urls = f_simple_cvt(items_right_u102_urls),
        total_cnt = all_datasource_eles.size
    )
    ipr("step22605 ${qr.toSimpleStr()}")

    return qr
}

fun f_simple_cvt(rk: List<UserResItemJava>): List<UserResItem> {
    /*
    这是一个临时的简化的方案，通过string进行中转。性能会比较受影响。
     */
    return rk.map { uri: UserResItemJava ->
        val jstr = uri.toJsonStringPretty_fastjson2()
        val user = Json.decodeFromString<UserResItem>(jstr)
        user
    }
}

fun f_simple_cvt2(rk: List<UserResItem>): List<UserResItemJava> {
    /*
    这是一个临时的简化的方案，通过string进行中转。性能会比较受影响。
     */
    return rk.map { uri ->
        val jstr = Json.encodeToString(uri)
//        val jstr = uri.toJsonStringPretty_fastjson()
//        val user = Json.decodeFromString<UserResItemJava>(jstr)
        val user = JSON.parseObject(jstr, UserResItemJava::class.java)
        user
    }
}

/*




title
    转换和提取
url
yvid
ychannel
ychannel_id
pic_info
    mp4-url


      "guid": {
        "value": "lNTd_Sj9C8Q"
      },
      "title": "[NA]-长江存储爆提前量产!台湾记忆体股倒一片...南亚科.华邦电等多档摔跌停｜非凡财经新闻｜20260202.[lNTd_Sj9C8Q].mp4",
      "type": "url",
      "datasource": "ytbrepo",
      "cids": [],
      "mtime": 0,
      "url": null,
      "yvid": null,
      "ychannel": null,
      "ychannel_id": null,
      "ui_order": 100,
      "tags": null,
      "typeCode": 0,
      "pic_info": null,
      "children": [],
      "tmpParentGuid": null,
      "id": "lNTd_Sj9C8Q",
      "md_ctt": null,
      "zff_bmk": null,
      "zuser_append": null
    }



 */