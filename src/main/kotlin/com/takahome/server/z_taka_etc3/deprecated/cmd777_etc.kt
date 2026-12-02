package com.takahome.server.z_taka_etc3.deprecated

//import org.example.project.etc.old.log
//import org.example.project.p30entity.ytb.YtbRepoUtil.Companion.parse_mp4_yvid
import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONWriter
import com.dkn.common.acommon.ytb.to_yid_encoded
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.log_warnold
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.ytbtool.*
import com.dkn.jvm.ytbtool.YtbInfoJsonJava.Companion.to_video_ytbdownload_infojson_file
import com.dkn.jvm.ytbtool.YtbRepoUtil.Companion.f_filename_title格式整理
import com.dkn.jvm.ytbtool.YtbRepoUtil.Companion.f_filename_长度限制计算
import com.dkn.z_taka_etc1.p42etc.YtbRepoBag
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import org.apache.commons.io.FileUtils
import java.io.File


fun f_tmp_list目录下创建metajson(cfg: ConfigUnknownCIfc, core: YtbRepoBag) = core.apply {

    cc目录DP.asSequence().forEach { dit ->
        val currdir = dit.file
        val metajson = File(currdir, dit.ip!!.toYtbIdJava().to_ytbrepo_fname_MetaInfoJson())
        if (metajson.exists().not()) {
            val mp4files = currdir.listFiles()
                .filter { it.isFile && it.extension == ext_mp4 }
                .sortedBy { it.path }
            val pmj = YtbMetaJson(
                yvid = null,
                ypid = dit.ip,
                name = null,
                files = mp4files.map {
                    val pr = parse_mp4_fname_yvid(it.name)
                    assert(pr != null)

                    YtbMetaJsonFileInfo(
                        name = it.name,
                        yvid = pr!!.yvid,
                        mtime = it.lastModified().toString(),
                        length = it.length(),
                    )
                },
                has_playlist_idx = false,
            )

            val jsonstr = JSON.toJSONString(
                pmj,
                JSONWriter.Feature.PrettyFormat
            )
//                return@forEach
            logOLD.debug("write json file start $metajson")
            metajson.writeText(jsonstr)
        }


    }
}


fun f_video目录必要时创建metajson(cfg: ConfigUnknownCIfc, sdir: YtbRepoDItem): Boolean = run {
    val dit = sdir
//    cc目录DP.asSequence().forEach { dit ->
    val currdir = dit.file
    val metajson = File(currdir, dit.yid!!.toYtbIdJava().to_ytbrepo_fname_MetaInfoJson())
    if (metajson.exists()) {
        return@run false
    }

    val mp4files = currdir.listFiles().asSequence()
        .filter { it.isFile && it.extension == ext_mp4 }
        .sortedBy { it.path }
        .toList()

    var ytbinfojsons: List<YtbInfoJsonJava>
    run {
        /*
        找到至少一个mp4文件对应的的 info.json

        选取读取其中一个的数据

         */
        ytbinfojsons = mp4files.asSequence()
            .sortedBy { it.lastModified() }
            .map { mfile ->
                val infojsonfile = mfile.to_video_ytbdownload_infojson_file()
                if (infojsonfile.exists().not()) {
                    log_warnold("warn32465 no info.json file $mfile")
                    return@map null
                }
                val pij = YtbInfoJsonJava.parse_from_ytb_infojson_file(infojsonfile)
//                val txt = infojsonfile.readText()
//                val pij = JSON.parseObject(txt, YtbInfoJson::class.java)
                pij
            }
            .filterNotNull()
            .toList()
    }

    val ytbinfojson = ytbinfojsons.lastOrNull()


    val pmj = YtbMetaJson(
        yvid = dit.yid!!,
        ypid = null,
        name = ytbinfojson?.title,
        has_playlist_idx = null,
        ytb_info_json = ytbinfojson
    )

    val jsonstr = JSON.toJSONString(
        pmj,
        JSONWriter.Feature.PrettyFormat
    )
    logOLD.debug("step31874 write json file start $metajson")
    metajson.writeText(jsonstr)

    return@run true
}


fun f_tmp_L将v和p的路径标准化(cfg: ConfigUnknownCIfc, core: YtbRepoBag) = core.apply {

    /*
    创建 video目录
     */

    run {
        /*
        哪些是yvid集合 已经有独立目录的？ VA - VF
    从DV目录找到所有yvid=VF
    但是 没有mp4文件 则创建目录没有意义？ 从VV2取交集
        如此可以从mp4文件中获取信息
         */

        val mp4files = cc文件FP.asSequence().filter { it.ext == ext_mp4 && it.iv != null }
            .groupBy({ it.iv!! }, { it })

        val allvv = (id视频VA - id视频VF) intersect mp4files.keys


        val allfs = cc文件FP.asSequence()
            .filter { it.iv != null }
            .groupBy({ Pair(it.file.parentFile, it.iv!!) }, { it })

        allvv.asSequence().forEach { yvid ->

            val mp4fs = mp4files[yvid]!!
            val mp4_main = mp4fs.sortedBy { it.sfi.mtime }.last()
            val mp4_pdir = mp4_main.file.parentFile
            val pdir_m = DirNameParts.parse_dir_name(mp4_pdir.name)!!

            val fs_all = mp4fs.map { mp4 ->
                val cfs: List<YtbRepoDItem> = allfs[Pair(mp4.file.parentFile, mp4.iv)]!!
                cfs
            }.flatten()
            val fs_distinct = fs_all.distinctBy { it.file.name }.toSet()

            val daypart = pdir_m.ct.take("2024-02".length)
            val t_pdir = File(cfg.repo_dir, "tmp/$daypart").also { it.mkdirs() }

            pdir_m.tt = ""
            val title = run {
                val fname = mp4_main.file.name

                val mrp = parse_mp4_fname_yvid(fname)
                assert(mrp != null)
                val title = mrp!!.title
                val basestr = pdir_m.to_filename_a()
                val var_part = f_filename_title格式整理(title)
                val fname2 = f_filename_长度限制计算(base_part = basestr, var_part = var_part)
                fname2
            }

            pdir_m.tt = title
            pdir_m.ytbid_encoded = yvid.to_yid_encoded()
            pdir_m.ytbip_encoded = null
            val tdirname = pdir_m.to_filename_a()
            val tdir = File(t_pdir, tdirname)//??

//                val ttt = reg_yvid_original_bracket_a.pattern

            run {
//                    assert()

            }

            /*
            不知道将mp4文件迁移到独立目录之后 列表如何播放。
            或者应该创建多个 m3u8 文件。分别指向各个视频文件，如此方便播放。
             */

//                logmsg()
            return@forEach

            fs_distinct.forEach { srcf ->
                FileUtils.moveFileToDirectory(srcf.file, tdir, true)
            }
            fs_all.forEach {
                it.file.deleteIgnoreError()
            }


        }


    }


}






