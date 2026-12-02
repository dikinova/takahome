package com.dkn.z_taka_etc1.p80ui_kmp.etc

import kotlinx.serialization.Serializable

// 辅助数据类
@Serializable
data class UserRequest(
    val name: String,
    val email: String,
    val age: Int
)

@Serializable
data class UserResponse(
    val id: Int,
    val name: String,
    val email: String,
    val age: Int,
    val createdAt: String
)