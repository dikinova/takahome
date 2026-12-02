package com.dkn.jvm.server.process

import com.dkn.jvm.server.ssh.ProcessResultIfc

data class ProcessResult(
    val cmd_id: Long,
    override val command: String,
    val uuid: String,
    val code: Int,
    override val stdout: String,
    override val stderr: String,
) : ProcessResultIfc {
    override val success: Boolean get() = code == 0
    override val exitCode: Int get() = code
    val code_ok get() = success

    fun drop_on_failure(): ProcessResult? {
        return if (code_ok) {
            this
        } else {
            null
        }
    }
}