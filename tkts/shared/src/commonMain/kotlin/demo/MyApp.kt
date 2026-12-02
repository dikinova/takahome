@file:OptIn(kotlin.js.ExperimentalJsExport::class)


package demo


import com.dkn.common.acommon.ytb.AppCommon
import com.dkn.common.acommon.ytb.ClientStore
import com.dkn.common.acommon.ytb.JsClientInfo

//import kotlinx.browser.console
import kotlin.js.console



val appc_ get() = AppCommon.curr_obj()
private val appc get() = appc_


private var _inited = false

@JsExport
fun myapp_init(js:JsTemplateStore) {
    if (_inited) return

    _inited = true
    AppCommon._curr = AppCommon(jsPlatform = true)

    val rt = appc.routes

    val tsa = TemplateStoreAdapter(js)
    rt.client_set_store(tsa)

    require(rt.client_store_hello().contains("Hello")){"err92237"}

    //console.log("id =", "abc123")
    console.log("step14186 myapp init ok")


}

@JsExport
fun myapp_curr(): MyApp {
    //myapp_init()
    return MyApp._curr
}

@JsExport
class MyApp(
//    val videoEncoded: Boolean = true,
//    val videoMime: String = "video/mp4"
) {

    fun hello(): String {
        return "Hello from MyApp! xxxx "
    }

    fun hello2(): String {
        val yvid = "xyzabc"
        val r = appc_.routes.yv_video_url_public("xyzabc","video") 
        return "appCommon $yvid $r"
    }

    fun appCommon() = appc_

    val appc get() = appc_

    fun video_decode_byte(i: Int): Int {
        /*
        这是面向js 其中只有int类型的接口。
         */
        require(i in 0..255)
        val r = appc_.routes.video_decode_byte(i.toByte(), "")
        return r.toInt().and(0xff)
    }


    fun demo_set_store(js:JsTemplateStore){
        val tsa = TemplateStoreAdapter(js)

        appc.routes.client_set_store(tsa)
    }


    companion object {
        var _curr = MyApp()
    }


}


fun fencodeBase64Utf8(input: String): String {
    val bytes = js("new TextEncoder().encode(input)")
    val binary = js("Array.from(bytes, b => String.fromCharCode(b)).join('')") as String
    return js("btoa(binary)") as String
}

fun fdecodeBase64Utf8(input: String): String {
    val binary = js("atob(input)") as String
    val bytes = js("Uint8Array.from(binary, c => c.charCodeAt(0))")
    return js("new TextDecoder().decode(bytes)") as String
}




@JsExport
external interface JsTemplateStore {
    fun getTemplate(id: String): String?
    fun saveTemplate(id: String, content: String)
    fun hello(): String

    fun client_info():JsClientInfo


}


private class TemplateStoreAdapter(
    private val js: JsTemplateStore
) : ClientStore {

    override fun getTemplate(id: String): String? =
        js.getTemplate(id)

    override fun saveTemplate(id: String, content: String) {
        js.saveTemplate(id, content)
    }

    override fun hello(): String = js.hello()

    override fun client_info():JsClientInfo = js.client_info()

    override fun log(msg:String) = console.log(msg)

    override fun error(msg:String) = console.error(msg)

    override fun encodeBase64Utf8(input: String): String = fencodeBase64Utf8(input)

    override fun decodeBase64Utf8(input: String): String = fdecodeBase64Utf8(input)
}




