package com.takahome.server.p33download.config

import kotlinx.serialization.Serializable


@Serializable
data class AppSSHConfig(
    val host: String,
    val port: Int = 22,
    val username: String,
    val password: String,
    /*
    类似于 export PATH=....
     */
    val exportPath: String? = null,
) {

    /*

    todo export-path

     */

    /*

        dev_mode == "frl" -> {
            object : ISSHCommandParams {
                override val host: String
                    get() = "192.168.8.31"
                override val username: String
                    get() = dknova
                override val password: String
                    get() = "pwdzh"
                override val port: Int
                    get() = 22
                override val command: String
                    get() = AT3.unimplemented()
                override val remoteDataDir: String
                    get() = rdir_sshserver
                override val onStdout: ((String) -> Unit)?
                    get() = null
                override val onStderr: ((String) -> Unit)?
                    get() = null
            }

     */

    companion object {


    }


}