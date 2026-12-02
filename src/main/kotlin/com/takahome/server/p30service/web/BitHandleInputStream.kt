package com.takahome.server.p30service.web

import java.io.FilterInputStream
import java.io.InputStream

class BitHandleInputStream(
    input: InputStream,
    val cb: (Byte) -> Byte,
) : FilterInputStream(input) {

    override fun read(): Int {
        val value = super.read()

        if (value == -1) {
            return -1
        }
        return cb(value.toByte()).toInt()
    }

    override fun read(
        b: ByteArray,
        off: Int,
        len: Int
    ): Int {
        val count = super.read(b, off, len)

        if (count <= 0) {
            return count
        }

        for (i in off until off + count) {
            b[i] = cb(b[i])
        }

        return count
    }

}