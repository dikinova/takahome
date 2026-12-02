package com.dkn.z_taka_etc1.p80ui_kmp.demo01

import com.dkn.dkmp.http.INetFetcher
import com.dkn.dkmp.ytb.QueryRequest

class ItemsRepository {
    // 模拟网络请求的 suspend function
    suspend fun fetchItems(): List<MyItem> {
        // 模拟网络延迟
//        delay(1500)


        val rs = INetFetcher.curr.api_query(QueryRequest.dummy_a)

        return rs.dataN.items_right_u102_urls


        // 模拟返回数据
//        return List(20) { index ->
//            MyItem2(
//                id = index,
//                title = "项目标题 ${index + 1}",
//                date = "2024-03-${(index % 30) + 1}",
//                description = if (index % 3 == 0) {
//                    "这是一个比较长的描述文本，用来测试列表项的显示效果。包含一些详细信息。"
//                } else null
//            )
//        }
    }
}