package com.takahome.server.p35parser.links

import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.takahome.server.p33download.user_data.bookmark.YvidTagMap
import com.takahome.server.p35parser.*
import com.takahome.server.p35parser.meili.app_meili_search_service

class GenLinksStarsTags(val yvid_tag_map: YvidTagMap) : IGenSoftLinks {
    val yvStars5: Set<String> = _f_star(5)
    val yvStars4: Set<String> = _f_star(4)
    val yvStars3: Set<String> = _f_star(3)
    val yvStars5_todo: Set<String> = _f_star_todo(5)
    val yvStars4_todo: Set<String> = _f_star_todo(4)
    val yvStars3_todo: Set<String> = _f_star_todo(3)

//    val yvid_tag_map = f_parse_ffbk_tags_map()

    override fun handleEle(para: GenEle): GenResult {
        if (para.index == 0) {
            log_parser_b.log(
                "step47852 " +
                        "yvstars5:${yvStars5.size} " +
                        "yvstars4:${yvStars4.size} " +
                        "yvstars3:${yvStars3.size} " +
                        "yvstarts5_todo:${yvStars5_todo.size} " +
                        "yvstars4_todo:${yvStars4_todo.size} "
            )
        }

        val udate = para.yij.upload_date!!
        val yvid = para.yij.id

        val star = when {
            yvid in yvStars5 -> 5
            yvid in yvStars4 -> 4
            yvid in yvStars3 -> 3
            else -> null
        }

        val starlink = when {
            star != null -> {
                val nddir = "${para.links_dir}/Stars/Star-$star"
                SoftLinkPojo(
                    target = para.targetMp4FilePath,// para.ymj.tmpSFIJ_N.file.absolutePath,
                    linkName = para.nnameWithIdPrefix,
                    linkParent = nddir,
                    addParent = true,
                )
            }

            else -> {
                null
            }
        }

        val star_todo = when {
            yvid in yvStars5_todo -> "5-todo"
            yvid in yvStars4_todo -> "4-todo"
            yvid in yvStars3_todo -> "3-todo"
            else -> null
        }


        val star_todolink = when {
            star_todo != null -> {
                val nddir = "${para.links_dir}/Stars/Star-$star_todo"
                SoftLinkPojo(
                    target = para.targetMp4FilePath,// para.ymj.tmpSFIJ_N.file.absolutePath,
                    linkName = para.nnameWithIdPrefix,
                    linkParent = nddir,
                    addParent = true,
                )
            }

            else -> {
                null
            }
        }

        /*
        tag 生成
        todo tag可能存在无法写入目录名称的字符 需要规范化。

         */
        val tags: Set<String> = yvid_tag_map[para.yij.id!!.toYtbIdJava()] ?: emptySet()
        val taglks = tags.map { tag ->
            val tag = tag.to_normalized_filename_v2026()
            val nddir = "${para.links_dir}/Tags/$tag"
            SoftLinkPojo(
                target = para.targetMp4FilePath,// para.ymj.tmpSFIJ_N.file.absolutePath,
                linkName = para.nnameWithIdPrefix,
                linkParent = nddir,
                addParent = true,
            )
        }


        val gr = GenResult(
            listOf(
                starlink,
                star_todolink,
            ) + taglks
        )

        return gr
    }
}


private fun _f_star(star: Int): Set<String> {
    val ss = app_meili_search_service
    return ss.seqStars(star)
        .map { yvdoc ->
            yvdoc.id
        }
        .toSet()
}

private fun _f_star_todo(star: Int): Set<String> {
    val ss = app_meili_search_service
    return ss.seqStars(star)
        .mapNotNull { yvdoc ->
            if (yvdoc.tags
                    .map { it.lowercase() }
                    .contains("todo")
            ) yvdoc.id else null
        }
        .toSet()
}