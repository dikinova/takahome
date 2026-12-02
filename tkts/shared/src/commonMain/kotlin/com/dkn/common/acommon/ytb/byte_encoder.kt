package com.dkn.common.acommon.ytb

import kotlin.experimental.xor


interface IByteEncoder {
    fun encode(data: Byte): Byte
    fun decode(data: Byte): Byte


    companion object {

        fun join_encoders(encoders: List<IByteEncoder>): IByteEncoder {
            /*
            将对encoder的使用和table的生成代码放在接口定义外面，为了避免闭包持有外部引用而导致内存不能释放的嫌疑。
             */
            val BIT_TABLE_encode: ByteArray = run {
                ByteArray(256) { i ->
                    var t = i.toByte()
                    encoders.forEach { enc ->
                        t = enc.encode(t)
                    }
                    t
                }
            }

            val BIT_TABLE_decode: ByteArray = run {
                ByteArray(256) { i ->
                    var t = i.toByte()
                    //注意解码要逆序 顺序重要 不满足交换律。
                    encoders.reversed().forEach { enc ->
                        t = enc.decode(t)
                    }
                    t
                }
            }

            val r = object : IByteEncoder {
                override fun encode(data: Byte): Byte {
                    return BIT_TABLE_encode[data.toUByte().toInt()]
                }

                override fun decode(data: Byte): Byte {
                    return BIT_TABLE_decode[data.toUByte().toInt()]
                }
            }

            return r;
        }

    }
}

class BE位倒序 : IByteEncoder {
    override fun encode(data: Byte): Byte {
        return bitesReversal(data)
    }

    override fun decode(data: Byte): Byte {
        return bitesReversal(data)
    }

    companion object {
        inline fun bitesReversal(b: Byte): Byte {
            val b = b.toInt() and 0xFF
            var reversed = 0
            for (bit in 0 until 8) {
                reversed = (reversed shl 1) or (b shr bit and 1)
            }
            val r = reversed.toByte()
            return r
        }
    }

}

class BE位循环位移(val n: Int) : IByteEncoder {

    inline fun rotateByte(value: Byte, n: Int): Byte {
        val shift = ((n % 8) + 8) % 8

        if (shift == 0) {
            return value
        }

        val x = value.toInt() and 0xff

        val result =
            (x ushr shift) or
                    (x shl (8 - shift))

        return (result and 0xff).toByte()
    }

    override fun encode(data: Byte): Byte {
        /*
        kotlin写函数 参数是一个byte 位移量n
        将参数的二进制位循环向右移动n位 比如 10101100 右移n=3 则返回 10010101
        如果参数n<0 则向左循环位移

         */
        return rotateByte(data, n)
    }

    override fun decode(data: Byte): Byte {
        return rotateByte(data, -n)
    }

}

class BE位异或(val n: Byte) : IByteEncoder {
    override fun encode(data: Byte): Byte {
        return n.xor(data)
    }

    override fun decode(data: Byte): Byte {
        return n.xor(data)
    }

}

class MyEncoderSimpleA {

    /*
理论上存在无穷个双向映射算法。可以根据yvid的hash-int函数来构造不同的算法。
暂时选取最简单的一个。

注意：kotlin.js.ArrayBuffer、Uint8Array、@JsExport 都应该放在 jsMain，不要放到 commonMain。
你的 commonMain 只处理 ByteArray，这样 JVM 和 JS 都能编译。

 */


    companion object {

        fun build_simpleA(pa: Int, pb: Int): IByteEncoder {
            /*
            注意 不要随意使用Long类型。js平台不能良好的支持这个类型。Long这个类型就不能跨越jvm和浏览器平台。

            如果 Kotlin/JS 直接把 Long 映射成 JavaScript Number，超过 2^53 - 1 就会丢精度；
            如果全部直接映射成 BigInt，又会涉及 Kotlin/JS 运行时、互操作以及现有 JS API 类型体系的问题。

             */
            fun fb2026(vararg bs: Byte): IByteEncoder {
                require(bs.size == 4)
                val (a, b, c, d) = bs
                val encoders = listOf(
                    BE位异或(a),
                    BE位倒序(),
                    BE位异或(b),
                    BE位循环位移(n = c.toInt()),
                    BE位异或(d),
                )
                return IByteEncoder.join_encoders(encoders)
            }

            val eca = fb2026(*pa.toByteArray())
            val ecb = fb2026(*pb.toByteArray())
            return IByteEncoder.join_encoders(listOf(eca, ecb))
        }

        val curr2026: IByteEncoder by lazy {
            val VER = 1
            when (VER) {
                1 -> {
                    val pa = CryptoTools.stringHash("晴川历历汉阳树/芳草萋萋鹦鹉洲/日暮乡关何处是/烟波江上使人愁")
                    val pb = CryptoTools.stringHash("大江东去/浪淘尽/千古风流人物")
                    build_simpleA(pa, pb)
                }

                else -> BE位异或(0b10100101.toByte())
            }
        }
    }


}

fun Int.toByteArray(): ByteArray = ByteArray(4) { i ->
    (this ushr (24 - i * 8)).toByte()
}

fun Long.toByteArray(): ByteArray = longToByteArray(this)

fun longToByteArray(value: Long): ByteArray {
    val result = ByteArray(8)

    var v = value
    for (i in 7 downTo 0) {
        result[i] = (v and 0xffL).toByte()
        v = v ushr 8
    }

    return result
}

fun byteArrayToLong(ba: ByteArray): Long {
    require(ba.size == 8)

    var result = 0L

    for (b in ba) {
        result = (result shl 8) or (b.toLong() and 0xffL)
    }

    return result
}

fun concatArrays(vararg arrays: ByteArray): ByteArray {
    val total = arrays.sumOf { it.size }
    val result = ByteArray(total)
    var pos = 0
    for (arr in arrays) {
        arr.copyInto(result, pos)
        pos += arr.size
    }
    return result
}


fun f_test_demo_位运算() {
    /*
    考虑到跨平台 不能使用assert 只能使用require

kotlin中 如何用二进制表达一个byte常量
val a: Byte = 0b00000001
 */
    require(0b10000000.toInt() > 0)
    require(0b01000000.toInt() > 0)

    fun faa(n: Int) {
        require(n in 0..255)
        val t = MyEncoderSimpleA.curr2026.encode(n.toByte())
        val s = MyEncoderSimpleA.curr2026.decode(t)
        require(n.toByte() == s)
    }

    (0..255).forEach { faa(it) }

    println("all ok")


}


fun main() {

    f_test_demo_位运算()
}



