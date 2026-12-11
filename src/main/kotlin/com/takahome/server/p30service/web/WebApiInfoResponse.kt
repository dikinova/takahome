package com.takahome.server.p30service.web

import com.takahome.server.p30service.YvTotalReport
import com.takahome.server.p33download.config.AppConfigJson

data class WebApiInfoResponse(
    val ms: Long,
    val ctimeStr:String,
    val success: Boolean,
    val recordLogError: Long,
    val errCnt: Long,
    val errStatistics: Map<String, Long>,
    val errLast: List<String>,
    val warnCnt: Long,
    val message: String,
    val runLevel: Int,
    val report: YvTotalReport,
    val env: Any? = null,
    val recordInfoStr: List<String>,
    val appPara: AppConfigJson? = null,
) {
    /*
    这是用 /api/info 返回的json对象。
    要全部使用标准库内置的数据结构。
     */
}