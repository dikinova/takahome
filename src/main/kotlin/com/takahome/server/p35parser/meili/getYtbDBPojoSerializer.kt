package com.takahome.server.p35parser.meili

import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.dkmp.ytb.pojo.YtbChannelInfo
import com.takahome.server.p35parser.search.YtbVideoDoc
import kotlinx.serialization.KSerializer

// 你需要通过某种方式将 Class<T> 映射到它的伴生对象，然后获取 serializer。
// 这通常需要一个 when 表达式或一个注册表。
// 这里是一个假设能安全获取 serializer 的示例函数
@Suppress("UNCHECKED_CAST")
fun <T> getYtbDBPojoSerializer(clazz: Class<T>): KSerializer<T>? {
    return when (clazz) {
        YtbVideoDoc::class.java -> YtbVideoDoc.Companion.serializer() as KSerializer<T>
//        YtbPListDoc::class.java -> YtbPListDoc.Companion.serializer() as KSerializer<T>
        YtbChannelInfo::class.java -> YtbChannelInfo.serializer() as KSerializer<T>
        PListMeta::class.java -> PListMeta.Companion.serializer() as KSerializer<T>
        // 为其他可能的类型添加分支
        else -> null//AT3.never() // 或者抛出异常
    }
}