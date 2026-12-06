package com.takahome.server.z_taka_etc3.deprecated

import com.dkn.common.acommon.EStartLevel
import com.dkn.common.acommon.MyReloadException
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.f_update_file
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.log2_trace
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.z_taka_etc1.p42etc.YtbRepoBag
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import java.io.File
import java.util.concurrent.atomic.AtomicInteger


fun f_维护基本目录(cfg: ConfigUnknownCIfc, core: YtbRepoBag) {
    val cr = CmdRunnerIfc.defaultCmdRunner
    val fsmap = core.cc文件FA.groupBy({ it.file.parentFile }, { it })

    L维护所有mp4文件@ run {
        //        return@run
        /*
        每个mp4文件都有对应的几个文件
            xxxx.md5
            xxxx.fpg.json
         */
        log2_debug("step6650")
        if (cfg.dev_ytbrepo_check_mp4files.not()) {
            return@run
        }
        val cnt = AtomicInteger(0)
        core.cc文件FAmp4.forEach { cit ->
            val pdir = cit.file.parentFile!!
            val path = cit.file.absolutePath
            val basename = cit.file.name.dropLast(4)
            val md5file = File(pdir, "${basename}.md5")
            val fpgjson = File(pdir, "${basename}.fpg.json")

            f_update_file(md5file) { ctt ->
                if (ctt != null) return@f_update_file null
                cnt.getAndIncrement()
                val cmd = """  md5sum -b "$path"  """.trim()
                val pr = cr.run_process_b(cmd)
                //                去掉文件名称部分
                val md5 = pr.stdout.split(" ")[0]
                "$md5 ${cit.file.name}"
            }

            val _fnamestr = """ "filename"  """.trim()
            f_update_file(fpgjson) { ctt ->
                if (ctt != null) return@f_update_file null
                cnt.getAndIncrement()
                val cmd =
                    """  
                    ffprobe -i "$path" -v error -show_streams -print_format json -show_format  """.trim()
                val pr = cr.run_process_b(cmd)
                val rs = pr.stdout
                rs.lines().filter { _fnamestr !in it }.joinToString("\n")
            }
        }

        if (cnt.get() > 0) {
            throw MyReloadException("step7721")
        }
    }

    L维护列表主目录@ run {
        /*
        将 plists目录 mv到新的目录
         */
        log2_debug("step6693")
        val dirs: List<YtbRepoDItem> =
            core.cc目录DP // listOf<DItem>()
                .take(Int.MAX_VALUE)
        dirs.forEach { sdir ->
            assert(sdir.file.isDirectory)
            log2_trace("step557 ${sdir.file}")
            val ndir = sdir.yid!!.to_ylist_dir(cfg)
            //            将当前目录移动过去
            if (true && sdir.file != ndir) {
                log2_trace("move dir ${sdir.file} to $ndir")
                //                这个 java move实际上是拷贝 再删除 所以效率很低！！
                ndir.mkdirs()
                val cmd = """ cd "${sdir.file}" && mv ./* "$ndir" """
                cr.run_process_b(cmd, timeoutMillis = 1000 * 60 * 3)
                sdir.file.deleteIgnoreError()
            }

            val fls = ndir.listFiles()
            if (false) {
                assert(
                    fls.count {
                        it.name.endsWith(".info.json") && it.name.contains(sdir.yid!!)
                    } == 2
                ) { "err770 ${fls.map { it.name }}" }
            }
            //            将目录下的所有mp4 以及相关文件移动到标准目录
            fsmap[sdir.file]!!
                .filter { it.file.name.endsWith(".mp4") }
                .forEach { mp4file ->
                    val sfiles =
                        fsmap[sdir.file]!!
                            .filter { it.file.name.contains("[${mp4file.yid!!}]") }

                    val ndir = mp4file.yid!!.to_yvideo_dir(cfg)
                    ndir.mkdirs()

                    val nfiles = ndir.listFiles().map { it.name }.toSet()

                    sfiles.filter { it.file.name !in nfiles }.forEach { sfile ->
                        val cmd = """  mv "${sfile.file}"  "$ndir" """
                        cr.run_process_b(cmd)
                    }

                    sfiles.forEach { it.file.deleteIgnoreError() }
                }
        }
    }

    L维护视频主目录@ run {
        /*
        将 videos 目录 mv到新的目录
         */
        log2_debug("step7743")
        val dirs: List<YtbRepoDItem> =
            core.cc目录DV // listOf<DItem>()
                .take(Int.MAX_VALUE)
        dirs.forEach { sdir: YtbRepoDItem ->
            f_video维护视频主目录(cfg = cfg, sdir)
        }
    }


}


fun f_video维护视频主目录(cfg: ConfigUnknownCIfc, sdir: YtbRepoDItem) {
    assert(sdir.file.isDirectory)
    val cr = CmdRunnerIfc.defaultCmdRunner
    log2_trace("step7716 ${sdir.file}")
    val ndir = sdir.yid!!.to_yvideo_dir(cfg)

    //            将当前目录移动过去
    val need移动目录 = cfg.run_level >= EStartLevel.level250_slow && sdir.file != ndir
    if (need移动目录) {
        log2_trace("move dir ${sdir.file} to $ndir")
        // 这个 java move实际上是拷贝 再删除 所以效率很低！！?? 其实是没问题的 需要tdir本身不存在
        ndir.mkdirs()
        val cmd = """ cd "${sdir.file}" && mv ./* "$ndir" """
        cr.run_process_b(cmd, timeoutMillis = 1000 * 60 * 3)
        sdir.file.deleteIgnoreError()
    }

//    val metainfojson = File(sdir.file, sdir.yid!!.toYtbid().to_ytbrepo_fname_MetaInfoJson())
//    val need创建metajson文件 = metainfojson.exists().not()
    if (cfg.run_level >= EStartLevel.level250_slow) {
        f_video目录必要时创建metajson(cfg = cfg, sdir = sdir)
    }


}
