package com.takahome.server.p30service.web

import com.dkn.common.acommon.AtSys
import com.dkn.jvm.bcommon.toJsonStringPretty_fastjson2
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.APPVERSION
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.web.compo.general_bottom_links
import com.takahome.server.p30service.web.html.IPublicFlag
import com.takahome.server.p33download.jobs.ReportState
import com.takahome.server.p35parser.search.hash_murmur3To64Bit
import io.javalin.http.Context
import kotlinx.html.div
import kotlinx.html.h1
import kotlinx.html.pre
import kotlinx.html.unsafe

fun route_api_report(ctx: Context, gctx: IPublicFlag) {
    val cserv = VideoServer.cserv
    val ms = AtSys.fepochMS()
//    val report = cserv.report().let { dkn_json_pretty.encodeToString(it) }
    val report: String = cserv.report().toJsonStringPretty_fastjson2()

    val cttc = ReportState.curr.report_ctt

    val start_hashstr = AT3.app_start_time_str.hash_murmur3To64Bit()
        .toULong().toString(36).take(4)

    val ctt = """
created: ${AT3.dt_datetime_str_logger()}
app-start-time: ${AT3.app_start_time_str} $start_hashstr
version: ${APPVERSION}
instance: ${appEnvInstance}

$report
        
-----------------------
        
$cttc        
        
    """.trimIndent().trim()


    val title = "report"

    ctx.htmlDsl {

        mainLayout(
            pageTitle = title,
            pubflag = gctx.public_flag,
            encodedInDiv = gctx.public_flag,
        ) {
            if (true) {
                //title可能产生敏感词。暂时没有使用。
                h1 { +title }

            }

            pre { +ctt }

            div(classes = "bottom") {
                unsafe {
                    +general_bottom_links(gctx)
                }
            }


        }
    }


}