package org.example.project.p50view_model

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.dkn.dkmp.etc.check_websites_chinamainland
import com.dkn.dkmp.ytb.YtbUrlItem
import com.dkn.jvm.bcommon.log2_trace
import com.dkn.jvm.ccommon.mybeep
import com.dkn.z_taka_etc1.p42etc.from_clipboard_ctt_coldflow
import com.dkn.z_taka_etc1.p42etc.ytb_network_check_coldflow
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.DurationUnit
import kotlin.time.toDuration

//import java.time.Duration


class MyViewModelB() : ViewModel() {
    val clipitem = mutableStateOf<YtbUrlItem>(YtbUrlItem.dummy)
    val ontop = mutableStateOf(false)

    val network_oversea = mutableStateOf(Pair(false, "unknown" as String?))

    lateinit var cfg: ConfigUnknownCIfc
//    lateinit var gs: GlobalState

}

val viewmodel_b by lazy {
    MyViewModelB().apply {
        globalscope_run_networkcheck(this)

        globalscope_check_clipboard(this)
    }
}


private fun globalscope_run_networkcheck(vmb: MyViewModelB) {
    GlobalScope.launch {
        kotlin.time.Duration
        val clipflow = ytb_network_check_coldflow(
//            websites = check_websites_oversea,
            websites = check_websites_chinamainland,
            delayms =  3.toDuration(DurationUnit.MINUTES).toLong(DurationUnit.MILLISECONDS)
        )
        clipflow.collect { kv ->
            vmb.network_oversea.value = kv
        }
    }
}


private fun globalscope_check_clipboard(vmb: MyViewModelB) {
    GlobalScope.launch {
        val clipflow = from_clipboard_ctt_coldflow()
        clipflow.collect { urlitem ->
            vmb.clipitem.value = urlitem
            vmb.ontop.value = true
            mybeep()

            launch {
                delay(2000L)
                log2_trace("step1133 ontop false")
                vmb.ontop.value = false
            }
        }
    }
}



