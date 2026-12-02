package com.dkn.z_taka_etc1.p80ui_kmp.todo

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.TooltipPlacement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

//import org.jetbrains.compose.ui.tooling.preview.Preview

// 需要引入 Experimental API
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TooltipExample(info: String) {
    Box(
        modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
    ) {
        TooltipArea(
            tooltip = {
                // 这里是鼠标悬停时显示的气泡内容，可以自定义样式
                Surface(
                    color = Color.DarkGray,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = info,//"这是一个信息提示",
                        modifier = Modifier.padding(8.dp),
                        color = Color.White
                    )
                }
            },
            // 可选：配置延迟和位置
            delayMillis = 300, // 延迟300ms显示
            tooltipPlacement = TooltipPlacement.CursorPoint(
                offset = DpOffset(8.dp, 8.dp) // 相对于鼠标指针的偏移量
            )
        ) {
            // 这里是触发提示的目标控件
            IconButton(onClick = { /* 点击事件 */ }) {
                Icon(Icons.Default.Info, contentDescription = "信息")
            }
        }
    }
}

// 在桌面应用中运行的入口
fun main() = application {
    Window(onCloseRequest = ::exitApplication) {
        TooltipExample("abcde")
    }
}