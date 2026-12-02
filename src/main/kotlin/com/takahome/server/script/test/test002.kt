package com.takahome.server.script.test


import com.takahome.server.script.IPlugin
import java.io.File
import kotlin.script.experimental.api.ResultValue
import kotlin.script.experimental.api.ScriptCompilationConfiguration
import kotlin.script.experimental.api.ScriptEvaluationConfiguration
import kotlin.script.experimental.api.valueOrThrow
import kotlin.script.experimental.host.toScriptSource
import kotlin.script.experimental.jvm.baseClassLoader
import kotlin.script.experimental.jvm.dependenciesFromCurrentContext
import kotlin.script.experimental.jvm.jvm
import kotlin.script.experimental.jvmhost.BasicJvmScriptingHost


fun loadKTSScript(scriptFile: File): IPlugin {

    val compilationConfiguration = ScriptCompilationConfiguration {
        jvm {
            dependenciesFromCurrentContext(
                wholeClasspath = true
            )
        }
    }

    val evaluationConfiguration = ScriptEvaluationConfiguration {
        jvm {
            baseClassLoader(IPlugin::class.java.classLoader)
        }
    }

    val result = BasicJvmScriptingHost().eval(
        scriptFile.toScriptSource(),
        compilationConfiguration,
        evaluationConfiguration
    )

    result.reports.forEach {
        println(it.message)
    }


    val evaluationResult = result.valueOrThrow()

    return when (val value = evaluationResult.returnValue) {
        is ResultValue.Value -> value.value as IPlugin
        else -> error("KTS 腳本沒有返回 ITask 對象：$value")
    }


//    return result.valueOrThrow().returnValue.scriptInstance as ITask
}