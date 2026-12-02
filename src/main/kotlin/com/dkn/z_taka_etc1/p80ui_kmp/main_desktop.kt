package com.dkn.z_taka_etc1.p80ui_kmp

import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

//import com.dkn.takahome.p80ui_kmp.demo01.ItemsListScreen

fun main() {
//    f_demo01_main()
}

fun f_demo01_main(content: @Composable (() -> Unit)) {
    application {
        Window(onCloseRequest = ::exitApplication) {
            MaterialTheme(content = content)

        }
    }
}

/*

            {
                ItemsListScreen(
                    onItemClick = { item ->
                        println("点击了: ${item.title}")
                    }
                )
            }

 */