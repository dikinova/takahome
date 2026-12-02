package org.example.project.p65component

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.EUserResItem
import com.dkn.common.acommon.IToSimpleStr
import com.dkn.dkmp.gui.IUiResEntry
import com.takahome.server.jcommon.UserResItemJava
import org.example.project.p50view_model.IServiceUI




fun IUiResEntry.Companion.fromMyResItem(uri: UserResItemJava, tidx: Int, su: IServiceUI): IUiResEntry {
    val _jsonstr = JSON.toJSONString(uri.copy(children = mutableListOf()))!!
    val isdir = uri.type == EUserResItem.dir
    val DD = uri.type.name.take(1).uppercase()// if (isdir) "D" else "U"
    val _channel = uri.ychannel?.let { "[${DD}@$it] " } ?: ""

    val _yvid = uri.yvid
    val _tt = if (isdir) uri.title else su.item_title(_yvid!!)
    val _title = "$_channel${_tt}"

    return object : IUiResEntry {
        override val details: String
            get() = _jsonstr
        override val title: String
            get() = _title
        override val pathStr: String
            get() = uri.title
        override val guid: String
            get() = uri.guid.value
        override val entity: IToSimpleStr
            get() = uri
        override val tmpIdx: Int
            get() = tidx
        override val entity_id: String?
            get() = _yvid
    }
}