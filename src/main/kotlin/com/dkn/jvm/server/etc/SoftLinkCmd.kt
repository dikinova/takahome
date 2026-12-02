package com.dkn.jvm.server.etc

class SoftLinkCmd(
    /*
    这是文件的软链接的相对路径。
     */
    val linkPath: String,
    /*
    这是目标文件的绝对路径。
     */
    val targetPath: String,
    /*
    是否只读。
     */
    val readOnly: Boolean,
)