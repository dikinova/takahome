package com.takahome.server.p33download.config

import kotlinx.serialization.Serializable

@Serializable
class UserInfo(
    val id: String,
    val name: String,
    val note: String,
    val email: String,
)