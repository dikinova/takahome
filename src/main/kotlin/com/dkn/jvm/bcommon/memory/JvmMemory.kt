package com.dkn.jvm.bcommon.memory

import com.dkn.jvm.ccommon.withThousandSeparator

data class JvmMemory(
    /**
    JVM能分配的最大堆内存（字节）
     */
    val maxMemory: Long,
    //JVM当前分配的堆内存总量（字节）
    val capMemory: Long,
    //实际已使用内存
    val usedMemory: Long,
) {

    fun to_simplestr(): String {
        fun fa(a: Long): String {
            return "${(a / 1024 / 1024).withThousandSeparator()}MB"
        }

        val s = "maxMemory=${fa(maxMemory)} capMemory=${fa(capMemory)} usedMemory=${fa(usedMemory)}"
        return s
    }

    fun toSimplestr(): String {
        return "JvmMemory(used=${formatBytes(usedMemory)}, cap=${formatBytes(capMemory)}, max=${formatBytes(maxMemory)})"
    }

    private fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> String.format("%.2f MB", bytes / 1024.0 / 1024.0)
            else -> String.format("%.2f GB", bytes / 1024.0 / 1024.0 / 1024.0)
        }
    }

}