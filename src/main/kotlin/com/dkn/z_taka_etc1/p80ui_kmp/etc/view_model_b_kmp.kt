package com.dkn.z_taka_etc1.p80ui_kmp.etc

//import com.dkn.bcommon.log_trace
//import com.dkn.ccommon.mybeep
//import com.dkn.takahome.p37download.IConfigX
//import com.dkn.akmp.etc.check_websites_chinamainland
//import com.dkn.takahome.p38etc.from_clipboard_ctt_coldflow
//import com.dkn.takahome.p38etc.ytb_network_check_coldflow
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.dkn.dkmp.ytb.IPortsConfig
import com.dkn.dkmp.ytb.YtbUrlItem


class MyViewModelBKmp() : ViewModel() {
    val clipitem = mutableStateOf<YtbUrlItem>(YtbUrlItem.dummy)
    val ontop = mutableStateOf(false)

    val network_oversea = mutableStateOf(Pair(false, "unknown" as String?))

    lateinit var cfg: IPortsConfig
//    lateinit var gs: GlobalState

}

val viewmodel_b_kmp by lazy {
    MyViewModelBKmp().apply {
//        globalscope_run_networkcheck(this)

//        globalscope_check_clipboard(this)
    }
}


//private fun globalscope_run_networkcheck(vmb: MyViewModelBKmp) {
//    GlobalScope.launch {
//        Duration
//        val clipflow = ytb_network_check_coldflow(
////            websites = check_websites_oversea,
//            websites = check_websites_chinamainland,
//            delayms =  3.toDuration(DurationUnit.MINUTES).toLong(DurationUnit.MILLISECONDS)
//        )
//        clipflow.collect { kv ->
//            vmb.network_oversea.value = kv
//        }
//    }
//}


//private fun globalscope_check_clipboard(vmb: MyViewModelBKmp) {
//    GlobalScope.launch {
//        val clipflow = from_clipboard_ctt_coldflow()
//        clipflow.collect { urlitem ->
//            vmb.clipitem.value = urlitem
//            vmb.ontop.value = true
//            mybeep()
//
//            launch {
//                delay(2000L)
//                log_trace("step1133 ontop false")
//                vmb.ontop.value = false
//            }
//        }
//    }
//}



