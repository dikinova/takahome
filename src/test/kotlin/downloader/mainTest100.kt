package downloader

import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.thread_sleep
import com.takahome.server.jcommon.loadResourceAsStr
import com.takahome.server.p33download.zetc.channel_tool.app_prepare_for_test
import java.io.File
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.seconds



/*
可以直接在idea IDE中启动。

启动之前 如何准备基础环境？




 */
suspend fun main() {


    println("step28375 test com.takahome.installer.main begin")

    /*
    加载 resource config_100.json文件 写入到 /app/conf/config.json


    todo
    启动的时候 创建线程 循环升级ytdlp软件


     */

    run {

        val cfjstr = loadResourceAsStr("config/config_test100.json")
        File("/app/conf/config.json").writeText(cfjstr)
    }


    try {

        app_prepare_for_test()
        thread_sleep(3.seconds)

        ftest202611()

//        ftest001()

        println("step28375 test com.takahome.installer.main end ok")

        //该函数永远不会返回。
        exitProcess(0)

    } catch (e: Exception) {

        appLogger.error(null, e)


    } finally {

        println("step28375 step finally")

//        app_ctx.stop_all_schedulers()

        println("step28375 test com.takahome.installer.main end error")

        exitProcess(-333)

    }


}



