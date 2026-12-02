package com.dkn.common.acommon

import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration

@OptIn(ExperimentalAtomicApi::class)
fun prevent_too_often(
    lastHitStore: AtomicLong,
    span: Duration,
    cb: (() -> Unit)? = null
): Boolean {
    /*
    如果是返回true 那么内部的时间计数必然是已经发生了改变。
     */
    val now = AtSys.fepochMS()
    when {
        lastHitStore.load() + span.inWholeMilliseconds < now -> {
            cb?.invoke()
            lastHitStore.store(AtSys.fepochMS())
            return true
        }

        else -> {
            return false
        }
    }

}