package org.example.project.p50view_model

import androidx.compose.runtime.mutableStateOf
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.EUserResItem
import com.dkn.common.acommon.ffbmk_tags_LLs
import com.dkn.common.acommon.reg_spaces
import com.dkn.dkmp.ytb.QueryRequest
import com.dkn.jvm.bcommon.log2_debug
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import com.takahome.server.jcommon.MyGuidJava
import com.takahome.server.jcommon.UserResItemJava
import org.example.project.p70ui.GlobalState


class MyViewModelC() {
    val query = mutableStateOf(QueryRequest())

    lateinit var cfg: ConfigUnknownCIfc
    lateinit var gs: GlobalState

    val su by lazy { IServiceUI.build_su() }

    var items_left_u100_dirs: List<UserResItemJava> = listOf()
    var items_right_u102_urls: List<UserResItemJava> = listOf()

    fun updatequery() {
        f_updatedata()
    }

    val cpb_dir_a = compareBy<UserResItemJava>({ it.ychannel }, { it.title })

    private fun f_updatedata() {
        log2_debug("step28115 updatedata ${query.value}")
        val all_datasource_eles: List<UserResItemJava> = gs.fserv.list_all_resitems(query.value.datasource)

        val qvalue by lazy { query.value }

        val cfg = gs.cfg

        when {

            query.value.datasource == EDatasourceType.firefox_bookmark -> {

                val elestagm: Map<String, List<UserResItemJava>> = all_datasource_eles.asSequence()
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
                    .sortedWith(cpb_dir_a)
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
                    .filter { it.type == EUserResItem.dir }
                    .sortedWith(cpb_dir_a)
                    .take(cfg.NMax)
                    .toList()
            }
        }

        val dir_guids = items_left_u100_dirs.associateBy { it.guid }
        log2_debug("dir_guids ${dir_guids.size}")

        val children_guids by lazy {
            setOf<MyGuidJava>()
//            dir_guids[query.value.dir_guid]!!
//                .children
//                .map { it.guid }
//                .toSet()
        }

        fun f_match_query(mri: UserResItemJava): Boolean {
            var ok = true
            val dir_ok: Boolean = when {
                qvalue.dir_guid == null -> true
                else -> {
                    when {
                        qvalue.datasource == EDatasourceType.firefox_bookmark -> {
                            mri.guid in children_guids
                        }

//                            else -> qvalue.curr_dir_guid == mri.tmpParentGuid
                        else -> {
                            mri.guid in children_guids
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


        items_right_u102_urls = all_datasource_eles.asSequence()
            .filter { it.type == EUserResItem.url }
            .filter { true || it.tmpParentGuid == null || it.tmpParentGuid in dir_guids }
            .filter { mri -> f_match_query(mri) }
            .sortedWith(cpb_dir_a)
            .sortedBy { if (!su.items_random_order) 0 else it.ctime.hashCode() }
            .toList()
    }

    companion object {
        fun build_a(cfg: ConfigUnknownCIfc, gs: GlobalState): MyViewModelC {
            val vm = MyViewModelC()
            vm.cfg = cfg
            vm.gs = gs
            vm.updatequery()
            return vm

        }
    }
}

