package com.takahome.server.p33download.zetc

import com.dkn.common.acommon.log_info
import com.dkn.common.acommon.log_warn
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.ssh.bashScriptSshCheckServerOversea
import com.dkn.jvm.server.ssh.ssh_exec_cmd
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.config.ProxyConfig.Companion.appNetworkHttpProxy
//import com.takahome.server.p33download.user_data.appNetworkHttpProxy
import com.takahome.server.p33download.user_data.zqd.app_ssh_params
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
                    val msg = "curl check oversea-site proxy:$proxy url:$url"
                    log_info("step37675 start $msg")

                    val script = bashScriptSshCheckServerOversea(proxy = proxy, URL = url)

                    val sshParams = app_ssh_params
                    val pr = when {
                        sshParams != null -> {
                            val pr = ssh_exec_cmd(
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
                    delay(1000.milliseconds)
                }

        }.await()
    }
}