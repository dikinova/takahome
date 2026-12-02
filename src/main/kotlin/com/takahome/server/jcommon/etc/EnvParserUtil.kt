package com.takahome.server.jcommon.etc

import org.apache.commons.text.StringSubstitutor


/*

java应用中 来自配置文件的字符串 jdbc:${pgsql_ip}
希望能将其中的变量替换为环境变量的值
应该使用什么工具类库？



 */
object EnvParserUtil {
    fun replaceEnv(text: String): String {
        val env = System.getenv()
        val props = System.getProperties()

        val map = env.toMutableMap()

        // Property 優先，覆蓋同名環境變量
        props.forEach { key, value ->
            map[key.toString()] = value.toString()
        }

        val substitutor: StringSubstitutor = StringSubstitutor(map)

        return substitutor.replace(text)
    }
}

