package com.dkn.dkmp.ytb

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.JsonUtils
import com.dkn.common.acommon.log_info
import com.dkn.dkmp.http.INetFetcher
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

fun init_main_module_simple_a(cfgxy: IPortsConfig) {
    AtSys
    IPortsConfig.curr = cfgxy// object : IConfigXY {}
    GlobalStateKmp.curr_gs = GlobalStateKmp(cfg = IPortsConfig.curr)
    val port = IPortsConfig.curr.server_port_ktor
    val baseUrl = "http://localhost:$port"
    INetFetcher.curr = INetFetcher.simple_fetcher(
        baseUrl,
        auto_new_client = cfgxy.http_client_auto_new_client,
    )
    IServiceUIKmp.curr = IServiceUIKmp.build_su()

    GlobalScope.launch {
        return@launch
        val su = IServiceUIKmp.curr

        log_info("start53157")
        val hobj = su.netfetcher.api_hello()
        log_info("step83649 ${JsonUtils.toPrettyJson(hobj)}")

        val obj2 = su.netfetcher.api_query(QueryRequest.dummy_a)

        log_info("step69181 ${JsonUtils.toPrettyJson(obj2)}")

    }
}