package com.takahome.server.p33download.msg

import com.dkn.common.acommon.AtSys
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.toMd5HexStringLower
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.download.VideoParaIfc
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.etc.DownloadMessage
import com.takahome.server.p33download.user_data.zxxx.asFilenameDropLastNExts
import java.io.File
import kotlin.time.Duration.Companion.hours

private val ExtStartJson = ".start.json"
private val ExtVsJson = ".vs.json"

val StartMsg_数据有效时间 = 24.hours
val StartMsg_文件保留时间 = (24 * 3).hours

val ReportAllMsg_文件保留时间 by lazy {
    /*
    如果多个instance都共享save和repo目录。
    那么 这个文件的价值将大大降低，几乎没有什么用处。如此不同节点的这个文件的数据将高度重合。

     */
    6.hours
}
val ReportMsg_数据有效时间 = 3.hours

fun f_msg_start_writefile(para: VideoParaIfc) {
    /*

    保存 yid.md5hex是一个很好的设计。避免yid的编码问题。
        最后感觉还是缺失了信息。不太好用。在后面添加了[]区域用来保存yid。如此md5就没有太大意义了。
    应该有单独的区域  i-$instance

    ms md5两个字段都可以去掉。文件的mtime本身就是时间标记了。

    文件名称必须用 i-Inst开头，后续匹配的时候依赖这条规则。

     */
    val now = AtSys.fepochMS()
    val meInst = appCtx.envInstance
    val md5 = para.yvid.toMd5HexStringLower()

    val fname = "i-${meInst}_start_ms-${now}_md5-${md5}[${para.yvid}].start.json"
    val fname2 = "i-${meInst}_start[${para.yvid}].start.json"

    val ele = DownloadMessage(instance = appCtx.envInstance, yid = para.yvid)
    val file = File(AppDirLayout.curr.work_msg_dir, "_" + fname2)
    file.writeText(ktx_json_oneline.encodeToString(ele))
    file.renameToNameDropFirstChars(1)

}

fun f_msg_clear_startjson() {
    /*
写文件的时候 同时删除太久的 start-json文件
 */
    val lmt = AT3.fepochMS() - StartMsg_文件保留时间.inWholeMilliseconds// (24 * 3).hours.inWholeMilliseconds
    AppDirLayout.curr.work_msg_dir.listFilesAsList()
        .asSequence()
        .filter {
            it.name.endsWith(ExtStartJson)
                    && it.lastModified() < lmt
        }
        .forEach {
            it.deleteIgnoreError()
        }
}

fun f_msg_write_ReportAll() {
    /*
    每个60分钟调用该函数
    将所有yvid信息写入msg目录

     */
    val meInst = appCtx.envInstance
    val now = AT3.fepochMS()

    val yvms: List<YtdVideoMsg> = run {
        appCtx.repo_service_base.all_yvids_sequence()
            .map {
                YtdVideoMsg(
                    yid = it,
                    ms = now,
                    file = null,
                    inst = meInst,
                )
            }.toList()
    }

    val fname = "i-${meInst}_vs_ms-${now}.vs.json"

    val file = File(AppDirLayout.curr.work_msg_dir, "_" + fname)
    file.bufferedWriter(Charsets.UTF_8).use { writer ->
        yvms.forEach { msg ->
            val jstr = ktx_json_oneline.encodeToString(msg)
            ATAssert(!jstr.contains("\n")) { "err73380" }
            writer.write(jstr)
            writer.write("\n")
        }
    }
    file.renameToNameDropFirstChars(1)

    f_msg_clear_startjson()

    run {
        /*
        写入文件的时候 删除过期的文件
        删除本节点创建的3个小时之前的数据
         */
        val lmt = AT3.fepochMS() - ReportAllMsg_文件保留时间.inWholeMilliseconds
        AppDirLayout.curr.work_msg_dir.listFilesAsList()
            .asSequence()
            .filter {
                it.name.endsWith(ExtVsJson)
                        && it.name.contains("i-$meInst")
                        && it.lastModified() < lmt
            }
            .forEach {
                it.deleteIgnoreError()
            }
    }


}

fun f_msg_ReportMsg_hasData(yvid: YtbIdJava): Boolean {
    /*
    遍历其他节点的vs-json数据
    找到yvid则提前退出

     */
    val meInst = appCtx.envInstance
    val lmt = AT3.fepochMS() - ReportMsg_数据有效时间.inWholeMilliseconds
    val nodeFileMap: Map<String, File> = run {
        AppDirLayout.curr.work_msg_dir.listFilesAsList()
            .asSequence()
            .filter {
                it.name.endsWith(ExtVsJson)
                        && !it.name.contains("i-$meInst")
                        && it.lastModified() > lmt
            }
            .sortedBy { it.lastModified() }
            .map {
                val m = parse_map_from_dirlike_name(
                    it.name.asFilenameDropLastNExts(2)
                )
                val inst = m["i"]!!
                Pair(inst, it)
            }.toMap()
    }

    var found = false
    LA@ for (vsfile in nodeFileMap.values) {
        vsfile.useLines { lns ->
            LB@ for (ln in lns) {
                if (ln.trimToNull() == null) {
                    continue
                }
                val mobj = ktx_json_oneline.decodeFromString<YtdVideoMsg>(ln)
                assert(mobj.inst != meInst) { "err84349" }
                when {
                    mobj.yid == yvid.id -> {
                        found = true
                        break@LA
                    }

                    else -> {
                        AT3.do_nothing()
                    }
                }
            }
        }
    }
    return found
}

fun f_msg_check_other(yvid: YtbIdJava): String? {
    /*
    如果没有被其他节点下载 则返回null
    否则返回提示信息
    on-start
         还有其他节点的yvid数据

    start.json
    来自其他节点
    包含md5-hex字符串
    mtime在24小时内
        那么 就返回提示 已经在其他节点下载

     */
    when {
        f_msg_StartMsg_hasData(yvid) -> return "$yvid yvid has been downloaded by other instance"
        f_msg_ReportMsg_hasData(yvid) -> return "$yvid yvid in other instance"
        else -> return null
    }


}


fun f_msg_StartMsg_others_seq(): Sequence<File> {
    val meInst = appCtx.envInstance
    val lmt = AT3.fepochMS() - StartMsg_数据有效时间.inWholeMilliseconds
    return AppDirLayout.curr.work_msg_dir.listFilesAsList()
        .asSequence()
        .filter {
            //来自其他节点的start
            val fname = it.name
            fname.endsWith(ExtStartJson)
                    && !fname.startsWith("i-$meInst")
                    && it.lastModified() > lmt
        }
}


fun f_msg_StartMsg_hasData(yvid: YtbIdJava): Boolean {
    val seq = f_msg_StartMsg_others_seq()
        .filter {
            val fname = it.name
            fname.contains("[${yvid.id}]")
        }
    return seq.count() > 0
}

//fun File.renameToNameDropLastChars(n: Int = 1): File {
//    val file = this
//    val nfile = File(file.parentFile, file.name.dropLast(n))
//    file.renameTo(nfile)
//    return nfile
//}

fun File.renameToNameDropFirstChars(n: Int = 1): File {
    /*
    如果file不存在 则仅仅是生成文件名。
    如果file存在，还会mv文件内容。
     */
    val file = this
    val newFile = File(file.parentFile, file.name.drop(n))
    if (file.exists()) {
        file.renameTo(newFile)
    }
    return newFile
//    Files.move(file.toPath(), nfile.toPath())
}