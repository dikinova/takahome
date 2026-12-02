package org.example.project.p65component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.Button
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.dkn.common.acommon.EDatasourceType
import org.example.project.p50view_model.viewmodel_b
import org.example.project.p70ui.viewmodel_c

@Composable
fun SearchBox(
    onSearchClick: (String) -> Unit,
    onDatasourceClick: (EDatasourceType) -> Unit,
) {

    val textState = remember { mutableStateOf(TextFieldValue()) }


    Row {
        TextField(
            value = textState.value,
            onValueChange = { textState.value = it }

        )
        Button(onClick = {
            onSearchClick(textState.value.text.trim())
        }) {
            Text("查询")
        }

        val ovs = viewmodel_b.network_oversea.value
        val tt = if (ovs.first) "network-ok" else "network-bad"

        Text(text = tt)

        Spacer(modifier = Modifier.width(8.dp))


        OutlinedButton(onClick = {
            onDatasourceClick(EDatasourceType.user)
        }) {
            Text("用户主文档")
        }

        Spacer(modifier = Modifier.width(8.dp))


        OutlinedButton(onClick = {
            onDatasourceClick(EDatasourceType.firefox_bookmark)

        }) {
            Text("firefox书签")
        }

        Spacer(modifier = Modifier.width(8.dp))


        OutlinedButton(
            onClick = {
                onDatasourceClick(EDatasourceType.ytbrepo)

            }) {
            Text("ytb视频库")
        }

        Spacer(modifier = Modifier.width(8.dp))

        val qvs = viewmodel_c.query.value.toSimpleStr()
        Text("query: $qvs")

    }
}