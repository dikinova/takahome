package com.dkn.z_taka_etc1.p80ui_kmp.etc

import androidx.compose.runtime.mutableStateOf
import com.dkn.dkmp.ytb.IPortsConfig
import com.dkn.dkmp.ytb.QueryRequest
import com.dkn.dkmp.ytb.UserResItem
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch


class MyViewModelCKmp() {
    val query_obj = mutableStateOf(QueryRequest())

    lateinit var cfg: IPortsConfig

    var items_left_u100_dirs: List<UserResItem> = listOf()
    var items_right_u102_urls: List<UserResItem> = listOf()

    fun update_query() {

        val qobj = query_obj.value
        GlobalScope.launch {
            val res = com.dkn.dkmp.http.INetFetcher.curr.api_query(qobj)
            if (res.success) {
                items_left_u100_dirs = res.dataN.items_left_u100_dirs
                items_right_u102_urls = res.dataN.items_right_u102_urls

            }


        }


    }


    companion object {
        fun build_a(cfg: IPortsConfig): MyViewModelCKmp {
            val vm = MyViewModelCKmp()
            vm.cfg = cfg
//            vm.gs = gs
            vm.update_query()
            return vm

        }

    }
}

