@file:Suppress("FunctionName", "PropertyName", "LocalVariableName")

package com.dkn.common.acommon.ytb

import com.dkn.common.acommon.ktx_json_pretty
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.hours

//下面import行不能改动。
//import kotlin.js.JsExport

//下面注解不能改动。
//@JsExport
open class VideoServerRoutes {

    val PRE: String get() = site_prefix

    val appPRE get() = PRE

    private val Ytb = "y"

    val TAKA get() = "TAKA"

    fun js_myplayer_url() = "${url_takahome_static()}/my_player/my_player.js"

    fun yv_page_video(yvid: String) = "${PRE}/api/$Ytb/video/${yvid}.html"

    fun yv_page_video_public(yvid: String) = "${PRE}/public/$Ytb/video/${yvid}.html"

    fun yv_video_url(yvid: String) = "${PRE}/api/$Ytb/video/${yvid}.mp4"

    fun yv_video_search(pre: String = "") = "${pre.trim()}${PRE}/search"

    fun yv_video_search_pubic(website: String = "") = "${website.trim()}${PRE}/public/search"

    val VENC_VER by lazy {
        //这是常量。CS两端共享的。如果变动 必须编译客户端。
        "V02"
    }

    fun yv_video_url_public(yvid: String, action: String): String {
        /*
        路径中两个yvid
        是考虑到mpd的分片文件 m4s 的获取 可能指向相对路径。所以需要这种结构，方便设计 m4s文件的路径。
        action必须编码的路径之中 而不是query para
        因为mpd会转化为m4s的访问 此时会丢失para信息
//        val paras = if (action?.trimToNull() != null) "?action=${action}" else ""

         */
        return "${PRE}/public/$Ytb/${yv_video_action_dir_part(yvid, action = action)}/default.mpd"
    }

    fun yv_video_action_dir_part(yvid: String, action: String): String {
        /*
                必须将action编码到路径之中。
                可以用作url一部分
                也可以用作file path的一部分

                这里面的参数必须是str类型。
                因为会在server web route中传入字符串参数 比如 {action} 这种占位符。

         */
//        val hashhex = CryptoTools.hash_sha256_str_hex(yvid.repeat(3)).take(10)
        var hashhex = CryptoTools.stringHashId(yvid.repeat(3))//.take(10)
        //todo 这里url生成 与 javalin中的url pattern出现了差异。
        hashhex = "H"
//        val action = action ?: "video"
        return "venc_${VENC_VER}_${hashhex}_$yvid/$action"
    }

    fun yv_m4s_url_public(yvid: String, segment: String, action: String): String {
        /*
        路径中两个yvid
        是考虑到mpd的分片文件 m4s 的获取 可能指向相对路径。所以需要这种结构，方便设计 m4s文件的路径。
        给javalin做路由mapping的时候
        一个是 /a/b/c/d.mpd
        一个是 /a/b/c/{file}
        这两个映射会互相冲突吗

         */
        return "${PRE}/public/$Ytb/${yv_video_action_dir_part(yvid, action = action)}/${segment}"
    }

    fun yv_image_url(yvid: String) = "${PRE}/api/$Ytb/video/${yvid}.webp"

    fun yv_image_url_public(yvid: String): String {
        return "${PRE}/public/$Ytb/img_enc/${yvid}_i"
    }

    fun url_takahome_files() = "${PRE}/public/files"

    fun url_takahome_static() = "${PRE}/public/static"


    fun video_encode_byte(d: Byte, yvid: String): Byte {
        return MyEncoderSimpleA.curr2026.encode(d)
    }

    fun video_decode_byte(d: Byte, yvid: String): Byte {
        return MyEncoderSimpleA.curr2026.decode(d)
    }

    val browser_db_ukey_name: String by lazy {
        val VER = "V02"
        "user_pwd_hash_$VER"
    }

    val browser_db_ukey_expire: Int by lazy {
        //为了跨平台js 尽量不要使用long 避免风险
        // 单位秒
        12.hours.inWholeSeconds.toInt()
    }

    val search_tpl_data: List<KtTemplateCategory> by lazy {
        val VER = 1
        when (VER) {
            1 -> {
                pageContext.cats
            }

            else -> {
                throw IllegalStateException("err97177")
//                tpl_category_01()
            }

        }
    }

    val app_search_textarea_ID = "query-input"
    val app_search_tplbtn_ID = "query-tpl-btn"


    lateinit var _client_store: ClientStore
    fun client_set_store(ts: ClientStore) {
        /*
        这是一个实验。尝试看能否通过 ts代码 将接口的实现 注入到kt代码之中。已经可以正常使用。
        该接口只能从ts客户端调用。
         */
        _client_store = ts

        val cinfo = ts.client_info()
        //浏览器prefix来源于pathname第一个目录层级的名称。这个规则不变。
        val prefix = cinfo.pathname.split("/").first { it.trim().isNotEmpty() }
        site_prefix = "/$prefix"

        ts.log("step47154 site_prefix $site_prefix ${ts.hello()}")


    }

    lateinit var pageContext: ClientPageContext

    fun client_store_hello(): String {
        return _client_store.hello()
    }


    companion object {
        /*
        这个必须外部注入。服务端以及客户端都需要注入。是全局变量，不要使用类变量。

        服务端来自配置文件。目前仅仅使用缺省值。

        客户端是如何注入的？数据从何处来？
            在函数中 client_set_store 初始化。
            浏览器prefix来源于pathname第一个目录层级的名称。这个规则不变。不需要从服务端注入页面数据。

        val PRE by lazy { "/takahome" }

        */
        lateinit var site_prefix: String
    }


}

//@JsExport
@Serializable
class ClientPageContext(
    val hello: String = "HelloABC",
    val cats: List<KtTemplateCategory> = listOf(),

) {
    /*
    这个类会在每个页面之中 传递给客户端js之中。

     */
    companion object {

        val dummy by lazy {
            ClientPageContext(
                cats = emptyList(),// tpl_category_01(),
            )
        }

    }
}


private val _appc get() = AppCommon.curr_obj()

//@JsExport
fun client_page_context(s: String) {
    /*
    该函数仅仅在客户端编译为js运行。不会在服务端调用。

     */
    fun String.encodeBase64() = _appc.routes._client_store.encodeBase64Utf8(this)
    fun String.decodeBase64() = _appc.routes._client_store.decodeBase64Utf8(this)

    val serializer = ClientPageContext.serializer()
//    val s_default by lazy {
//        dkn_json_pretty.encodeToString(serializer, ClientPageContext.dummy).encodeBase64()
//    }
    val s = s
    val decodedS = s.decodeBase64()
    val pctx = ktx_json_pretty.decodeFromString(serializer, decodedS)
    _appc.routes.pageContext = pctx
}


//@JsExport
class JsClientInfo(
    var pathname: String,
) {
    /*
window.location.origin;   // https://example.com:8080
window.location.pathname; // /video/index.html
window.location.search;   // ?id=123
window.location.hash;     // #player
     */
}


//@JsExport
interface ClientStore {
    fun getTemplate(id: String): String?
    fun saveTemplate(id: String, content: String)
    fun hello(): String

    fun client_info(): JsClientInfo

    fun log(msg: String)
    fun error(msg: String)

    //这里两个函数其实可以不用 kt内置了base64的支持。
    fun encodeBase64Utf8(input: String): String
    fun decodeBase64Utf8(input: String): String

}


/*
export interface TemplateItem {
  id: string;
  title: string;
  content: string;
}

export interface TemplateCategory {
  id: string;
  title: string;
  items: TemplateItem[];
}

 */


//@JsExport
@Serializable
class KtTemplateItem(
    val id: String,
    val title: String,
    val content: String,
)

//@JsExport
@Serializable
class KtTemplateCategory(
    val id: String,
    val title: String,
    val items: MutableList<KtTemplateItem> = mutableListOf(),
)


