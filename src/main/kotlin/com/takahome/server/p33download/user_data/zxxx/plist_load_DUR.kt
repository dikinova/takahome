package com.takahome.server.p33download.user_data.zxxx

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.p30service.etc.app_plist_dir
import com.takahome.server.p33download.DownUrlsRes

fun plist_load_all_PListMeta(): Sequence<PListMeta> {
    return app_plist_dir
        .listFilesAsList()
        .asSequence()
        .filter { f ->
            f.name.startsWith(PListMeta.PListNamePre)
                    && f.extension == "json"
        }
        .mapNotNull { f ->
            runCatching {
                val jsonstr = f.readText()
                val pm = ktx_json_oneline.decodeFromString<PListMeta>(jsonstr)
                pm
            }.onFailure { t ->
                appLogger.error("err42231 file:$f", t)
                Result.failure<PListMeta>(t)
            }.getOrNull()

        }
}


fun plist_load_DUR(): Sequence<DownUrlsRes> {
    /*
        按照文件名称的自然顺序排序?似乎不好排序了？
     */
    return plist_load_all_PListMeta()
        .flatMap { it.videos }
        .map { pm ->
            ATAssert(pm.res > 0) { "err64235" }
            DownUrlsRes(
                urls = pm.yvid.toYtbIdJava().to_ytb_https_video_url(),
                res = pm.res,
                info = pm.title,
            )
        }
        .also {
            log2_info("step84340 plist load metadata.")
        }
}