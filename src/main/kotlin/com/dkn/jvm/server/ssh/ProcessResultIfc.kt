package com.dkn.jvm.server.ssh

interface ProcessResultIfc {
    val command: String
    val success: Boolean
    val exitCode: Int
    val stdout: String
    val stderr: String


    fun printSimpleA(): String {
        val s = """

cmd:
$command
exit: $exitCode
stdout:
$stdout
stderr:
$stderr
            
            
            
        """.trimIndent()
        return s.trim()
    }
}