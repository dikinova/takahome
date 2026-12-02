package com.takahome.server.p30service.pgsql

import java.util.*
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid

inline fun ByteArray.toJavaUUID() = f_bytearray_to_uuid(this)
inline fun UUID.toByteArray() = f_uuid_to_bytearray(this)


inline fun ByteArray.toHashKeyWrapper() = ByteArrayHashKey(this)
class ByteArrayHashKey(data: ByteArray) {

    /*
使用data的content hash
可以用作hash map之中的key

ai给出几个重点
对data进行copy 防止外部修改
缓存hash code 不用每次计算

 */

    val data: ByteArray = data.copyOf()

    private val cachedHashCode: Int = this.data.contentHashCode()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ByteArrayHashKey) return false

        return data.contentEquals(other.data)
    }

    override fun hashCode(): Int = cachedHashCode
}


@OptIn(ExperimentalUuidApi::class)
inline fun f_bytearray_to_uuid(ba: ByteArray): UUID {

    /*
实现两个函数，完成 ByteArray and java.util.UUID之间的相互转换

ai已经给出实现。
我后来没有使用。改用kt自带的内部实现。
 */


    require(ba.size == 16) {
        "ByteArray must contain exactly 16 bytes"
    }

    return Uuid.fromByteArray(ba).toJavaUuid()

    var most = 0L
    var least = 0L

    for (i in 0 until 8) {
        most = (most shl 8) or (ba[i].toLong() and 0xffL)
    }

    for (i in 8 until 16) {
        least = (least shl 8) or (ba[i].toLong() and 0xffL)
    }

    return UUID(most, least)
}

@OptIn(ExperimentalUuidApi::class)
inline fun f_uuid_to_bytearray(uuid: UUID): ByteArray {

    return uuid.toKotlinUuid().toByteArray()

    val ba = ByteArray(16)

    var most = uuid.mostSignificantBits
    var least = uuid.leastSignificantBits

    for (i in 7 downTo 0) {
        ba[i] = (most and 0xffL).toByte()
        most = most ushr 8
    }

    for (i in 15 downTo 8) {
        ba[i] = (least and 0xffL).toByte()
        least = least ushr 8
    }

    return ba
}