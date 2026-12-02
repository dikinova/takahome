package com.dkn.z_taka_etc1.p80ui_kmp.todo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ListDirs(
    datas: List<com.dkn.dkmp.gui.IUiDirItem>,
    onDirClick: (com.dkn.dkmp.gui.IUiDirItem) -> Unit,

    ) {


    Column(
        modifier = Modifier.Companion
//            .background(Color.LightGray)
//        .height(500.dp)
            .verticalScroll(rememberScrollState())
    ) {
        datas.forEachIndexed { idx, d ->

            Button(
                modifier = Modifier.Companion
                    .width(500.dp)

                    .padding(8.dp),
                onClick = {
                    onDirClick(d)
                }
            ) {
                // all the content below will be wrapped in a Row
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    modifier = Modifier.Companion
                        .size(8.dp),
                    contentDescription = "drawable_icons",
                    tint = Color.Companion.Unspecified
                )
                Text(text = "${d.tmpIdx}/${datas.size},")


                Spacer(modifier = Modifier.Companion.width(1.dp))
                Text(text = d.title)
                Spacer(modifier = Modifier.Companion.width(1.dp))

                d.entity_id?.let {
                    Text(text = "[#${it.takeLast(6)}]")
                }

            }

        }
    }


}