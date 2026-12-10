package com.dkn.z_taka_etc.p42etc

import com.dkn.common.acommon.log_debug
import com.dkn.jvm.bcommon.log2_debug
import com.google.inject.AbstractModule
import com.takahome.server.jcommon.UserResItemJava
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc

class DownloadServerModuleOLD3 : AbstractModule() {
    override fun configure() {
        val cfgx = ConfigUnknownCIfc.Companion.curr
        log_debug("step75522")

        lateinit var repo_base_core: YtbRepoBag// = app_ctx.repo_service.repo_base_core

        val user_repo = UserRepoPojo().apply {
            if (false) {
                val its2: List<UserResItemJava> = fimport_导入用户个人目录下主文档数据(cfg = cfgx)
                item_root.children.addAll(its2)
            }
        }

        run {
            val fileserve: MyFileService = f_build_service(cfg = cfgx, user_repo = user_repo, ytb_repo = repo_base_core)
            IFilesService.Companion.curr = fileserve
            bind(IFilesService::class.java).toProvider { fileserve }


        }

        run {

            val wapis = IWebApiService.Companion.build_simple()

            bind(IWebApiService::class.java).toProvider { wapis }

        }


    }
}