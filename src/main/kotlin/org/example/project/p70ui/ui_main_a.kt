package org.example.project.p70ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.dkn.common.acommon.EDatasourceType
import com.dkn.dkmp.gui.IUiResEntry
import com.dkn.dkmp.ytb.IYtbidAndTitle
import com.dkn.dkmp.ytb.QueryRequest
import com.dkn.dkmp.ytb.UserResItem.Companion.toMyGuid
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.parse_to_ytb_item
import com.dkn.z_taka_etc1.p42etc.gbs
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import com.takahome.server.jcommon.MyGuidJava.Companion.toMyGuidJava
import org.example.project.p50view_model.IServiceUI
import org.example.project.p50view_model.MyViewModelC
import org.example.project.p65component.SearchMain
import org.example.project.p65component.fromMyResItem

val viewmodel_c by lazy {
    MyViewModelC.build_a(cfg = ConfigUnknownCIfc.curr, gs = GlobalState.curr_gs)
}


@Composable
fun ApplicationScope.MyAppMainWindow() {
    val gs = GlobalState.curr_gs
    val cfg = gs.cfg
    val title_stt = remember { mutableStateOf(" ${cfg.appversion_}") }
    val vq = viewmodel_c.query
    val su = IServiceUI.build_su()

    val windowState = rememberWindowState(
        width = 1500.dp,
        height = 900.dp,
        position = WindowPosition(Alignment.Center)
    )


    Window(
        state = windowState,
        onCloseRequest = ::exitApplication,
//                alwaysOnTop = viewmodel.ontop.value,

        title = title_stt.value,
    ) {

        log2_debug("step34882")
        val items100_dirs = viewmodel_c.items_left_u100_dirs
            .mapIndexed { idx, e ->
                com.dkn.dkmp.gui.IUiDirItem.fromMyResItem(e, idx + 1, su)
            }

        val items102_urls = viewmodel_c.items_right_u102_urls
            .mapIndexed { idx, e ->
                com.dkn.dkmp.gui.IUiResEntry.fromMyResItem(e, idx + 1, su)
            }

        log2_debug("step46699")

        @Composable
        fun fsm() = SearchMain(
            diritems = items100_dirs,
            resitems = items102_urls,
            sb = su,

            onResitemUrlClick = { rit ->
                val resitem = gs.fserv.find_resitem_byguid(
                    vq.value.datasource,
                    rit.guid.toMyGuidJava()
                )!!
                val url = resitem.yvid?.parse_to_ytb_item()?.urlstr
                gbs.fileservice.browser_open_url(url!!)
//                BrowserUtil.open_url(url)
            },
            onResitemFileClick = { rit ->
                val resitem = gs.fserv.find_resitem_byguid(
                    vq.value.datasource,
                    rit.guid.toMyGuidJava()
                )!!
                val url = resitem.yvid!!.parse_to_ytb_item()?.urlstr!!

                val mp4path = gbs.fileservice.f_local_files(
                    vq.value.datasource,
                    resitem.guid
                )
                    .filter { it.toString().endsWith(ext_mp4) }
                    .firstOrNull()
                if (mp4path != null) {
                    gbs.fileservice.play_local_file(mp4path)
                }

//                AT3.unsupported()

//                gbs.fileservice.f_打开编辑视频主目录文件(object : IYtbidAndTitle {
//                    override val ytbid: String
//                        get() = resitem.yvid
//                    override val url: String
//                        get() = YtbId(resitem.yvid).to_ytb_https_url()
//                    override val title: String?
//                        get() = resitem.title
//                })
            },
            onResitemEditFileClick = { rit: IUiResEntry ->
                val resitem = gs.fserv.find_resitem_byguid(vq.value.datasource, rit.guid.toMyGuidJava())!!
                val url = resitem.yvid!!.parse_to_ytb_item()?.urlstr!!

                gbs.fileservice.f_打开编辑视频主目录文件(object : IYtbidAndTitle {
                    override val ytbid: String
                        get() = resitem.yvid
                    override val url: String
                        get() = YtbIdJava(resitem.yvid).to_ytb_https_video_url()
                    override val title: String?
                        get() = resitem.title
                })
            },
            onDirClick = { dir ->
                log2_debug("onDirClick ${dir.entity!!.toSimpleStr()}")
                title_stt.value = "${cfg.appversion_} ${AT3.uuid_str()}"
                viewmodel_c.query.value = viewmodel_c.query.value.copy(dir_guid = dir.guid.toMyGuid())
                viewmodel_c.updatequery()
                log2_debug("onDirClick end ${dir.title}")
            },
            onScoreClick = { score ->
                viewmodel_c.query.value = viewmodel_c.query.value.copy(score = score)
                viewmodel_c.updatequery()
            },
            onSearchClick = { kwstr ->
                log2_debug("step73411 search $kwstr")
//                assert(kwstr == kwstr.trim()) { "err77217" }
                title_stt.value = "${cfg.appversion_} ${AT3.uuid_str()}"
                if (kwstr.isEmpty()) {
                    vq.value = vq.value.copy(keywords = listOf())
                } else {
                    vq.value = vq.value.copy(keywords = listOf(kwstr), input_line = kwstr)
                }
                viewmodel_c.updatequery()

            },
            onDatasourceClick = { dst: EDatasourceType ->
                title_stt.value = "${cfg.appversion_} ${AT3.uuid_str()}"
                vq.value = QueryRequest(datasource = dst) //vq.value.copy(datasource = dst)
                viewmodel_c.updatequery()

            },
        )


        Scaffold(
            topBar = {
                TopAppBar(
//                    colors = topAppBarColors(
//                        containerColor = MaterialTheme.colors.primaryContainer,
//                        titleContentColor = MaterialTheme.colors.primary,
//                    ),
                    title = {
                        val tt = title_stt.value

                        Text(tt)
                    }
                )
            },
            bottomBar = {
                BottomAppBar(
                    backgroundColor = MaterialTheme.colors.background,
                    contentColor = MaterialTheme.colors.primary,
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        text = "Bottom app bar",
                    )
                }
            },
            floatingActionButton = {

                if (false) FloatingActionButton(onClick = { }) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
        ) { innerPadding ->
            fsm()
        }

        log2_debug("step75654 after searchmain")

    }

}

