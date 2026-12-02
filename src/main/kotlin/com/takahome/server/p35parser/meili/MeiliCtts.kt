package com.takahome.server.p35parser.meili

import com.takahome.server.app_meili_index_version
import com.takahome.server.p33download.appCtx


private val AMIV get() = app_meili_index_version

private val AEI get() = appCtx.envInstance

val app_meili_video_index by lazy { "ytb-video-$AEI-$AMIV" }
val app_meili_plist_index by lazy { "ytb-plist-$AEI-$AMIV" }
val app_meili_chan_index by lazy { "ytb-chan-$AEI-$AMIV" }