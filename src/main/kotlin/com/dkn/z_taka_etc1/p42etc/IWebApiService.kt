package com.dkn.z_taka_etc1.p42etc

import com.dkn.common.acommon.dkn_log_info
import com.dkn.dkmp.ytb.UserResItem
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc

interface IWebApiService {

    fun list_all_repoitems(): List<UserResItem>

    companion object {

    }
}


fun IWebApiService.Companion.build_simple(): IWebApiService {

    return object : IWebApiService {
        override fun list_all_repoitems(): List<UserResItem> {
            /*
title
    转换和提取
url
yvid
ychannel
ychannel_id
pic_info
    mp4-url
             */

            val cfgx = gbs.fileservice.cfgx
            val repo_base_core = appCtx.repo_service3.repo_base_core
            val repo_dest_core = appCtx.repo_service3.repo_dest_core


            return f_list_all_UserResItems(cfgx, repo_base_core, repo_dest_core)

        }
    }
}

fun f_list_all_UserResItems(
    cfgx: ConfigUnknownCIfc,
    repo_base_core: YtbRepoBag,
    repo_dest_core: YtbRepoBag
): List<UserResItem> {

    val fgooda = repo_base_core.FGoodmp4

    val lsta = fgooda.map { filemp4_to_userresitem(it) }

//    val ytb_allitems_dest: List<UserResItemJava> = fimport_导入ytbrepo以及DP目录下清单数据(
//        cfgx = cfgx,
//        repo_core = repo_dest_core
//    )

    val fgoodb = repo_dest_core.FGoodmp4

    val lstb: List<UserResItem> = fgoodb.map { filemp4_to_userresitem(it) }


//    val ytb_allitems: List<UserResItemJava> =
//        (ytb_allitems_base + ytb_allitems_dest).flatMap { listOf(it) + it.children }
//            .distinct()

    val rc = lsta + lstb
    dkn_log_info("step47864 return items: ${rc.size}")
    return rc
}