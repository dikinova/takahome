@file:Suppress("IntroduceWhenSubject", "KotlinConstantConditions", "RedundantNullableReturnType")

package com.takahome.server.p33download.starter

import com.dkn.common.acommon.size_1MB
import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import com.dkn.jvm.bcommon.geturl
import com.dkn.z_taka_etc1.p42etc.old.path_mnt_q
import com.takahome.server.p33download.zetc.MyLoggingThreadFactory
import java.io.File
import java.time.Duration
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService


val path_audiobooks_dir_q_audiobooks by lazy {
    File("${path_mnt_q}/zqd_data/HomeShareEnglish/audiobooks2025/")
}


val v元数据查询损耗 = 0.95

val video_average_size_about = size_1MB * 50

val app_list_repo_files_timeout: Duration by lazy {
    Duration.ofMinutes(44)
}

//val app_cfg_ytb_download_video_para_use_firefox_cookies: Boolean?
//    get() {
//        return app_para.dev_para_use_cookies_from_firefox
//    }


val app_timer_scheduler_fast: ScheduledExecutorService by lazy {
    /*
//    Executors.newSingleThreadScheduledExecutor()
    注意 这个log功能似乎并不生效 在日志中并没有看到信息。
    而且也不会阻止job的直接退出（发生异常的时候）。
    加入其中的job 尽量不要超过1分钟的执行时间？

     */

    val executor = Executors.newScheduledThreadPool(
        1,
        MyLoggingThreadFactory()
    )
    executor

}

val app_timer_scheduler_slow: ScheduledExecutorService by lazy {
    /*
    注意 这个log功能似乎并不生效 在日志中并没有看到信息。
    而且也不会阻止job的直接退出（发生异常的时候）。

    执行时间不要超过20分钟？

     */

    val executor = Executors.newScheduledThreadPool(
        1,
        MyLoggingThreadFactory()
    )

    executor

}

val app_timer_scheduler_veryslow: ScheduledExecutorService by lazy {
    /*
    注意 这个log功能似乎并不生效 在日志中并没有看到信息。
    而且也不会阻止job的直接退出（发生异常的时候）。

    这个timer中加载的事件 执行时间不要超过90分钟？


    java中 对于ScheduledExecutorService对象 其submit()函数 可以用来异步的执行任务吗？
        ScheduledExecutorService 接口继承自 ExecutorService，而 submit() 方法正是定义在父接口中的。根据 Oracle 官方文档的明确说明，通过 ExecutorService 的 submit 方法提交的命令，会被调度为请求延迟为零的任务

     */

    val executor = Executors.newScheduledThreadPool(
        1,
        MyLoggingThreadFactory()
    )

    executor

}


val app_repo_yvid_probe探针数据: Set<String> by lazy {

    val s = """
        
//s盘没有固定的数据 理论上都可以移动到其他目录。
        
//H        
lSGN-BNLRwU
G4EA0RzHod0

//R
rKfHIVvYHgg

    """.trimIndent()
        .splitLinesSimple2025aTextPreprocessor()
        .toSet()

    s


}


fun download_urldata_webfile(fn: String): String {
    return geturl("http://192.168.0.219:8015/2025etc/ytb_urls/$fn")
        .also { (url, rstr) ->
            assert(rstr!!.length > 10) { "err70509. url:$url" }
        }.second!!
}





