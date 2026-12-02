package com.takahome.server.script

import com.dkn.common.acommon.splitLinesSimple2025aTextPreprocessor
import com.takahome.server.p30service.web.compo.format_date_simple_10
import com.takahome.server.script.search_template.tpl_category_demo_01
import java.time.LocalDate

interface IPlugin {
    fun name(): String = "task"

    fun execute(input: String): String = ""
    fun searchTemplates() = tpl_category_demo_01()

    companion object {

        val _default by lazy { BasePlugin() }

        fun LocalDate.toSolrDayInt(): Int {
            return this.atStartOfDay()
                .format_date_simple_10()
                .replace("-", "")
                .toInt()
        }

        fun String.splitLinesSimpleA(): List<String> {
            return this.splitLinesSimple2025aTextPreprocessor()
        }


    }
}


open class BasePlugin(
    val taskId: String = "dummy-id",
) : IPlugin {

    fun log(message: String) {
        println("[$taskId] $message")
    }
}


