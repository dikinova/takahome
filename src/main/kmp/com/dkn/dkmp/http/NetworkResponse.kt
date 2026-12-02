package com.dkn.dkmp.http

import com.dkn.common.acommon.NN
import kotlinx.serialization.Serializable

// ✅ 推荐：创建自己的响应包装类
@Serializable
data class NetworkResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: String? = null,
    val code: Int = 0,
) {

    inline val dataN:T get() = data.NN("err31933")

    companion object {
        fun <T> success(data: T): NetworkResponse<T> =
            NetworkResponse(success = true, data = data)

        fun <T> error(message: String, code: Int = -1): NetworkResponse<T> =
            NetworkResponse(success = false, error = message, code = code)
    }
}