package com.takahome.server.p35parser.links

import com.dkn.jvm.bcommon.assure_dir_exists
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.takahome.server.p33download.user_data.parser.parse_CListMD_file
import com.takahome.server.p35parser.*
import java.io.File

fun f_build_from_DirChannel(cdir: File): SeqDirEleLine {
    /*
    遍历目录和 clist-md文件 获得所有频道信息
     */
    val clistf = cdir.assure_dir_exists()
        .listSequence_WalkAllFilesAndDirs()
        .filter { it.isFile && it.name.endsWith("clist.md") }
        .flatMap { file ->
            val chanmap = parse_CListMD_file(file)
            val dirs: List<DirEle> = f_relative_files(
                file.parentFile,
                cdir
            )
                .map { f -> DirEle(id = f.absolutePath, name = f.name) }
                .toList()

            chanmap.values.asSequence().map { chan_info ->
                (dirs + listOf(
                    DirEle(
                        id = chan_info.id,
                        name = chan_info.title
                    )
                ))
            }
        }

    return clistf
}


class GenLinks分类频道V1(data: SeqDirEleLine) : IGenSoftLinks {

    val dagPacker: ISimpleDAGPacker = f_gen_DAG(data)

    val dirName = "A_频道分类"

    init {
    }

    /*
    将ctitle存储在这个map中 目的是将同一个chan-id的title值进行统一，建立值的唯一性。
    因为原始数据中存在相同id但是title不同的情况。
     */
    val chan_title_m = mutableMapOf<String, String>()

    override fun handleEle(para: GenEle): GenResult {
        val udate = para.yij.upload_date!!
        val links_dir = para.links_dir
        val yij = para.yij

        val chan = dagPacker.getDir(para.chan_id)

        val ctitle = chan_title_m.getOrPut(para.chan_id) { para.chan_title }
        val chan_dname = "${ctitle}_${para.chan_id}"

        when {
            chan == null -> {
                val ddir = "$links_dir/$dirName/${ZETC_Others}/$chan_dname"
                val gr = GenResult(
                    slinks = listOf(
                        SoftLinkPojo(
                            target = para.targetMp4FilePath,// para.ymj.tmpSFIJ_N.file.absolutePath,
                            linkName = para.nnameWithIdPrefix,// "$chan_dir/${para.nname}",
                            linkParent = ddir,
                            addParent = true,
                        ),
                    )
                )


                return gr
            }

            else -> {
                val cpaths = dagPacker.getDirPath(chan)

                val lks = cpaths.map { cpath ->
                    val cpathstr = cpath.dropLast(1).map { it.name }.joinToString("/")
                    val ddir = "$links_dir/$dirName/$cpathstr/$chan_dname"
                    SoftLinkPojo(
                        target = para.targetMp4FilePath,// para.ymj.tmpSFIJ_N.file.absolutePath,
                        linkName = para.nnameWithIdPrefix,
                        linkParent = ddir,
                        addParent = true,
                    )
                }

                val gr = GenResult(
                    slinks = lks,
                )

                return gr
            }
        }


    }

    companion object {
        val ZETC_Others = "Z_ETC_Others"
    }
}