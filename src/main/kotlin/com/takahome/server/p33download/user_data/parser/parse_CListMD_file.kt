package com.takahome.server.p33download.user_data.parser

import com.dkn.jvm.ytbtool.parse_CListMD_to_channel_pairs_simple_b
import com.dkn.z_taka_etc.p42etc.old.ChanMap
import com.takahome.server.p33download.pojo.ChanId.Companion.toChanId
import com.takahome.server.p33download.user_data.zdkn.f_calsize_通过分辨率和时间长度进行估算
import java.io.File

fun parse_CListMD_file(
    file: File,
    res: Int? = null,
    max_time_secs: Int? = null
): ChanMap {
    return file.readText()
        .parse_CListMD_to_channel_pairs_simple_b()
//        自然的去掉了重复数据
        .associateBy { it.id.toChanId() }
        .also { chanMap: ChanMap ->
            chanMap.values.forEach {
                if (res != null) {
                    it.resolution = res
                    if (max_time_secs != null) {
                        it.maxFilesize =
                            f_calsize_通过分辨率和时间长度进行估算(
                                res = res,
                                secs = max_time_secs
                            ) //size_1MB * 200
                    }

                }

            }
        }
}