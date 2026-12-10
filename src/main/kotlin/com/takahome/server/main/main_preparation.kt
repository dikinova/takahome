@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.main

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.log_warn
import com.dkn.common.acommon.ytb.VideoServerRoutes
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.installer.InstallAppIfc.Companion.RunLevel49_InitCommonOK
import com.takahome.server.jcommon.etc.parseNumberWithSuffix
import com.takahome.server.jcommon.memory.JvmInfo
import com.takahome.server.jcommon.memory.f_auto_force_FULLGC
import com.takahome.server.p30service.CommonServiceIfc
import com.takahome.server.p30service.CommonServiceImpl
import com.takahome.server.p30service.UserDataServiceIfc
import com.takahome.server.p30service.bookmark.FirefoxBKServiceBIfc
import com.takahome.server.p30service.etc.AppDirLayout.Companion.app_check目录读写权限
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.jobs.main_common_jobs
import com.takahome.server.p30service.pgsql.InitCommonParaIfc
import com.takahome.server.p30service.pgsql.PgsqlDataBaseService
import com.takahome.server.p30service.redis.AppRedisConfig
import com.takahome.server.p30service.web.WebApp
import com.takahome.server.p33download.AppContext
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson
import com.takahome.server.p33download.config.AppConfigJson.Companion.ENVKEY_TKH_HTTP_PROXY
import com.takahome.server.p33download.config.AppConfigJson.Companion.getEnvStr
import com.takahome.server.p33download.config.AppConfigJson.Companion.getEnv_Tkh_host_ip
import com.takahome.server.p33download.config.AppConfigJson.Companion.replaceEnv
import com.takahome.server.p33download.jobs.IMyWrapper
import com.takahome.server.p33download.service.mp4_r_para_init
import com.takahome.server.p33download.starter.app_timer_scheduler_slow
import com.takahome.server.p33download.user_data.zxxx.UserDataServiceImplA
import com.takahome.server.p33download.user_data.zxxx.f_list_DownUrlsRes
import com.takahome.server.p33download.ytdlp.video.VNameHandlerIfc
import java.io.File
import kotlin.concurrent.atomics.ExperimentalAtomicApi


fun appSetRunLevel(level: Int) {
    appLogger.info("step57958 runlevel $level")
    appCtx.runLevel.store(level)
}


fun mainInitPreparationCommon(para: InitCommonParaIfc) {
    val inst = appEnvInstance

    run {
        /*
        如果环境变量 tkh-host-ip没有设置 则将docker中缺省使用的 host-name常量 写入到properties中
        java中是不能写入环境变量的。只能读取环境变量。
        replaceEnv()函数会优先从properties中读取。
        host-ip暂时没有使用。
         */
        if (getEnv_Tkh_host_ip() != null) {
            System.setProperty(
                AppConfigJson.ENVKEY_host_ip,
                getEnv_Tkh_host_ip().NN("err88740")
            )
        }

        //确保 https_proxy 环境变量的存在
        System.setProperty(
            ENVKEY_TKH_HTTP_PROXY,
            getEnvStr(ENVKEY_TKH_HTTP_PROXY, "")
        )


    }


    AppContext._current = AppContext(
        fetch_files_url = null,
    )

    //调用app-para本身也是对用户配置数据的校验。
    VideoServerRoutes.site_prefix = appPara.site_prefix

    WebApp.start()

    run {

        IMyWrapper.Loge_Default_normal = appLogger.atInfo()
        IMyWrapper.Loge_Default_error = appLogger.atWarn()

        CommonServiceIfc.current = CommonServiceImpl()
        CommonServiceIfc.current_inited.set(true)

        //--------------------------------

        appPara.check()

        appSetRunLevel(11)


        if (appPara.dev_para_auto_force_fullgc) {
            appLogger.warn("warn42182 start auto force fullgc")
            f_auto_force_FULLGC()
        }


//        AT2.record_cnt(AT2.RecordLogError, inc = 0)
//        AT2.record_cnt(AT2.RecordLogWarn, inc = 0)


        File(appDirLayout.app_index_publicInfo_dir, "$inst-jvm_info.txt")
            .writeText(JvmInfo.getJvmInfo())

        run {
            //如果在docker中运行 这个pid始终是1 只能在host中才能看到真实的pid
            // docker <container> top
            val pid = ProcessHandle.current().pid()
            File(appDirLayout.app_index_publicInfo_dir, "$inst-process_info.txt")
                .writeText(
                    """
            Process ID: $pid                    
                """.trimIndent()
                )
        }


        appSetRunLevel(12)

        PgsqlDataBaseService.build_curr(para)


        appSetRunLevel(13)

        //check redis
        if (true) {
            val rclient = AppRedisConfig.buildRedissonClient(appPara.redis!!)
            log_info("step39852 redis connected. ${appPara.redis!!.url}")

        }


        appSetRunLevel(15)

        UserDataServiceIfc._curr = UserDataServiceImplA().apply { service_init() }


        appSetRunLevel(16)

        appCtx.userdata_service.curr_user_dir()

        FirefoxBKServiceBIfc.buildCurr()

        appSetRunLevel(16)

        log_info("step26600 proxy ${appPara.http_proxy?.url?.replaceEnv()}")

        if (false) {
            f_list_DownUrlsRes(UserDataServiceIfc._curr)
        }

        app_check目录读写权限()


        appSetRunLevel(19)

        log_info("step41534 para 每日错误限制 ${appPara.max_daily_errors}")

    }

    L必要的初始化检查@ run {
        //初始化para数据
        ATAssert(appPara.down_max_rate.parseNumberWithSuffix() > 0) { "err15301 config error down_max_rate" }

        app_timer_scheduler_slow.submit {

            if (appCtx.repo_service_base.MP4ids_ids().count() == 0) {
                log_warn("warn68852 data maybe empty")
            }
        }

        L初始化rid@ run {
            val rValue = mp4_r_para_init(appCtx.repo_service_base.list_cttdir_names())
            VNameHandlerIfc._r_id.set(rValue)
        }

        appSetRunLevel(29)

    }

    if (para.startJobs) {
        main_common_jobs()
    }

    appSetRunLevel(RunLevel49_InitCommonOK)
    appLogger.info("step16315 main preparation end")
}

