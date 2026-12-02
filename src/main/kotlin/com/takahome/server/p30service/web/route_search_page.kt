package com.takahome.server.p30service.web

import com.dkn.common.acommon.ytb.appCommon
import io.javalin.Javalin


//private fun _println(s: String) = app_logger.debug(s)


fun route_search_page(app: Javalin) {
    // 1. 首页路由
    app.getAndPost(appCommon.routes.yv_video_search(), { renderSearchPage(it, pubflag = false) })
    app.getAndPost(appCommon.routes.yv_video_search_pubic(), { renderSearchPage(it, pubflag = true) })

    app.getAndPost("${VideoServer.PRE}/search/{action}", { search_action_handler(it, pubflag = false) })
    app.getAndPost("${VideoServer.PRE}/public/search/{action}", { search_action_handler(it, pubflag = true) })

}

