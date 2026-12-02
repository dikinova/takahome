package com.dkn.dkmp.http

import kotlinx.serialization.Serializable

@Serializable
data class HelloObj(
    val id: Long,
    val s: String,
    val x: Int,
    val y: Double,
) {


    companion object {

        val dummy_a by lazy { HelloObj(-1, "aaa", 11, 111.11) }
        val dummy_b by lazy { HelloObj(-2, "bbb", 11, 111.11) }
    }
}