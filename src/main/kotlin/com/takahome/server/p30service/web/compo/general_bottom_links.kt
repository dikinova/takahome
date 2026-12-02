@file:Suppress("RemoveCurlyBracesFromTemplate")

package com.takahome.server.p30service.web.compo

import com.dkn.common.acommon.ytb.appCommon
import com.dkn.jvm.dcommon.AT3
import com.takahome.server.APPVERSION
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.web.html.IPublicFlag
import com.takahome.server.p33download.appBundleMsg
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson.Companion.replaceEnv


val script_tag_stop_other_videosOLD: String by lazy {


//    return@lazy ""

    """
        
<script>        

document.addEventListener('play', function(e) {

  // 确认触发事件的元素是 video 标签
  if (e.target && e.target.nodeName === 'VIDEO') {
    // 获取页面中所有的 video 元素
    const videos = document.getElementsByTagName('video');
    
    // 遍历所有视频，暂停除了当前播放之外的其他视频
    for (let i = 0; i < videos.length; i++) {
      if (videos[i] !== e.target) {
        videos[i].pause();
      }
    }
  }
}, true); // 使用捕获阶段 (true)，确保能拦截到 HTML5 视频的 play 事件   
     
</script>     
        
    """.trimIndent()

}

fun general_bottom_links(gctx: IPublicFlag): String {
    /*
    分类浏览AList
    分类浏览Nginx
    搜索
    帮助

            <a href="$ytburl" target="_blank" rel="noopener noreferrer" >play on YTB</a>


     */

    val pubpre = appPara.url_public_prefix.trim()

    val lanpre = appPara.url_lan_prefix.replaceEnv().trim()

    /*
    todo
    改成环境变量
    ip porta portb?

     */

    //todo 改成lanip的配置 然后port从环境变量中拿取。然后通过动态js的方式，注入给客户端。
    val lanpre_download_node = "http://192.168.0.142:8081"

    val target_ele = """ target="_blank" rel="noopener noreferrer"  """.trim()

    val botTimeDiv = """
        
<div class="bottom-time">
    <div>page created at: ${AT3.dt_datetime_str_logger()}</div>
    <div>app started at: ${AT3.app_start_time_str}</div>
    <div>version: ${APPVERSION} inst:${appEnvInstance}</div>
</div>
        
    """.trimIndent()

    val htmlLan = """
        
<div class="top-links">

<a href="${appCommon.routes.yv_video_search_pubic(pubpre)}" $target_ele>外部搜索</a>

<a href="${appCommon.routes.yv_video_search(lanpre)}" $target_ele>
    ${appBundleMsg("button.search")}
    </a>


<a href="${lanpre}/alist/ytb_video" $target_ele >分类浏览AList</a>

<a href="${lanpre}/nginx" $target_ele>分类浏览Nginx</a>

<a href="${lanpre}/takahome/api/report" $target_ele >
    ${appBundleMsg("button.report")}
    </a>

<a href="${lanpre_download_node}/takahome/api/report" $target_ele >download report</a>


<a href="${lanpre}/takahome/api/info" $target_ele >
    api-info
</a>

<a href="${lanpre}/takahome/help" $target_ele >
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
    
    <a href="${pubpre}/takahome/public/api/report" $target_ele >
    ${appBundleMsg("button.report")}
    </a>
    
    <a href="${lanpre}/takahome/api/info" $target_ele >
        api-info
    </a>
    
    <a href="${pubpre}/nginx/public_info" $target_ele>pubic_info</a>
    
    
    
    
    <a href="${pubpre}/takahome/public/help" $target_ele >
    ${appBundleMsg("button.help")}
    </a>

</div>     
   
$botTimeDiv
        
    """.trimIndent()
    }

    val r = if (gctx.public_flag) htmlWan else htmlLan

    return r

}