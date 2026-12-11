package com.takahome.server.p33download.zetc

import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.log_warn
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.ssh.ProcessResultIfc
import com.dkn.jvm.server.ssh.bashScriptUrlConnect
import com.dkn.jvm.server.ssh.sshExecCmd
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.config.AppProxyConfig.Companion.appNetworkHttpProxy
import com.takahome.server.p33download.user_data.zdkn.appSshParams
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.time.Duration.Companion.milliseconds

fun checkSiteOverseaConnection() {
    /*
    应该使用多个url进行测试 不能仅仅测试一个网址
     */
    runBlocking {

        AT3.corIoScope.async {
            appCtx.appPara.sys_para_check_oversea_urls.shuffled()
                .take(4)
                .forEach { url ->
                    val proxy = appNetworkHttpProxy()
                    val pr = checkUrlByProxy(proxy, url)
                    val suffix = if (pr.success) "Ok" else "Err"
                    AT2.recordCnt(
                        TakaServerLogEvent.v2120_CheckProxy + suffix,
                        t = true,
                        msg = "check proxy:$proxy url:$url"
                    )

                    delay(1000.milliseconds)
                }

        }.await()
    }
}

suspend fun checkUrlByProxy(proxy: String?, url: String): ProcessResultIfc {
    val msg = "curl check proxy:$proxy url:$url"
    log_info("step37675 start $msg")

    val script = bashScriptUrlConnect(httpsProxy = proxy, url = url)

    val sshParams = appSshParams
    val pr: ProcessResultIfc = when {
        sshParams != null -> {
            val pr = sshExecCmd(
                cmd = script,
                params = sshParams
            )
            pr
        }

        else -> {
            val pr = appCtx.cmdRunner.run_process_b(cmd = script, verbose = false)
            pr
        }
    }

    if (pr.success) {
        log_info("step37675 check ok. $msg")
    } else {
        log_warn("step37675 check error. $msg")
    }
    return pr
}