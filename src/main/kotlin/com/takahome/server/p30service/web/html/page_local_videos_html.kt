package com.takahome.server.p30service.web.html

import com.takahome.server.p30service.web.compo.compo_video_card
import com.takahome.server.p30service.web.compo.general_bottom_links
import com.takahome.server.p30service.web.compo.script_tag_stop_other_videosOLD
import com.takahome.server.p30service.web.mainLayout
import com.takahome.server.p35parser.search.gen.IGenYtbIFrame
import kotlinx.html.h2
import kotlinx.html.html
import kotlinx.html.stream.createHTML
import kotlinx.html.unsafe

fun page_local_videos_html(para: IGenYtbIFrame, gctx: GenCtxIfc): String {
    /*
    todo 没有使用mainlayout
     */

    val pagetitle = "index.html"


    val video_cards = para.videoIds.map { yvid ->
        val tt = compo_video_card(yvid, gctx)
        tt
    }.joinToString("\n")


    /*
    ai

一个html页面内有多个video标签。希望任意一个video点击播放开始（或者播放resume）的时候，都将其余的所有video（如果在播放中）都设置为pause
应该如何写代码

     */


    val all = """

${general_bottom_links(GenCtxIfc.all_false_a)}
${script_tag_stop_other_videosOLD}
$video_cards       
${general_bottom_links(GenCtxIfc.all_false_a)}

    """.trimIndent()

    val htmlstr = createHTML().html {

        mainLayout(
            pageTitle = pagetitle,
            encodedInDiv = false,
        ) {
            h2 { +pagetitle }

            unsafe {
                raw(all)
            }
        }

    }


    return htmlstr

}