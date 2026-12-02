package com.takahome.server.z_taka_etc3.deprecated

//import org.example.project.etc.old.log
import com.dkn.common.acommon.assureNoDoubleQuote
import com.dkn.common.acommon.toLinkedHashSet
import com.dkn.common.acommon.ytb.to_yid_encoded
import com.dkn.dkmp.ytb.ext_jpg
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.dkmp.ytb.ext_webp
import com.dkn.jvm.bcommon.*
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.file.f_my_cleandir
import com.dkn.jvm.bcommon.file.name_match_exts
import com.dkn.jvm.bcommon.old.logOLD
import com.dkn.jvm.ccommon.etc.f_linux_7zcmd
import com.dkn.jvm.ccommon.etc.f_maybe_仅仅touch文件
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.dkn.jvm.ytbtool.YtbRepoDItem
import com.dkn.z_taka_etc1.p42etc.YtbRepoBag
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import org.apache.commons.io.FileUtils
import java.io.File
import java.nio.file.Files


interface ICmdUpdatelib {

    val handle_pics处理图片 get() = true

    val pics_lmt图片保留个数 get() = 1
}

fun f_cmd300_L更新原始资料库(cfg: ConfigUnknownCIfc, core: YtbRepoBag, cmdcfg: ICmdUpdatelib) {
    /*
独立video目录
列表目录
同一个父目录之下，同一个iv的文件，文件名排除集合a之外，
拷贝到tmp目录
生成7z打包
拷贝到原始目录
     */

//        如果完全重建都没有任何问题 则删除 webp jpg
//                cd some/dir && rm -f ./*.webp ./*.jpg

    val cc文件FJ: LinkedHashSet<YtbRepoDItem> = core.cc文件FA.asSequence()
        .filter { it.iv != null }
        .toLinkedHashSet()

    val ext_exd = listOf("7z", "zip", "mp4")

    val cc文件FJS: LinkedHashSet<YtbRepoDItem> = cc文件FJ.asSequence()
        .filter { it.ext !in ext_exd }
        .toLinkedHashSet()

    val ig_tmpb = cc文件FJS.groupBy({ Pair(it.file.parentFile!!, it.iv!!) }, { it })

    assert(ig_tmpb.size >= core.id视频VA.size)
    val cr = object : CmdRunnerIfc {}


    Tmp将视频下的部分文件重命名@ core.apply {
//        return@apply

        cc目录DV.asSequence()
            .forEach { dv ->
                val mp4files = cc文件FMP[dv.file]
                    ?.filter { it.file.name_match_exts(ext_mp4) }
                    ?: emptyList()
                mp4files.forEach { mfile ->
                    run {
                        val sf = File(dv.file, mfile.file.name + ".md5")
                        val tf = File(dv.file, mfile.file.name.dropLast(4) + ".md5")
                        val cmd = """ mv "${sf}"  "${tf}" """
                        cr.run_process_b(cmd)
                    }

                    run {
                        val sf = File(dv.file, mfile.file.name + ".fpg.json")
                        val tf = File(dv.file, mfile.file.name.dropLast(4) + ".fpg.json")
                        val cmd = """ mv "${sf}"  "${tf}" """
                        cr.run_process_b(cmd)
                    }

                }
            }
    }


    L将tmp目录图片移动@ run {
        return@run
        core.apply {
            cc目录DA.asSequence()
                .forEach { di ->
                    val currdir = di.file
                    val cr = object : CmdRunnerIfc {}
                    val dir = currdir.absolutePath.assureNoDoubleQuote()
                    //将 _tmp_ 目录中的 jpg webp 都move过来
                    val cmd = """ cd "$dir" && mv _tmp_/*.jpg ./  """
                    val cmd2 = """ cd "$dir" && mv _tmp_/*.webp ./  """
                    runCatching {
                        cr.run_process_b(cmd)
                        cr.run_process_b(cmd2)
                    }
                }

        }


    }

//    return

    L遍历潜在dir_iv二元组@ ig_tmpb.keys.forEach { kpair ->
        return@forEach
        val pf = kpair.first
        val iv = kpair.second

        val items = ig_tmpb[kpair]!!

        cfg.workdir_subdir_tmp.mkdir()
        val tmpdir = cfg.workdir_subdir_tmp
        f_my_cleandir(tmpdir)

        val fs_some_files = items
        assert(fs_some_files.isNotEmpty())
        val currdir = fs_some_files.first().file.parentFile!!

        val z7tdir = pf
        val z7fname = cfg.s_name_meta7z(iv)

        val z7_targetfile = File(z7tdir, z7fname)

        L创建meta7z文件@ when {
            !cfg.tmp允许覆盖存在的meta7z文件 && z7_targetfile.exists() && z7_targetfile.length() > 0 -> {
                log2_debug("jump 7z file $z7_targetfile")
            }

            else -> {
                items.forEach {
                    FileUtils.copyFileToDirectory(it.file, tmpdir)
                }
                if (items.isNotEmpty()) {
                    Thread.sleep(cfg.ts_wait_a_300ms)

                    f_wait_simple_a(
                        wait_max = 5000,
                        wait_ms = cfg.ts_wait_a_300ms,
                        assure_ok_msg = "err496"
                    ) { tmpdir.listFiles().size >= fs_some_files.size }


                    assert(
                        Files.list(tmpdir.toPath()).count() > 0
                    ) { "err491 ${iv}" }
                    //build 7z
                    run_cmd_a_exec(f_linux_7zcmd(cfg, iv))
                    //copy 7z
                    val z7file = File(tmpdir, z7fname)
                    val r1 = f_wait_simple_a(
                        wait_max = 5000,
                        wait_ms = cfg.ts_wait_a_300ms
                    ) { z7file.exists() }
                    assert(r1) { "err496 $z7file ${iv}" }
                    if (true) {
                        z7_targetfile.delete()
                        Thread.sleep(cfg.ts_wait_a_300ms)
                    }
                    f_maybe_仅仅touch文件(cfg, z7file, z7_targetfile)
                    log2_debug("copy 7z file. bytes:${z7file.length()} files:${items.size} target:$z7_targetfile")
                    z7file.delete()
                    val r2 = f_wait_simple_a(
                        wait_max = 5000,
                        wait_ms = cfg.ts_wait_a_300ms
                    ) { z7file.exists().not() }
                    assert(r2) { "err509 file $z7file ${iv}" }
                }
            }
        }

//        if (cfg.tmp覆盖存在的meta7z文件.not() && z7_targetfile.exists() && z7_targetfile.length() > 0) {
//            log_debug("jump 7z file $z7_targetfile")
////            return@forEach
//        } else {
//
//
//        }

        //remove pig
        L删除多余图片@ if (cmdcfg.handle_pics处理图片) {
            val ltmpdir = File(currdir, "_tmp_").also { it.mkdir() }

            assert(cmdcfg.pics_lmt图片保留个数 >= 1)
            val n = cmdcfg.pics_lmt图片保留个数
            val jpgs = fs_some_files.filter { it.ext == ext_jpg }.sortedBy { it.sfi.length }.drop(n)
                .dropLast(n)
            val webps =
                fs_some_files.filter { it.ext == ext_webp }.sortedBy { it.sfi.length }.drop(n)
                    .dropLast(n)
            val pics = (jpgs + webps)

            pics.forEach { picf ->
//                return@forEach
                dk_ignore_exception {
                    return@dk_ignore_exception
                    logOLD.debug("move file ${picf.file}")
                    FileUtils.moveFileToDirectory(picf.file, ltmpdir, false)
                }

                if (false) {
                    picf.file.deleteIgnoreError()
                }
            }


        }


    }

    do_nothing()

}


fun String.to_yvideo_dir(cfg: ConfigUnknownCIfc): File {
    val yid = this
    val pta = yid!!.toMd5HexStringLower().take(3)
    val ptb = yid!!.to_yid_encoded()
    val ndir = File("${cfg.repo_dir}/videos", "$pta/ct-20_ytbid-$ptb")
    return ndir
}

fun String.to_ylist_dir(cfg: ConfigUnknownCIfc): File {
    val yid = this
    val pta = yid!!.toMd5HexStringLower().take(3)
    val ptb = yid!!.to_yid_encoded()
    val ndir = File("${cfg.repo_dir}/plists", "$pta/ct-20_ytbip-$ptb")
    return ndir
}