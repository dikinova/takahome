package downloader

import com.dkn.jvm.bcommon.appLogger
import com.takahome.server.jcommon.loadResourceAsStr
import com.takahome.server.p33download.zetc.channel_tool.appPrepareForTest
import java.io.File
import kotlin.system.exitProcess


/*

可以直接在idea IDE中启动。这是非常重要的。方便直接对ytdlp的接口功能进行调试和测试。

启动之前 如何准备基础环境？

cd ../takahome

fish tetc/start-test-base.fish


删除所有容器 会保留对应的volumes
sudo podman rm testdb-postgres testdb-redis testdb-solr



 */
suspend fun main() {


    println("step28375 test main begin")

    /*
    加载 resource config_100.json文件 写入到 /app/conf/config.json


    todo
    启动的时候 创建线程 循环升级ytdlp软件


     */

    if (true) {
        //如果源文件没有变动 那么可以不用重写 用以前写入的文件即可。
        val cfjstr = loadResourceAsStr("config/config_test100.json")
        File("/app/conf/config.json").writeText(cfjstr)
    }


    try {

        appPrepareForTest()

        ftest202611()

        println("step28375 test main end ok")

        exitProcess(0)

    } catch (e: Exception) {

        appLogger.error(null, e)


    } finally {

        println("step28375 step finally")

        println("step28375 test main end error")

        exitProcess(72)

    }


}



