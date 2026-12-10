package com.dkn.z_taka_etc.p42etc

import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.EUserResItem
import com.dkn.common.acommon.MD_EYES
import com.dkn.common.acommon.log_debug
import com.dkn.dkmp.etc.UserMainmdAppend
import com.dkn.jvm.bcommon.dk_ignore_exception
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.parseYtbItemFromStrLine
import com.takahome.server.jcommon.MyGuidJava
import com.takahome.server.jcommon.UserResItemJava
import org.tomlj.Toml
import org.tomlj.TomlParseError
import org.tomlj.TomlParseResult
import java.io.File
import java.util.function.Consumer

fun f_parse_uri_from_mainmd_file(file: File, ctt: String): UserResItemJava {
    log_debug("step22202 parse file $file")
    assert(file.name.endsWith(fname_ends_mainmd))
    /*
    todo 格式解析出现错误时 友好的界面提示
    #### https://www.youtube.com/watch?v=axDic_fEp9Y

孙中山是一个五星级话题。

权力使人腐败 革命使人堕落。

todo

@==@
version=0.01
url="https://www.youtube.com/watch?v=axDic_fEp9Y"
title=""
     */

    assert(ctt.lineSequence().count { it == MD_EYES } == 1) { "err34763" }

    val mdctt = ctt
        .lineSequence()
        .takeWhile { it.trimEnd() != MD_EYES }
        .joinToString("\n")

    val tomlstr = ctt
        .lineSequence()
        .dropWhile { it.trimEnd() != MD_EYES }
        .drop(1)
        .joinToString("\n")
    val result: TomlParseResult = Toml.parse(tomlstr)
    result.errors().forEach(Consumer { error: TomlParseError -> System.err.println(error.toString()) })
    assert(result.errors().isEmpty())


    var version: String? = null
    if (version == null) {
        dk_ignore_exception {
            version = result.getDouble("version")?.toString()
        }
    }
    if (version == null) {
        dk_ignore_exception {
            version = result.getString("version")
        }
    }
    if (version == null) {
        AT3.throwe("err94999 bad version")
    }
    assert(version != null)


    val title = result.getString("title")
        ?.let { if (it == "null") null else it }
    val guid = result.getString("guid")
    val url = result.getString("url")
    var tags = result.getString("keywords")
    if (tags == null) {
        tags = result.getString("tags")

    }

    val mmr = UserMainmdAppend(
        version = version!!,
        url = url!!,
        title = title,
        tags = tags,
        tags2 = tags,
    ).apply {
    }

    val itm = parseYtbItemFromStrLine(url)
    assert(itm != null) { "err90919" }
    itm!!

    val urit = UserResItemJava(
        mtime = file.lastModified(),
        guid = MyGuidJava(guid ?: UserResItemJava.f_gen_guid_from_yid(itm.ytbid!!)),
        title = title ?: "",
        type = EUserResItem.url,
        datasource = EDatasourceType.user,
//        children = TODO(),
        url = url,
        yvid = itm.ytbid!!,
//        ychannel = TODO(),
//        ychannel_id = TODO(),
//        ui_order = TODO(),
        tags = mmr.tags,
//        tags = TODO(),
//        typeCode = TODO(),
    ).apply {
        md_ctt = mdctt
        zuser_append = mmr
    }

    return urit

    /*
    val mtime: Long,
    val guid: String,
    val title: String,
    val type: EUserResItem,
    val children: MutableList<UserResItem> = mutableListOf(),
    val url: String? = null,
    val yvid: String? = null,
    val ychannel: String? = null,
    val ychannel_id: String? = null,
    val ui_order: Int = 100,
    val tags: String? = null,
    val typeCode: Int = 0,
     */

}