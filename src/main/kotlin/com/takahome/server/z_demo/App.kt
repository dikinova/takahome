package com.takahome.server.z_demo

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import com.takahome.server.z_taka_etc3.deprecated.f_app_main
import org.example.project.etc.HelloJava

@Composable
@Preview
fun App() {
    HelloJava.f_hello()

    f_app_main()
    var text_demo by remember { mutableStateOf("Hello, World!") }

    MaterialTheme {

        Column {
//            DemoPage()


            Button(onClick = {

            }) {
                Text("点击打开主文档")
            }

            Button(onClick = {
                text_demo = "Hello, Desktop!"
            }) {
                Text(text_demo)
            }


        }


    }
}