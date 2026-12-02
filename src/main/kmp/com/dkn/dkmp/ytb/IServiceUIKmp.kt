package com.dkn.dkmp.ytb

import com.dkn.common.acommon.AtSys
import com.dkn.dkmp.http.INetFetcher

interface IServiceUIKmp {
    val gs: GlobalStateKmp

    val items_random_order get() = true


    val netfetcher: INetFetcher get() = INetFetcher.Companion.curr// INetFetcher.simple()

//    fun img_file(yvid: String) = gs.fserv.ytb_repo_core.img_file(yvid.toYtbID())

//    fun video_metajson(yvid: String) = gs.fserv.ytb_repo.video_metajson(yvid.toYtbid())

    fun details_info(yvid: String, with_metajson: Boolean = false): YVideoDetailsPojoKmp {
//        val fserv = gs.fserv

//        val ffit = fserv.ffbookmarks_yidmap[yvid]
//        val ytbit = fserv.ytb_yidmap[yvid]
//        if (with_metajson) {
//            ytbit?.zytb_ditem?.metajson = fserv.ytb_repo_core.video_metajson(yvid.toYtbID())
//
//        }
//
//        val userit = fserv.user_yidmap[yvid]

        return YVideoDetailsPojoKmp(
            ffit = null,
            ytbit = null,
            userit = null
        )


    }

    fun item_title(yvid: String): String? {
        val dif = details_info(yvid, with_metajson = false)

        fun takeit(it: String): Boolean = it != "null" && it.isNotBlank()


        fun fuit2(uit: UserResItem?): String? {
            uit?.title
                ?.takeIf { takeit(it) }
                ?.let { return it }

            return null

//            uit?.zytb_ditem
////                ?.let { return it.metajson?.name?.trimToNull() }
//                ?.let { return mp4file_base_title(it.file) }
//                ?: return null

        }

        fun fuit(_uit: UserResItem?): String? {
            return fuit2(_uit)
            _uit?.title
                ?.takeIf { takeit(it) }
                ?.let { return it }
                ?: return null
        }


//        fuit(dif.userit)?.let { return it }
        AtSys.log_trace("step602981 $yvid")
//        fuit(dif.ffit)?.let { return it }
        AtSys.log_trace("step602982 $yvid ")

//        fuit(dif.ytbit)?.let { return it }
        AtSys.log_trace("step602983 $yvid")

        return null

    }

    companion object {


        lateinit var curr: IServiceUIKmp

        fun build_su(): IServiceUIKmp {
            val _gs = GlobalStateKmp.curr_gs

            return object : IServiceUIKmp {

                override val gs: GlobalStateKmp
                    get() = _gs
            }

        }
    }
}