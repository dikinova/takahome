package com.dkn.z_taka_etc1.p80ui_kmp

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
import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.log_debug
import com.dkn.dkmp.gui.IUiResEntry
import com.dkn.dkmp.gui.title1_dummy
import com.dkn.dkmp.ytb.IPortsConfig
import com.dkn.dkmp.ytb.IServiceUIKmp
import com.dkn.dkmp.ytb.QueryRequest
import com.dkn.dkmp.ytb.UserResItem.Companion.toMyGuid
import com.dkn.z_taka_etc1.p80ui_kmp.etc.MyViewModelCKmp


val viewmodel_c_kmp: MyViewModelCKmp by lazy {
    MyViewModelCKmp.build_a(cfg = IPortsConfig.curr)
}


@Composable
fun ApplicationScope.MyAppMainWindowKmp(cfg: IPortsConfig) {

    val title_stt = remember { mutableStateOf(" ${cfg.appversion_}") }

    val vq = viewmodel_c_kmp.query_obj
    val su = IServiceUIKmp.build_su()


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

        log_debug("step34882")
        val items100_dirs =
            title1_dummy()// INetFetcher.curr.api_query(QueryRequest.dummy)
        title1_dummy()
//            viewmodel_c.items_left_u100_dirs
//            .mapIndexed { idx, e ->
//                title1_dummy.get(idx)
////                IUiDirItem.fromMyResItem(e, idx + 1, su)
//            }

        val items102_urls = title1_dummy()
//        viewmodel_c.items_right_u102_urls
//            .mapIndexed { idx, e ->
//                IUiResEntry.fromMyResItem(e, idx + 1, su)
//            }

        log_debug("step46699")

        @Composable
        fun fsm() = SearchMainKmp(
            diritems = items100_dirs,
            resitems = items102_urls,
            sb = su,

            onResitemUrlClick = { rit ->
//                val resitem = gs.fserv.find_resitem_byguid(
//                    vq.value.datasource,
//                    rit.guid.toMyguid()
//                )!!
//                val url = resitem.yvid?.parse_to_ytb_item()?.urlstr
//                gbs.fileservice.browser_open_url(url!!)
//                BrowserUtil.open_url(url)
            },
            onResitemFileClick = { rit ->
//                val resitem = gs.fserv.find_resitem_byguid(
//                    vq.value.datasource,
//                    rit.guid.toMyguid()
//                )!!
//                val url = resitem.yvid!!.parse_to_ytb_item()?.urlstr!!
//
//                val mp4path = gbs.fileservice.f_local_files(
//                    vq.value.datasource,
//                    resitem.guid
//                )
//                    .filter { it.toString().endsWith(ext_mp4) }
//                    .firstOrNull()
//                if (mp4path != null) {
//                    gbs.fileservice.play_local_file(mp4path)
//                }

            },
            onResitemEditFileClick = { rit: IUiResEntry ->
//                val resitem = gs.fserv.find_resitem_byguid(vq.value.datasource, rit.guid.toMyguid())!!
//                val url = resitem.yvid!!.parse_to_ytb_item()?.urlstr!!

//                gbs.fileservice.f_打开编辑视频主目录文件(object : IYtbidAndTitle {
//                    override val ytbid: String
//                        get() = resitem.yvid
//                    override val url: String
//                        get() = YtbId(resitem.yvid).to_ytb_https_video_url()
//                    override val title: String?
//                        get() = resitem.title
//                })
            },
            onDirClick = { dir ->
                log_debug("onDirClick ${dir.entity!!.toSimpleStr()}")
                title_stt.value = "${cfg.appversion_} ${AtSys.uuid_str()}"
                viewmodel_c_kmp.query_obj.value = viewmodel_c_kmp.query_obj.value.copy(dir_guid = dir.guid.toMyGuid())
                viewmodel_c_kmp.update_query()
                log_debug("onDirClick end ${dir.title}")
            },
            onScoreClick = { score ->
                viewmodel_c_kmp.query_obj.value = viewmodel_c_kmp.query_obj.value.copy(score = score)
                viewmodel_c_kmp.update_query()
            },
            onSearchClick = { kwstr ->
                log_debug("step73411 search $kwstr")
//                assert(kwstr == kwstr.trim()) { "err77217" }
                title_stt.value = "${cfg.appversion_} ${AtSys.uuid_str()}"
                if (kwstr.isEmpty()) {
                    vq.value = vq.value.copy(keywords = listOf())
                } else {
                    vq.value = vq.value.copy(keywords = listOf(kwstr), input_line = kwstr)
                }
                viewmodel_c_kmp.update_query()

            },
            onDatasourceClick = { dst: EDatasourceType ->
                title_stt.value = "${cfg.appversion_} ${AtSys.uuid_str()}"
                vq.value = QueryRequest(datasource = dst) //vq.value.copy(datasource = dst)
                viewmodel_c_kmp.update_query()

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

        log_debug("step75654 after searchmain")

    }

}

