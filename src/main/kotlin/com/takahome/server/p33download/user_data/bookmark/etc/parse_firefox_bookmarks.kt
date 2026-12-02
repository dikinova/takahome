@file:Suppress("FunctionName", "CanUnescapeDollarLiteral")

package com.takahome.server.p33download.user_data.bookmark.etc


import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONArray
import com.alibaba.fastjson2.TypeReference
import com.dkn.common.acommon.log_debug
import com.dkn.dkmp.etc.BmkTag
import com.dkn.dkmp.etc.FFBookMarkItem
import com.dkn.jvm.dcommon.AT3
import com.jayway.jsonpath.JsonPath
import com.takahome.server.jcommon.UserResItemJava
import java.io.File
import java.util.*


fun list_ffbk_files(dir: File): List<File> {
    /*
    在dir目录下 遍历所有符合

     */
    return dir.listFiles { file: File ->
        file.name.startsWith("firefox-") && file.name.endsWith(".json")
    }
        .sortedBy { it.name }


}

interface IFirefoxBookmarkService {

    fun getitem(yvid: String): FFBookMarkItem?

    val all_url_items: List<UserResItemJava>

    val all_tags: List<BmkTag>

    val L5bks: Set<FFBookMarkItem>
    val L4bks: Set<FFBookMarkItem>
    val L3bks: Set<FFBookMarkItem>
    val L2bks: Set<FFBookMarkItem>

}

val rnd = Random()

val _jsondemo = """
    
    
{ "store": {
    "book": [ 
      { "category": "reference",
        "author": "Nigel Rees",
        "title": "Sayings of the Century",
        "price": 8.95
      },
      { "category": "fiction",
        "author": "Evelyn Waugh",
        "title": "Sword of Honour",
        "price": 12.99
      },
      { "category": "fiction",
        "author": "Herman Melville",
        "title": "Moby Dick",
        "isbn": "0-553-21311-3",
        "price": 8.99
      },
      { "category": "fiction",
        "author": "J. R. R. Tolkien",
        "title": "The Lord of the Rings",
        "isbn": "0-395-19395-8",
        "price": 22.99
      }
    ],
    "bicycle": {
      "color": "red",
      "price": 19.95
    }
  }
}
    
    
""".trimIndent().trim()


fun ffbk_find_by_目录标题(json: String, title: String): ArrayList<Map<String, Any>> {
    /*
    修改了jsonPath 让其支持深层次children的匹配。

     */
    val authors: Object = JsonPath.read(
        json, $$""" $..children[?(@.title=="$$title")]..children.*  """.trim()
    )
    return authors as ArrayList<Map<String, Any>>
}

fun ffbk_find_items_of_folder(json: String?, title: String): List<FFBookMarkItem> {
    if (json == null) {
        return emptyList()
    }
    val data = ffbk_find_by_目录标题(json, title)
    return data.asSequence()
        .map { item ->
            ffbk_obj_map_to_item(item).apply {
                top_folder_title = title
            }
        }
        .filter { it.uri?.startsWith("https://") ?: false }
        .toList()

}


fun ffbk_obj_map_to_item(item: Map<String, Any>): FFBookMarkItem {
    val js = JSONArray.toJSONString(item)
//    val js = JSON.toJSONString(item)
    log_debug("step93292 parse ffbookmark js: $js")
//    val obj = JSON.parseObject(js, FFBookMarkItem::class.java)//将单个jstr反序列为对书签对象
    val obj = JSON.parseObject(js, object : TypeReference<FFBookMarkItem>() {})//将单个jstr反序列为对书签对象
    obj.tmp_obj_ctime = AT3.fepochMS()
    return obj
}

/*

fastjson2.JSON.parseObject函数调用出错
INFO: An exception was caught and reported. Message: java.lang.ArrayIndexOutOfBoundsException: Index 13 out of bounds for length 13


 */
