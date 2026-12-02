package com.takahome.server.p33download.starter

import com.dkn.jvm.dcommon.AT2
import com.takahome.installer.InstallAppIfc.Companion.RunLevel59_InitDownloaderOK
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.main.appSetRunLevel
import com.takahome.server.p33download.AppContext
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.main_downloader_jobs

fun mainInitDownloader() {

    AT2.recordCnt(TakaServerLogEvent.v2130_DownVideoErr, inc = 0)

    run LCheckInnerYtdlp@{
        //todo 打印当前ytdlp版本 log-info

        //todo 升级ytdlp版本到最新版本。打印日志。
        // 每次升级，如果升级成功并版本发生改变 记录log-warn日志。事件计数。

        //注册任务 周期升级ytdlp到最新版本。slow 6个小时执行一次。

        val cmd = appPara.sys_update_ytdlp_cmd

        /*
        如此 所有访问ytdlp程序的函数，都必须通过redis获得锁才能执行？
            暂时不需要。仅仅需要内存内部的锁即可。
            或者 这种redis锁 需要进行特别的设置。



         */

    }



    main_downloader_jobs()

    appSetRunLevel(RunLevel59_InitDownloaderOK)


}