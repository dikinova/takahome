package com.takahome.server.script.test

import com.takahome.server.script.IPlugin
import groovy.lang.Binding
import groovy.lang.GroovyShell
import java.io.File

object ScriptLoader {


    fun loadscript(): String {
        val dir = "/media/f/UDIKIB/takahome/zetc/n142parser/zqd_data2"
        val s = File(dir, "script/user.groovy").readText()
        return s
    }

    fun loadTask(script: String): IPlugin {

        val shell = GroovyShell(
            this::class.java.classLoader,
            Binding()
        )

        val result = shell.evaluate(script)

        return result as IPlugin
    }


}


fun main() {
    val str = ScriptLoader.loadscript()
    val itask=ScriptLoader.loadTask(str)

    println(itask.name())


    val dir = "/media/f/UDIKIB/takahome/zetc/n142parser/zqd_data2"
    val s = File(dir, "script/user.kts")

    val itask2=loadKTSScript(s)
    println(itask2.name())






}

