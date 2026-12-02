package org.example.project.uidemo

import androidx.compose.foundation.layout.Column
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent


@Composable
fun ApplicationScope.MyAppWindow() {
    // add mutableState here
    val windowAdapter by lazy {
        object : WindowAdapter() {
            override fun windowActivated(e: WindowEvent?) {
                super.windowActivated(e) // add mutableState logic
            }
        }
    }

    val windowState = rememberWindowState(
        width = 800.dp,
        height = 600.dp,
        position = WindowPosition(Alignment.Center)
    )

    Window(
        state = windowState,
        onCloseRequest = ::exitApplication,
        title = "",
    ) {
        window.addWindowListener(windowAdapter)
        // some conditions in another nested window that depends on that mutablestate
        window.requestFocus()


    }

}


@Composable
fun Listcars() {

    class CarData() {

    }


    var datas = listOf<CarData>()

    datas = (0 until 10).map { CarData() }

    Column {
        datas.forEachIndexed { idx, d ->
            Card() {
                Text(text = idx.toString())
            }
        }
    }


}



