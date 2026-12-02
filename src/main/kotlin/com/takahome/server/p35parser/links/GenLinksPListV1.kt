package com.takahome.server.p35parser.links

import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.dkmp.ytb.pojo.PListMeta
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.assure_dir_exists
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.dkn.jvm.dcommon.AT2
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p30service.etc.app_plist_dir
import com.takahome.server.p33download.PListLine
import com.takahome.server.p33download.user_data.parser.parse_PListMD_file
import com.takahome.server.p35parser.*
import com.takahome.server.p35parser.links.GenLinks分类频道V1.Companion.ZETC_Others
import java.io.File


typealias YvID = String
typealias YpID = String


/*

 */
fun f_build_from_DirPList(cdir: File): SeqDirEleLine {
    /*
    遍历目录和 clist-md文件 获得所有频道信息
    user-dir/zetc/cat_list_a
     */
    val fseq = if (!cdir.exists()) {
        appLogger.warn("warn74216 dir not exists ${cdir.absolutePath}")
        emptySequence<File>()
    } else {
        cdir.assure_dir_exists().listSequence_WalkAllFilesAndDirs()
    }

    val clistf = fseq
        .filter { it.isFile && it.name.endsWith("plist.md") }
        .flatMap { file ->
            val chanmap: List<PListLine> = parse_PListMD_file(file)
            val dirs = f_relative_files(file.parentFile, cdir)
                .map { f -> DirEle(id = f.absolutePath, name = f.name) }
                .toList()

            chanmap.asSequence().map { ypid ->
                (dirs + listOf(
                    DirEle(
                        id = ypid.ypid,
                        name = "${ypid.ypid}-name28149"
                    )
                ))
            }
        }

    return clistf
}

fun list_allPListMeta(): Sequence<PListMeta> {
    return app_plist_dir.assure_dir_exists()
        .listSequence_WalkAllFilesAndDirs()
        .filter { it.isFile && it.name.endsWith("json") }
        .map { ktx_json_oneline.decodeFromString(PListMeta.serializer(), it.readText()) }
        .onEach { plm ->
            plm.videos.firstOrNull()?.let {
                plm.title = it.outputToYtbVideoInfo().playlist_title ?: ""// ?: "unknown-title"
                if (plm.title.isEmpty()) {
                    AT2.recordCnt("Warn78547")
                }
            }
        }
}

fun f_build_GenLinks分类列表1(): GenLinks分类列表V1 {

    return GenLinks分类列表V1(
        data = f_build_from_DirPList(
            cdir = AppDirLayout.curr.list_user_dir_last()
                .let { File(it, "zetc/cat_list_a") }),
        lkname = "B_列表分类",
        listmetas = list_allPListMeta(),
    )
}


class GenLinks分类列表V1(data: SeqDirEleLine, val lkname: String, listmetas: Sequence<PListMeta>) :
    IGenSoftLinks {
    /*
    要求 叶子节点的 id=plist-id

     */
    val dagPacker: ISimpleDAGPacker = f_gen_DAG(data)
    val listMap: Map<YpID, PListMeta> = listmetas.associateBy { it.id }

    val vMap: Map<YvID, List<YpID>> by lazy {
        listMap.values.flatMap { lm -> lm.videos.map { v -> v.id to lm.id } }
            .groupBy({ it.first }, { it.second })
    }

    init {
    }

    override fun handleEle(para: GenEle): GenResult {
        val links_dir = para.links_dir
        val yij = para.yij

        when {

            !vMap.containsKey(yij.id) -> {
                return GenResult.empty
            }

            else -> {
                val lks: List<SoftLinkPojo> = vMap[yij.id]!!
                    .map { listMap[it]!! }
                    .map { pmeta: PListMeta ->
                        val pmdir = dagPacker.getDir(pmeta.id)
                        val dname = "${pmeta.title}[${pmeta.id}]"

                        when {
                            pmdir == null -> {
                                val ddir = "$links_dir/$lkname/${ZETC_Others}/${dname}"
                                SoftLinkPojo(
                                    target = para.targetMp4FilePath,
                                    linkName = para.nnameWithIdPrefix,
                                    linkParent = ddir,
                                    addParent = true,
                                )
                            }

                            else -> {
                                val dpath = dagPacker.getDirPath(pmdir).first()
                                val cpathstr = dpath.dropLast(1).map { it.name }.joinToString("/")
                                val ddir = "$links_dir/$lkname/$cpathstr/${dname}"
                                SoftLinkPojo(
                                    target = para.targetMp4FilePath,
                                    linkName = para.nnameWithIdPrefix,
                                    linkParent = ddir,
                                    addParent = true,
                                )
                            }
                        }
                    }

                val gr = GenResult(
                    slinks = lks,
                )
                return gr
            }
        }
    }

    companion object {
//        val UnknownZETC = "Z_ETC_"
    }
}