package org.example.project.p50view_model

import com.dkn.common.acommon.AtSys
import com.dkn.jvm.ytbtool.toYtbIdJava


import com.takahome.server.jcommon.UserResItemJava
import org.example.project.p70ui.GlobalState


interface IServiceUI {
    val gs: GlobalState

    val items_random_order get() = true

    fun img_file(yvid: String) = gs.fserv.ytb_repo_core.img_file(yvid.toYtbIdJava())

//    fun video_metajson(yvid: String) = gs.fserv.ytb_repo.video_metajson(yvid.toYtbid())

    fun details_info(yvid: String, with_metajson: Boolean = false): YvDetailsPojo {
        val fserv = gs.fserv

        val ffit = fserv.ffbookmarks_yidmap[yvid]
        val ytbit = fserv.ytb_yidmap[yvid]
        if (with_metajson) {
            ytbit?.zytb_ditem?.metajson = fserv.ytb_repo_core.video_metajson(yvid.toYtbIdJava())

        }

        val userit = fserv.user_yidmap[yvid]

        return YvDetailsPojo(
            ffit = ffit,
            ytbit = ytbit,
            userit = userit
        )


    }

    fun item_title(yvid: String): String? {
        val dif = details_info(yvid, with_metajson = false)

        fun takeit(it: String): Boolean = it != "null" && it.isNotBlank()


        fun fuit2(uit: UserResItemJava?): String? {
            uit?.title
                ?.takeIf { takeit(it) }
                ?.let { return it }

            uit?.zytb_ditem
//                ?.let { return it.metajson?.name?.trimToNull() }
                ?.let { return mp4file_base_title(it.file) }
                ?: return null

        }

        fun fuit(_uit: UserResItemJava?): String? {
            return fuit2(_uit)
            _uit?.title
                ?.takeIf { takeit(it) }
                ?.let { return it }
                ?: return null
        }



        fuit(dif.userit)?.let { return it }
        AtSys.log_trace("step602981 $yvid")
        fuit(dif.ffit)?.let { return it }
        AtSys.log_trace("step602982 $yvid ")

        fuit(dif.ytbit)?.let { return it }
        AtSys.log_trace("step602983 $yvid")

        return null

    }

    companion object {

        fun build_su(): IServiceUI {
            val _gs = GlobalState.curr_gs

            return object : IServiceUI {

                override val gs: GlobalState
                    get() = _gs
            }

        }
    }
}