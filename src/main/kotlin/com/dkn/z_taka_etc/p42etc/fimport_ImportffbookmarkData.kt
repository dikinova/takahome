package com.dkn.z_taka_etc.p42etc

import com.takahome.server.p33download.user_data.bookmark.etc.OLDFirefoxBookmarkServiceIfc
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc

fun fimport_导入ffbookmark数据(cfg: ConfigUnknownCIfc, ytbrepo: YtbRepoBag): OLDFirefoxBookmarkServiceIfc {
    /*

    特定目录之下的，全部导入。

    可以暂时不关注目录结构。全部 平面化的方式导入。
    主要是需要用到其中的 tags 清单名称 的属性。title等等。


     */
    return parse_firefox_bookmarks(cfg = cfg)

}