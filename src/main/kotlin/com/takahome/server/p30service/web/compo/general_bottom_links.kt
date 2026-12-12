@file:Suppress("RemoveCurlyBracesFromTemplate")

package com.takahome.server.p30service.web.compo

import com.dkn.common.acommon.ytb.appCommon
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.APPVERSION
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.web.html.PublicFlagIfc
import com.takahome.server.p33download.appBundleMsg
import com.takahome.server.p33download.appPara


fun generalBottomLinks(gctx: PublicFlagIfc): String {
    /*
    分类浏览AList
    分类浏览Nginx
    搜索
    帮助

            <a href="$ytburl" target="_blank" rel="noopener noreferrer" >play on YTB</a>


     */

    val pubpre = appPara.url_public_prefix.trim() + appPara.site_prefix

    val lanpre = appPara.site_prefix// appPara.url_lan_prefix.replaceEnv().trim()

    /*
    改成环境变量
    ip porta portb?

     */

    //改成lanip的配置 然后port从环境变量中拿取。然后通过动态js的方式，注入给客户端。
//    val lanpre_download_node = "http://192.168.0.142:8081"

    val target_ele = """ target="_blank" rel="noopener noreferrer"  """.trim()

//    <a href="${lanpre_download_node}/takahome/api/report" $target_ele >download report</a>


    val botTimeDiv = """
        
<div class="bottom-time">
    <div>page created at: ${AT3.dt_datetime_str_logger()}</div>
    <div>app started at: ${AT3.app_start_time_str}</div>
    <div>version: ${APPVERSION} inst:${appEnvInstance}</div>
</div>
        
    """.trimIndent()

    val htmlLan = """
        
<div class="top-links">

<a href="${appCommon.routes.yv_video_search_pubic("")}" $target_ele>外部搜索</a>

<a href="${appCommon.routes.yv_video_search("")}" $target_ele>
    ${appBundleMsg("button.search")}
    </a>


<a href="${lanpre}/alist/ytb_video" $target_ele >分类浏览AList</a>

<a href="${lanpre}/nginx" $target_ele>分类浏览Nginx</a>

<a href="${lanpre}/api/report" $target_ele >
    ${appBundleMsg("button.report")}
    </a>

<a href="${lanpre}/api/info" $target_ele >
    api-info
</a>

<a href="${lanpre}/help" $target_ele >
    ${appBundleMsg("button.help")}
</a>

</div>     
   
$botTimeDiv   

        
    """.trimIndent()

    val htmlWan by lazy {
        """
        
<div class="top-links">

    <a href="${appCommon.routes.yv_video_search_pubic(pubpre)}" $target_ele>
        ${appBundleMsg("button.search")}
    </a>
    
    <a href="${pubpre}/public/api/report" $target_ele >
        ${appBundleMsg("button.report")}
    </a>
    
    <a href="${lanpre}/api/info" $target_ele >
        api-info
    </a>
    
    <a href="${pubpre}/nginx/public_info" $target_ele>pubic_info</a>
    
    <a href="${pubpre}/public/help" $target_ele >
        ${appBundleMsg("button.help")}
    </a>

</div>     
   
$botTimeDiv
        
    """.trimIndent()
    }

    val r = if (gctx.public_flag) htmlWan else htmlLan

    return r

}