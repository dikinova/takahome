@file:Suppress(
    "FunctionName",
    "PropertyName",
    "ObjectPropertyName",
    "SpellCheckingInspection",
    "IntroduceWhenSubject"
)
@file:OptIn(ExperimentalAtomicApi::class)

package com.takahome.server.p33download


import com.dkn.common.acommon.prevent_too_often
import com.dkn.jvm.bcommon.app_is_prod
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.hours


private val _last_hit_autotest_store = AtomicLong(0)
fun app_run_autotest(): Boolean {
    val flag = when {
        app_is_prod -> true
        else -> true
    }
//    val spanSilentHours = 12.hours// (60 * 24 / 2).minutes
    return prevent_too_often(
        lastHitStore = _last_hit_autotest_store,
        span = 12.hours
    )
}


/*

prod环境准备
    读取数据的加载路径 prod_ss_base？
    prod_v100 已经创建
    将 jkj webdav映射到本地 路径上
 */


