package com.dkn.common.acommon.ytb

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlin.io.encoding.Base64
import kotlin.random.Random

//下面import行不能改动。
//import kotlin.js.JsExport


//下面注解不能改动。
//@JsExport
class AppCommon(
    val jsPlatform: Boolean = false,
) {

    fun hello(): String {
        return "Hello from Kotlin! AppStateJS xxxx "
    }

    fun build_tagId(
        yid: String,
        publicFlag: Boolean,
        loadVideo: Boolean,
        action: VideoActionType
    ): String {
        /*
        这是服务端调用
         */
//        val loadVideo = actionType//

        val pre = when {
            publicFlag && loadVideo -> routes.TAKA
//            publicFlag && action == VideoActionType.audio -> TAKA
            publicFlag && !loadVideo -> "TAKB"
            !publicFlag -> "TAKF"
            else -> ATIfc.curr.never("err50994")
        }
        check(pre.length == 4)

        /*
        yid中可能有-符号 只能放在最后面
         */
        val r = cutils.randomString(6)
        val tipojo = VideoTagId(pre, r, yid, action)
//        val vtagId = "${pre}_${cutils.randomString(6)}_${yid.to_yid_encoded()}_${actionType}"
        return tipojo.toTagIdStr()
    }


    fun check_tag_load_video(tagid: String): Boolean {
        return tagid.startsWith("TAKA", ignoreCase = true)
    }

    fun check_tag_load_image(tagid: String): Boolean {
        return check_tag_load_video(tagid) || tagid.startsWith("TAKB", ignoreCase = true)
    }

    fun get_video_url_public_byTagId(tagid: String): String {
//        val yvid = get_yid_from_tagId(tagid)
        val tipojo = VideoTagId.fromTagId(tagid)
//        val ps = tagid.split("-")
        return routes.yv_video_url_public(yvid = tipojo.yid, action = tipojo.action.name)//todo
    }

    fun get_yid_from_tagId(tagid: String): String {
        /*
        这是客户端调用
         */
        val demo = "TAKA-123456-"
//        val ps = tagid.split("-")
        val tipojo = VideoTagId.fromTagId(tagid)

        return tipojo.yid
    }


    val routes = VideoServerRoutes()

    val cutils = CommonUtils()

    val ati get() = ATIfc.curr


    val test_lazy by lazy { TestJsDemo() }

    suspend fun test_suspend(): String {
        return "hello from suspend"
    }

    val invHint26 get() = InvitationHint.invHint2601

    companion object {
        var _curr = run {
            //这是server使用的版本 browser需要另外设置
            AppCommon(jsPlatform = false)
        }
        
        val curr get() = _curr

        fun curr_obj() = curr
    }


}

//@JsExport
class TestJsDemo() {

    fun hello() = "Hello from TestJsDemo"

}


data class VideoTagId(val pre: String, val r: String, val yid: String, val action: VideoActionType) {

    fun toTagIdStr(): String {
        /*
        ${appCommon.cutils.randomString(6)}
         */
        val vtagId = "${pre}_${r}_${yid.to_yid_encoded()}_${action}"

        return vtagId
    }

    companion object {

        fun fromTagId(tagId: String): VideoTagId {
            val ps = tagId.split("_")
            val pre = ps[0]
            val r = ps[1]
            val yid = ps[2].to_yid_original()
            val action = ps[3]
            return VideoTagId(pre = pre, r = r, yid = yid, action = VideoActionType.valueOf(action))


        }

    }
}


object CryptoTools {
    /*
    这个对象不要使用JsExport
    方便代码进行混淆

https://github.com/whyoleg/cryptography-kotlin

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("dev.whyoleg.cryptography:cryptography-core:0.6.0")
            implementation("dev.whyoleg.cryptography:cryptography-provider-optimal:0.6.0")
        }
    }
}



     */

    suspend fun hash_sha256_str_hex_async(s: String): String {

        val r = sha256.hash(s.encodeToByteArray())
        return r.toHexString()
    }

    private val sha256 get() = CryptographyProvider.Default.get(SHA256).hasher()

    fun hash_sha256_str_hex(s: String): String {
        /*
        转换为bytearray
        首先用sha256计算
        转换为 hex lowercase
         */

        // get a hasher

        // hash a message

        return sha256.hashBlocking(s.encodeToByteArray()).toHexString()
    }

    fun stringHash(str: String): Int {
        /*
        这是简单实现的完全跨平台的版本。
         */
        var hash = 0

        for (c in str) {
            hash = (hash * 31 + c.code) //and 0xFFFFFFFFL
        }

        return hash
    }

    fun stringHashId(str: String): String {
        return stringHash(str).toUInt().toString(36)
    }

    fun fnv1a32(data: ByteArray): Int {
        var hash = 0x811C9DC5.toInt()

        for (b in data) {
            hash = hash xor (b.toInt() and 0xFF)
            hash *= 0x01000193
        }

        return hash
    }


}


//@JsExport
class CommonUtils {

    private val _chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    fun randomString(length: Int): String {
        return buildString(length) {
            repeat(length) {
                append(_chars.random())
            }
        }
    }

    fun decode_myspecial(s: String): String {
        /*
        过滤掉 非ascii字符
        hex tobytearray
        decode byte
        tostring utf-8

        const encoded2 = str
            .trim()
            .replace(/[^\x21-\x7E]/g, "");

        const reversed = Array
            .from(encoded2)
            .reverse()
            .join("");

        const decd = base64Decode(reversed);

        return decd;
         */
        var ctt = s
        ctt = rotateString(ctt, -33)

        ctt = ctt.trim().replace(Regex("""[^\x21-\x7E]"""), "")
        ctt = ctt.reversed()
        ctt = base64_decode_str(ctt)

        ctt = ctt.drop(zh_chars.length)

        return ctt
    }

    fun encode_myspecial(s: String): String {
        var ctt1 = base64_encode_str(zh_chars + s).reversed().f_add_干扰字符()
        ctt1 = rotateString(ctt1, 33)
        return ctt1
    }


}


private val zh_chars by lazy {
    "人之初性本善性相近相远苟不教性乃迁教之道贵以专昔孟母择邻处子不学断机杼" +
            "不爱江山爱美人窈窕素女君子好逑"
}

private fun String.f_add_干扰字符(): String {
    val s = this
    val zcbytes = zh_chars.toCharArray()
    return buildString {
        s.forEach { c ->
            append(c)
            val apa = zh_chars.get(Random.nextInt(zcbytes.size))
            val apb = zh_chars.get(Random.nextInt(zcbytes.size))
            append(apa)
            append(apb)
            append(" ")
        }
    }
}

fun base64_encode_str(s: String): String {
    /*
    kotlin js中 将string 使用utf-8转换为bytearray 如何写
    不要用 String.toByteArray() 这个依赖jvm 在js中不支持。
     */
    return Base64.encode(s.encodeToByteArray())
}

fun base64_decode_str(s: String): String {
    return Base64.decode(s).decodeToString()
}

fun rotateString(s: String, n: Int): String {
    /*
用kt代码写一个字符串变换函数
将字符串s向右循环移动n个字符
比如 abcd 向右循环移动n=5 生成字符串  dabc
如果n是负数 则是向左移动

println(rotateString("abcd", 1))   // dabc
println(rotateString("abcd", 2))   // cdab
println(rotateString("abcd", 5))   // dabc

println(rotateString("abcd", -1))  // bcda
println(rotateString("abcd", -2))  // cdab


 */

    if (s.isEmpty()) return s
    val shift = n.mod(s.length)
    return s.takeLast(shift) + s.dropLast(shift)
}


//@JsExport
enum class VideoActionType {
    video, audio //, none,
}


//@JsExport
class InvitationHint(val hint: String, val hash: String) {

    fun verify(str: String): Boolean {
        val a = CryptoTools.stringHashId(str.trim()) == hash;
        val b = CryptoTools.stringHashId(hint + str.trim()) == hash;
        return a || b
    }

    companion object {
        val invHint2601: InvitationHint by lazy {
            InvitationHint(
                hint = "Hello26",
                hash = "jc6yui",
            )
        }

        val curr get() = invHint2601
    }
}


val appCommon: AppCommon
    get() {
        /*
        不知道js平台能否良好实现lazy
        目前只在服务端使用这个
         */
        return AppCommon.curr
    }
