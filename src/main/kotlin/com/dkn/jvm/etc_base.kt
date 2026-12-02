@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.jvm

import kotlin.concurrent.atomics.ExperimentalAtomicApi

fun Any.identityHashCode(): Int {
    /*
    不要用address来获取object的id 因为地址是可能移动的 可能变化的

     */
    return System.identityHashCode(this)
}