package com.dkn.common.acommon

import kotlinx.serialization.json.Json

// 创建一个全局的 Json 实例
val defaultJson = Json {
    prettyPrint = true
    prettyPrintIndent = "  "
}

// 在项目中统一使用这个实例
object JsonUtils {
    inline fun <reified T> toPrettyJson(obj: T): String {
        return defaultJson.encodeToString(obj)
    }
}