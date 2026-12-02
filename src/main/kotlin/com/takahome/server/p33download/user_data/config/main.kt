package com.takahome.server.p33download.user_data.config

import com.takahome.server.p33download.config.AppConfigJson
import com.takahome.server.p33download.config.AppConfigJson.Companion.user_json_pretty


fun main() {


    val ucf = AppConfigJson.load_default_local_dev_2025()

    println(user_json_pretty.encodeToString(ucf))
}