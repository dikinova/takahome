package com.dkn.z_taka_etc1.p80ui_kmp.etc

import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.p62ui_common.MyPopupDialog

@Composable
fun f_dialog_simple_a(mso: MutableState<String?>, content: @Composable () -> Unit) {

    if (mso.value != null) {

        MyPopupDialog(
            onDismissRequest = {
                mso.value = null
            },
        ) {
            Box(
                modifier = Modifier.Companion.size(900.dp, 600.dp)
            ) {
                val state = rememberLazyListState()
                LazyColumn(
                    modifier = Modifier.Companion.padding(end = LocalScrollbarStyle.current.thickness),
                    state = state,
                ) {
                    items(1) { index ->
                        content()

                    }
                }
                VerticalScrollbar(
                    modifier = Modifier.Companion.align(Alignment.Companion.CenterEnd).fillMaxHeight(),
                    adapter = rememberScrollbarAdapter(scrollState = state),
                )
            }
        }
    }
}


fun opendialog(txt: String) {


}