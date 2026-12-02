package com.dkn.dkmp.etc

import com.dkn.common.acommon.MyGuid

fun String.toMyguid(): MyGuid {
    return MyGuid(value = this)
}

class WebsiteUrlItem(val urlstr: String)

val check_websites_oversea: List<WebsiteUrlItem> = listOf(
    WebsiteUrlItem(urlstr = "https://www.youtube.com/"),
    WebsiteUrlItem(urlstr = "https://medium.com/"),
    WebsiteUrlItem(urlstr = "https://www.rfa.org/mandarin/"),
    WebsiteUrlItem(urlstr = "https://chinadigitaltimes.net/chinese/"),
)

val check_websites_chinamainland: List<WebsiteUrlItem> = listOf(
    WebsiteUrlItem(urlstr = "https://www.jd.com/"),
    WebsiteUrlItem(urlstr = "https://www.taobao.com/"),
)