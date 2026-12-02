package com.dkn.jvm.ccommon.etc

import com.dkn.dkmp.ytb.pojo.YtbChannelInfo


class YtbRepoInfo(
    val channels: List<YtbChannelInfo>,
    val jkj_blacklist_chaIds: List<String>,
    val v每月下载额度: Long = -1,

    val jkj_ChaId_strict: Boolean,

    ) {

    val chan_map = channels.associateBy { ycf -> ycf.id }

}


/*



配置是repo
对外通过service提供查询服务

 */