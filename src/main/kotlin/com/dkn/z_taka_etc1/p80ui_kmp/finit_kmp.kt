package com.dkn.z_taka_etc1.p80ui_kmp

import androidx.compose.ui.window.application
import com.dkn.dkmp.ytb.IPortsConfig
import com.dkn.dkmp.ytb.init_main_module_simple_a

import com.dkn.z_taka_etc1.p80ui_kmp.demo01.ItemsListScreen

fun main_init_kmp() {

    init_main_module_simple_a(object : IPortsConfig {})

    when {
        true -> {
            f_demo01_main {
                ItemsListScreen(
                    onItemClick = { item ->
                        println("点击了: ${item.title}")
                    }
                )
            }
        }

        false -> {
            application {

                MyAppMainWindowKmp(cfg = IPortsConfig.Companion.curr)

            }
        }
    }


}

