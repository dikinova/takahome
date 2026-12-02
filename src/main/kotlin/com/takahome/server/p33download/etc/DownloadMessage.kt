package com.takahome.server.p33download.etc

import kotlinx.serialization.Serializable

@Serializable
data class DownloadMessage(
    val instance: String,
    val yid: String,

    )




