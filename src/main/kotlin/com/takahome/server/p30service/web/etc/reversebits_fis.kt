package com.takahome.server.p30service.web.etc

/*

    kotlin实现函数，参数是 FileInputStream类型。返回一个 InputStream类型。
    功能实现是，对input的每个字节，做字节内的位按照顺序反转（ 将 01010011 转换为 11001010)

    如果你是要处理几十 GB 的文件，还可以进一步把这个实现优化成使用一个 256 字节的 bit-reverse lookup table，避免每个 byte 都调用 Integer.reverse()。



 */

import java.io.FileInputStream
import java.io.InputStream

fun reverseBitsFIS(input: FileInputStream): InputStream {
    return object : InputStream() {

        override fun read(): Int {
            val value = input.read()

            if (value == -1) {
                return -1
            }

            return Integer.reverse(value) ushr 24
        }

        override fun read(
            buffer: ByteArray,
            offset: Int,
            length: Int
        ): Int {
            val count = input.read(buffer, offset, length)

            if (count == -1) {
                return -1
            }

            for (i in offset until offset + count) {
                buffer[i] = Integer.reverse(buffer[i].toInt() and 0xFF)
                    .ushr(24)
                    .toByte()
            }

            return count
        }

        override fun close() {
            input.close()
        }
    }
}