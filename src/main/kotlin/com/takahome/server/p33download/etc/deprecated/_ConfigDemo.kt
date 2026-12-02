package com.takahome.server.p33download.etc.deprecated

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Config(
    val name: String,
    val age: Int,
    val enabled: Boolean = true  // 支持默认值
)

fun main() {
    // 配置 Json 实例，支持宽松解析
    val json = Json {
        isLenient = true           // 允许宽松的 JSON 语法
        ignoreUnknownKeys = true   // 忽略未知字段
        allowTrailingComma = true  // 允许尾随逗号
        allowComments = true       // 允许注释
    }

    // 支持注释和尾随逗号的 JSON5 风格
    val json5String = """
        {
            // 这是注释  森森
            name: '张三',           // 单引号也支持（需要 isLenient）
            age: 30,
            enabled: true         // 尾随逗号
        }
        
        /*  abc 多行注释也是可以的？
         */ 
        
    """.trimIndent()

    val config = json.decodeFromString<Config>(json5String)
    println(config)  // Config(name=张三, age=30, enabled=true)
}