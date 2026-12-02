package com.dkn.jvm.bcommon.old

import org.apache.commons.codec.binary.Base32
import org.apache.commons.codec.binary.Hex
import java.security.MessageDigest

object Md5Base32Example {
    @Throws(Exception::class)
    @JvmStatic
    fun main(args: Array<String>) {
        val input = "HelloWorld"

        // 计算 MD5
        val md = MessageDigest.getInstance("MD5")
        val md5Bytes = md.digest(input.toByteArray(charset("UTF-8")))


        //        byte[] bytes = Hex.decodeHex(md5Hex.toCharArray());

//        DigestUtils.md5Hex()
        val base32Encoded = f_md5_to_base32(md5Bytes)




        println("Input: " + input)
        println("MD5 (Base32): " + base32Encoded)
        /*

        Input: HelloWorld
        MD5 (Base32): NDQQT4HUBSTSUFPALTBCPBXY4Y======
        后面的=字符是多余的 删除即可
        可以转换为小写字母存储。

         */
    }

    fun f_md5_to_base32(md5Bytes: ByteArray): String {
        // Base32 编码
        val base32 = Base32()
        val base32Encoded = base32.encodeToString(md5Bytes)
        val r = base32Encoded.dropLastWhile { it == '=' }
        assert(r.length == 26)
        return r

    }

    fun f_md5_to_base32_lowercase(md5hex: String): String {
        /*
        base32本身的规范是大写字母+数字。为了使用方便，我使用的全部是小写字母。
         */
        val bytes = Hex.decodeHex(md5hex.toCharArray());
        return f_md5_to_base32(bytes).lowercase()
    }
}