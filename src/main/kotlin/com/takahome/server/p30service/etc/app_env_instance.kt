package com.takahome.server.p30service.etc

import com.dkn.jvm.dcommon.AT2

fun String.isAlphaNumeric(): Boolean {
    return this.matches(Regex("^[a-zA-Z0-9]+$"))
}




@Suppress("SENSELESS_COMPARISON")
val appEnvInstance: String by lazy {
    val e = System.getenv("TKH_INSTANCE") ?: "inst"
    /*
     check
     字符串全部由 a-zA-Z0-9 字符组成 如何写正则表达式检查？ kotin语言
     这个长度为什么限制在8个字符之内？
     todo 完整的格式验证？
     */
    AT2.assert_(e != null && e.isAlphaNumeric() && e.length in 3..15) {
        "err39223 bad TKH_INSTANCE $e"
    }
    e

    /*

    // 最简单的带默认值方式
    val port = System.getenv("PORT") ?: "8080"
    val debug = System.getenv("DEBUG")?.toBoolean() ?: false

    // 自定义扩展函数
    fun String?.orEnvDefault(default: String): String = this ?: default

    // 使用扩展函数
    val host = System.getenv("HOST").orEnvDefault("localhost")

 */
}