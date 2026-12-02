package com.dkn.jvm.ccommon



// 定义扩展函数
fun Int.withThousandSeparator(): String {
    return "%,d".format(this)
}

fun Long.withThousandSeparator(): String {
    return "%,d".format(this)
}

/**
 * withThousandSeparator
 */
val Long.WTS_: String get() = this.withThousandSeparator()
val Int.WTS_: String get() = this.withThousandSeparator()

fun Double.formatSimple(withThousandSep: Boolean): String {
    val ft: String = when {
        withThousandSep -> "%,f"
        else -> "%f"
    }
    return ft.format(this)
}


fun Int.padZeroStr(n: Int = 3): String {
    return "%0${n}d".format(this)
}

val Int.pad3ZeroStr: String get() = this.padZeroStr(n = 3)

