@file:Suppress("KotlinUnreachableCode")

package com.takahome.server.main


import com.dkn.jvm.bcommon.dk_ignore_exception
import com.takahome.server.APPVERSION
import com.takahome.server.jcommon.etc.LogInitializer
import com.takahome.server.main.args.TakaAppParser
import net.sourceforge.argparse4j.inf.Namespace
import org.slf4j.event.Level
import java.io.File
import kotlin.system.exitProcess


fun main(args: Array<String>) {

    run{
        val userId = getCurrentUserId()
        val firstMsg = """
        takahome version:${APPVERSION} userId:$userId
    """.trimIndent().trim()
        println(firstMsg)

        run checkDir@{
            val aout = "/takahome: " + cmdLs(File("/takahome")).second.trim()
            val bout = "/takahome/work: " + cmdLs(File("/takahome/work")).second.trim()
            println(aout)
            println(bout)

            writeStampFile()
        }
    }

    val ns: Namespace? = TakaAppParser.parse_args(args)
    if (ns == null) {
        println("exit system 0")
        exitProcess(0)
        return
    }

    val starterPara: AppStarterParaIfc = fromNamespace(ns)

    starterPara.initLogger()

    dk_ignore_exception(loge_level_default = Level.ERROR) {
        startTakaServer(starterPara)
    }

}


private fun fromNamespace(ns: Namespace): AppStarterParaIfc {

    return object : AppStarterParaIfc {
        override fun subcmd(): String? = ns.getString("command")

        override fun isProd(): Boolean = ns.getBoolean("prod")

        override fun initLogger() {


            when (subcmd()) {

                in listOf(
                    AppStarterSubcmd.hello.name
                ) -> {

                }

                in listOf(
                    AppStarterSubcmd.check.name
                ) -> {
                    LogInitializer.initLogbackByClasspath("log/logback.xml")

                }

                else -> {
                    LogInitializer.initLogbackByClasspath("log/logback.xml")

                }

            }


        }
    }
}




