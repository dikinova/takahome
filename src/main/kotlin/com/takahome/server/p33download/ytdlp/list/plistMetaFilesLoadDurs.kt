package com.takahome.server.p33download.ytdlp.list

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.log_info
import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.p30service.etc.app_plist_dir
import com.takahome.server.p33download.DownUrlsRes

fun pListMetaFileLoadItemsSeq(): Sequence<PListMeta> {
    /*
    解析 plist_*.json文件 提取列表所的所有video信息。

     */
    return app_plist_dir
        .listFilesAsList()
        .asSequence()
        .filter { f ->
            f.name.startsWith(PListMeta.PListNamePrefix)
                    && f.extension == "json"
        }
        .mapNotNull { file ->
            runCatching {
                val jsonstr = file.readText()
                val pm = ktx_json_oneline.decodeFromString<PListMeta>(jsonstr)
                pm
            }.onFailure { t ->
                appLogger.error("err42231 plist file parse error. file:$file", t)
//                Result.failure<PListMeta>(t)
            }.getOrNull()

        }
}


fun plistMetaFilesLoadDurSeq(): Sequence<DownUrlsRes> {
    /*
        按照文件名称的自然顺序排序?似乎不好排序了？
     */
    return pListMetaFileLoadItemsSeq()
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
            log_info("step84340 plist load metadata.")
        }
}