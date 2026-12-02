package org.example.project.p65component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.PlatformContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONWriter
import com.dkn.dkmp.gui.IUiResEntry
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.toJsonStringPretty_fastjson2
import com.dkn.jvm.dcommon.AT3
import com.dkn.z_taka_etc1.p80ui_kmp.component.AlertDialogExample
import com.dkn.z_taka_etc1.p80ui_kmp.component.ScrollableLazyColumnWithDraggableScrollbar
import com.dkn.z_taka_etc1.p80ui_kmp.etc.f_dialog_simple_a
import com.takahome.server.jcommon.UserResItemJava
import org.example.project.p50view_model.IServiceUI


@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ListResItems(
    sb: IServiceUI,
    datas: List<IUiResEntry>,
    onResitemUrlClick: (IUiResEntry) -> Unit,
    onResitemFileClick: (IUiResEntry) -> Unit,
    onResitemEditFileClick: (IUiResEntry) -> Unit,
) {

    val openDetailsDialog_guid: MutableState<String?> =
        remember { mutableStateOf<String?>(null) }


    @Composable
    fun f_dialog_a() {
        /*
        问题是不能scroll 没有滚动条
         */

//        val openDetailsDialog_guid = remember { mutableStateOf<String?>(null) }

        val datasmap by lazy { datas.map { it.guid to it }.toMap() }

        when {
            openDetailsDialog_guid.value != null -> {

                val urt: IUiResEntry? = datasmap[openDetailsDialog_guid.value]

                if (urt != null) {
                    val details = sb.details_info(urt.entity_id!!)
                    val ds = JSON.toJSONString(
                        details,
                        JSONWriter.Feature.PrettyFormat,
                        JSONWriter.Feature.LargeObject
                    )
                    AlertDialogExample(
                        onDismissRequest = { openDetailsDialog_guid.value = null },
                        onConfirmation = {
                            openDetailsDialog_guid.value = null
//                    openAlertDialog.value = false
                            println("Confirmation registered") // Add logic here to handle confirmation.
                        },
                        dialogTitle = "Alert dialog example",
                        dialogText = ds ?: "",
                        icon = Icons.Default.Done
                    )
                }

//                viewmodel_c


            }
        }
    }

    @Composable
    fun f_item_single(idx: Int, urt: IUiResEntry) {

        val item_title: String? = sb.item_title(urt.entity_id!!)

        fun modifier() = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(Color(0xFFF0F0F0))

        if (false)
            Text(
                text = "$idx/${datas.size},",
                modifier = modifier(),
            )

        if (true)
            Column(
                modifier = modifier()

            ) {


//                if (true)
                TextButton(
                    onClick = { if (false) onResitemUrlClick(urt) },
//                        modifier = Modifier.padding(5.dp),
                    modifier = modifier(),
                ) {
                    Text(text = "$idx/${datas.size + 0},")

                    Spacer(modifier = Modifier.width(1.dp))

                    Text(text = item_title.orEmpty())

                    Spacer(modifier = Modifier.width(1.dp))


                    when {
                        urt.entity is UserResItemJava -> {
                            Text(text = "[#${(urt.entity as UserResItemJava).yvid?.takeLast(6)}]")
                        }

                        else -> {
                            AT3.never()
                        }
                    }

                }
                val cacheFile = sb.img_file(urt.entity_id!!)
                if (cacheFile != null) {
                    val w = 300
                    val h = (300 * 0.618).toInt()
//                    if (true)
                    Card(
                        backgroundColor = Color.Black,
                        onClick = { onResitemUrlClick(urt) }
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(PlatformContext.INSTANCE)
                                .data(cacheFile)
                                .build(),
                            contentDescription = "icon",
                            contentScale = ContentScale.Inside,
                            modifier = Modifier.size(width = w.dp, height = h.dp)
                        )
                    }

                }

//                if (true)
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    val dtinfo = sb.details_info(urt.entity_id!!)
                    Text(text = "文件存在:${dtinfo.ytbit != null}")

                    TextButton(
                        onClick = { onResitemUrlClick(urt) },
                    ) {
                        Text(text = "open url")

                    }


                    TextButton(
                        enabled = dtinfo.ytbit != null,
                        onClick = { onResitemFileClick(urt) },
                    ) {
                        Text(text = "open local file")

                    }

                    TextButton(
                        onClick = { onResitemEditFileClick(urt) },
                    ) {
                        Text(text = "编辑主目录文件")
                    }

                    TextButton(
                        enabled = urt.details != null,
                        onClick = {
                            val text = urt.details!!
                            openDetailsDialog_guid.value = urt.guid
                        }) {
                        Text(text = "详情")
                    }

                }
            }


    }

    @Composable
    fun DemoDraggableScrollList() {
//        val data = remember { (1..200).map { "Item #$it" } }
        val data = remember { datas }

        ScrollableLazyColumnWithDraggableScrollbar(
            items = data,
            scrollbarWidth = 8.dp,
            scrollbarColor = Color(0xFF4CAF50),
            scrollbarAlpha = 0.7f,
            scrollbarCornerRadius = 4.dp,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) { item ->
            if (false)
                Text(
                    text = item.guid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .background(Color(0xFFF0F0F0))
                )

            if (true) {
                val d = item
                f_item_single(d.tmpIdx, d)

                if (_tmp1000_cnt % 50 == 0) {
                    log2_debug("step96346 cnt $_tmp1000_cnt")
                }
                _tmp1000_cnt += 1
            }


        }
    }



    if (false) {
        Column(
            modifier = Modifier
                .background(Color.LightGray)
                .verticalScroll(rememberScrollState())
        ) {
            datas.mapIndexed { idx, d ->
                f_item_single(d.tmpIdx, d)

            }
        }
    }

    if (true) {


        DemoDraggableScrollList()




    }

    if (false) {

        Row {

        }

        LazyColumn(
            modifier = Modifier
                .background(Color.LightGray)
//                .height(500.dp)
            //                .verticalScroll(rememberScrollState())
        ) {
            items(datas) { d ->

                f_item_single(d.tmpIdx, d)
                if (_tmp1000_cnt % 50 == 0) {
                    log2_debug("step96346 cnt $_tmp1000_cnt")
                }
                _tmp1000_cnt += 1
            }
        }

        f_dialog_simple_a(openDetailsDialog_guid) { ->
            val datasmap by lazy { datas.map { it.guid to it }.toMap() }
            val urt: IUiResEntry by lazy { datasmap[openDetailsDialog_guid.value]!! }

            val details = sb.details_info(urt.entity_id!!, with_metajson = true)
//            details.ytbit?.zytb_ditem?.metajson = sb.video_metajson(urt.entity_id!!)
            val jsonstr = details.toJsonStringPretty_fastjson2()
            Text(
                text = jsonstr ?: "",
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
            )
        }
    }

}

private var _tmp1000_cnt = 0

