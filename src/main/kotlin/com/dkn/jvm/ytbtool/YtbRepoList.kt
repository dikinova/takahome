package com.dkn.jvm.ytbtool

import java.io.Serializable

data class YtbRepoList(
    val yid: String,
    val src目录: YtbRepoDItem,
    val srcMp4Items: List<YtbRepoDItem>,
): Serializable