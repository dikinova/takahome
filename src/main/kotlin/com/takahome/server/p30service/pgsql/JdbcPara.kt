package com.takahome.server.p30service.pgsql

import com.takahome.server.p33download.config.AppConfigJson
import kotlinx.serialization.Serializable

@Serializable
data class JdbcPara(
    var jdbcUrl: String = "",
    var username: String? = null,
//    var password: String? = null,
) {
    companion object {

        val _default = JdbcPara().apply {
            jdbcUrl = "jdbc:postgresql://localhost:5432/takahome_app_prod"
            username = AppConfigJson.conf_dbname_default
//            password = "helloworld123"
        }
    }
}