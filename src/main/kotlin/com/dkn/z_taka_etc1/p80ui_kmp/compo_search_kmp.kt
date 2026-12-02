package com.dkn.z_taka_etc1.p80ui_kmp


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.log_debug
import com.dkn.dkmp.gui.IUiResEntry
import com.dkn.dkmp.ytb.IServiceUIKmp
import com.dkn.z_taka_etc1.p80ui_kmp.todo.ListDirs
import com.dkn.z_taka_etc1.p80ui_kmp.todo.ListResItemsKmp


@Composable
fun SearchMainKmp(
    diritems: List<com.dkn.dkmp.gui.IUiDirItem>,
    resitems: List<IUiResEntry>,
    onResitemUrlClick: (IUiResEntry) -> Unit,
    onResitemFileClick: (IUiResEntry) -> Unit,
    onScoreClick: (Int) -> Unit,
    onDirClick: (com.dkn.dkmp.gui.IUiDirItem) -> Unit,
    onSearchClick: (String) -> Unit,
    onDatasourceClick: (EDatasourceType) -> Unit,

    onResitemEditFileClick: (IUiResEntry) -> Unit,
    sb: IServiceUIKmp,

    ) {
    log_debug("step13142 ")

    Column(
        modifier = Modifier
            .background(Color.LightGray)
//            .height(500.dp)
    ) {

        SearchBoxKmp(
            onDatasourceClick = onDatasourceClick,
            onSearchClick = onSearchClick,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row {
            for (score in listOf(2, 3, 4, 5)) {
                OutlinedButton(onClick = {
                    onScoreClick(score)
                }) {
                    Text(text = "L${score}")
                }
            }


        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
//                .height(500.dp)
                .padding(all = 8.dp)
        ) {

            ListDirs(datas = diritems, onDirClick = {
                onDirClick(it)
            })
            Spacer(modifier = Modifier.width(8.dp))
            ListResItemsKmp(
                datas = resitems,
                sb = sb,
                onResitemUrlClick = {
                    onResitemUrlClick(it)
                },
                onResitemFileClick = {
                    onResitemFileClick(it)
                },

                onResitemEditFileClick = {
                    onResitemEditFileClick(it)
                }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "hello",
            color = MaterialTheme.colors.secondary,
            style = MaterialTheme.typography.body1
        )
    }

    log_debug("step23432 ")

}