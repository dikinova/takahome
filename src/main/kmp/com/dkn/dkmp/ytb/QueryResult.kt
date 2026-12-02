package com.dkn.dkmp.ytb

import com.dkn.common.acommon.IToSimpleStr
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
class QueryResult(
    val eles: List<UserResItem>,
    val items_left_u100_dirs: List<UserResItem> = listOf(),
    val items_right_u102_urls: List<UserResItem> = listOf(),
    //匹配的总数量
    val total_cnt: Int,
    var request: QueryRequest? = null,
) : IToSimpleStr {
    override fun toSimpleStr(): String {
        val am = mapOf(
            "eles" to eles.size,
            "left" to items_left_u100_dirs.size,
            "right" to items_right_u102_urls.size,
            "total_cnt" to total_cnt,
        )

        return "QueryResult${Json.Default.encodeToString(am)}"
    }

    companion object {
        val dummy_a = QueryResult(eles = listOf(), total_cnt = -1)
    }

}