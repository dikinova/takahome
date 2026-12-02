package com.dkn.dkmp.ytb

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.IToSimpleStr
import com.dkn.common.acommon.MyGuid
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
data class QueryRequest(
    val dir_guid: MyGuid? = null,

    val score: Int? = null,

    val keywords: List<String> = listOf(),

    val input_line: String = "",

    val datasource: EDatasourceType = EDatasourceType.ytbrepo,

    //分页编号。从0开始
    val pg_index: Int = 0,
    //分页大小
    val pg_size: Int = Int.MAX_VALUE,


    ) : IToSimpleStr {

    companion object {

        val dummy_a = QueryRequest(null)
        fun parse(s: String): QueryRequest {
            AtSys.fail("err90268")
//            AT.unsupported()
        }
    }

    override fun toSimpleStr(): String {
        val m = mapOf(
            "dir" to dir_guid?.value,
            "score" to score,
            "kw" to keywords.joinToString(";"),
            "input" to input_line,
            "ds" to datasource.name,
        )
        val r = m.map { it -> "${it.key}:${it.value}" }.joinToString(", ")
        return r
//        return m.toJsonString().trimToSingleLine()

    }


}

