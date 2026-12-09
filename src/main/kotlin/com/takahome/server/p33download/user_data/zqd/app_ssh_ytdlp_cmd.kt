@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download.user_data.zqd

import com.dkn.common.acommon.NN
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.ssh.SSHCommandParamsIfc
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.config.AppConfigJson.Companion.getEnvPassword
import com.takahome.server.p33download.config.AppSSHConfig
import com.takahome.server.p33download.config.sshN
import kotlin.concurrent.atomics.ExperimentalAtomicApi


val app_ssh_params_NN_: SSHCommandParamsIfc
    get() {
        return app_ssh_params.NN("err35636 no ssh config")

    }

val app_ssh_params: SSHCommandParamsIfc? by lazy {

    val sshCfg: AppSSHConfig? = appCtx.appPara.sshN.firstOrNull()
//    val sshCfg = sshParams//appCtx.appPara.ssh[0]
    when {
        sshCfg != null -> {
            return@lazy object : SSHCommandParamsIfc {
                override val host: String = sshCfg.host
                override val username: String = sshCfg.username
                override val password: String = sshCfg.password
                override val port: Int = sshCfg.port
                override val command: String get() = AT3.unimplemented()
                override val onStdout: ((String) -> Unit)? = null
                override val onStderr: ((String) -> Unit)? = null
            }
        }

        else -> {
            return@lazy null
        }
    }

}

