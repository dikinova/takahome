package com.takahome.server.p35parser.meili

import com.dkn.common.acommon.ktx_json_oneline
import com.meilisearch.sdk.exceptions.MeilisearchException
import com.meilisearch.sdk.json.GsonJsonHandler
import com.meilisearch.sdk.json.JsonHandler




class MyKtjsonHandler : JsonHandler {
    @Throws(MeilisearchException::class)
    override fun encode(o: Any): String {

        return getYtbDBPojoSerializer(o.javaClass)?.let {
            ktx_json_oneline.encodeToString(it, o)
        } ?: gson_handler.encode(o)
    }

//    val dcjs = listOf(
//        YtbVideoDoc::class.java, YtbPListDoc::class.java, YtbChannelInfo::class.java,
//    )

    @Throws(MeilisearchException::class)
    override fun <T> decode(o: Any, targetClass: Class<T>, vararg parameters: Class<*>?): T {
        val ostr = o as String
        return getYtbDBPojoSerializer(targetClass)?.let {
            ktx_json_oneline.decodeFromString(it, ostr)
//            dkn_json.encodeToString(it, o)
        } ?: gson_handler.decode(ostr, targetClass)
    }

    companion object {
        val gson_handler = GsonJsonHandler()
    }
}

/*

根本原因：JVM 的类型擦除使得 Class<T> 对象无法在运行时提供其泛型参数 T 的完整信息，而 Json.decodeFromString<T>() 需要这些信息来构建正确的反序列化器。

解决方案：使用 Json.decodeFromString(serializer, string) 重载，并为其提供一个 KSerializer<T> 实例。

最佳实践：尽量让你的代码基于 KSerializer 而不是 Class 来设计。如果必须从 Class 出发，则需要建立一个映射机制来获取对应的 KSerializer。


 */

//// 在你的解码函数中
//fun <T> decodeJson(jsonString: String, targetClass: Class<T>): T {
//    val serializer = getSerializer(targetClass) ?: AT3.never()
//    return dkn_json.decodeFromString(serializer, jsonString)
//}


