package org.example.project.p70ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONWriter
import com.dkn.dkmp.ytb.IYtbidAndTitle
import com.dkn.dkmp.ytb.YtbUrlItem
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.ccommon.etc.GetClipboard
import com.dkn.jvm.ytbtool.parse_to_ytb_item
import com.dkn.z_taka_etc.p42etc._f_打开编辑视频主目录文件
import com.takahome.server.p33download.user_data.bookmark.etc.OLDFirefoxBookmarkServiceIfc
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import org.example.project.etc.BrowserUtil
import org.example.project.p50view_model.viewmodel_b
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import kotlin.concurrent.thread


@Composable
fun ApplicationScope.MyAppWindowSideWindow(
    cfg: ConfigUnknownCIfc,
    firefoxmark: OLDFirefoxBookmarkServiceIfc,
) {

    log2_debug("step2201 ")

    var title by remember {
        mutableStateOf("good")
    }

    val windowAdapter by lazy {
        object : WindowAdapter() {
            override fun windowActivated(e: WindowEvent?) {
//                    println("step442")
                super.windowActivated(e) // add mutableState logic
            }
        }
    }

    val windowState = rememberWindowState(
        width = 350.dp,
        height = 450.dp,
        position = WindowPosition(Dp(10f), Dp(10f))
    )

    Window(
        state = windowState,
        onCloseRequest = ::exitApplication,
        alwaysOnTop = viewmodel_b.ontop.value,

        title = title,
    ) {
        window.addWindowListener(windowAdapter)
        // some conditions in another nested window that depends on that mutablestate
//        window.requestFocus()

        if (false && viewmodel_b.ontop.value) {
            window.requestFocus()
        }

        fun fth(tot: MutableState<String>? = null) {
            thread(isDaemon = true) {
                for (i in 0..222) {
                    Thread.sleep(1000)

                    val ms = System.currentTimeMillis() / 1000 / 3
                    println("$i ms: $ms")
                    title = "good $i"

//                val ms = System.currentTimeMillis() / 1000 / 5
                    val text = GetClipboard.gettext()
                    tot?.value = text

//                    cctxt = text
                    val y = ms % 2 == 0L
//                tot.value = y

                }


            }
        }

        val clipitem = viewmodel_b.clipitem

        log2_debug("step551 ${System.currentTimeMillis()} ctext: ${clipitem.value.urlstr}")

        Column {
            Button(
                enabled = clipitem.value != YtbUrlItem.dummy,
                onClick = {
                    _f_打开编辑视频主目录文件(object : IYtbidAndTitle {
                        override val ytbid: String
                            get() = clipitem.value.ytbid!!
                        override val title: String?
                            get() = null
                        override val url: String
                            get() = clipitem.value.urlstr
                    })
                }) {
                Text("打开本地视频主文件")
            }
            Button(
                enabled = clipitem.value != YtbUrlItem.dummy,
                onClick = {
                    val url = clipitem.value.ytbid?.parse_to_ytb_item()?.urlstr
                    BrowserUtil.open_url(url)
                }) {
                Text("浏览器中打开ytb-url")
            }

            Card() {
                Text(text = clipitem.value.urlstr)
            }
            Card() {
                val json = JSON.toJSONString(
                    firefoxmark.getitem(clipitem.value.ytbid ?: "") ?: "",
                    JSONWriter.Feature.PrettyFormat,
                )
                val hs = "information from firefox Bookmark: \n\n"
                Text(text = hs + json)
            }
        }


    }

}


