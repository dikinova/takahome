package org.example.project.p70ui


//import org.example.project.viewmodel.viewmodel
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.ccommon.mybeep
import com.dkn.z_taka_etc1.p42etc.gbs
import com.dkn.z_taka_etc1.p42etc.parse_firefox_bookmarks
import com.takahome.server.p33download.zetc.main_server_module_init
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


fun main2() = application {

    val ms = System.currentTimeMillis() / 1000 / 5
    println("ms: $ms")
    val w = Window(
        state = rememberWindowState(),
        onCloseRequest = ::exitApplication,
        title = "KotlinProject",
        alwaysOnTop = true,

        ) {
//        App()
    }
}



//sampleStart
fun simple(): Flow<Int> = flow { // flow builder
    for (i in 1..3) {
        delay(100) // pretend we are doing something useful here
        emit(i) // emit next value
    }
}

class ClipItem(val url: String, val ytbid: String? = null)


class YtdMainJson(val yvid: String, val title: String?, val url: String)


fun main_gui_app() {
    if (true) {
        mybeep()


    }

    main_server_module_init()
    val cfg = gbs.fileservice.cfgx

    val firefoxmark = parse_firefox_bookmarks(cfg)


    log2_debug("step50151 ")


//    return

    application {


        when {
            false -> {
//                MyAppMainWindowKmp(cfg= IConfigXY.curr)
            }

            true -> {
                MyAppMainWindow()

                MyAppWindowSideWindow(cfg = cfg, firefoxmark = firefoxmark)
            }
        }


    }
}


/*




 */