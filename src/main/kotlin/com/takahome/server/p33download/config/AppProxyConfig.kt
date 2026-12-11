package com.takahome.server.p33download.config

import com.dkn.common.acommon.trimToNull
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson.Companion.replaceEnv
import kotlinx.serialization.Serializable

@Serializable
class AppProxyConfig(
    // http://xxxx:1234
    val url: String,
    val port: Int? = null,
) {
    fun urlReplaceEnv(): String? = url.trimToNull()?.replaceEnv()

    companion object {

        @Suppress("HttpUrlsUsage")
        fun appNetworkHttpProxy(): String? {
            val info = appPara.http_proxy?.urlReplaceEnv()
            return info
        }
    }

}