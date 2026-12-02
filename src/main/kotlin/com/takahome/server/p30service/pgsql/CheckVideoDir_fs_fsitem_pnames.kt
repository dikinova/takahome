package com.takahome.server.p30service.pgsql

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.NN
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.ccommon.etc.StringResult
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.ytbtool.parse_dir_parts_from_dir_name
import com.dkn.jvm.ytbtool.toYtbIdSimple
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.takahome.server.jcommon.TakaServerLogEvent
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p33download.msg.renameToNameDropFirstChars
import com.takahome.server.p33download.ytdlp.video.checkVideoErrInfos
import com.takahome.server.p33download.ytdlp.video.check_video_dir
import generated.jooq.tables.pojos.VYtbidPname
import generated.jooq.tables.references.V_YTBID_PNAME
import java.io.File
import kotlin.time.Duration.Companion.milliseconds

fun CheckVideoDir_fs_fsitem_pnames() {
    /*
    数据来自fsitem view_pname
    找到所有不符合的pname
    将结果保存到文件之中。
    /ytb_videodata/tmp/check_result.txt

    也方便后续处理

     */
    val dirs: List<File>

    val repo = PgSqlRepoIfc.curr

    val start = AtSys_now_ms
    val startstr = AT3.dt_datetime_str_logger()

    dirs = run {
        val dirlist = repo.curr_dsl().selectFrom(V_YTBID_PNAME)
            .fetchInto(VYtbidPname::class.java)
        dirlist.map {
            "${it.pppath}/${it.pname}".toFile()
        }
    }

    val rsErrs = dirs.asSequence()
        .mapNotNull { dir ->
            val dirparts = parse_dir_parts_from_dir_name(dir.name).NN("err95742")
            val r = check_video_dir(
                dir,
                yvid = dirparts.ytbid_encoded!!.toYtbIdSimple().yvid,
                dirok = dirparts.ok_really
            )
            when (r) {
                is StringResult.Ok -> {
                    null
                }

                is StringResult.Err -> {
                    Pair(dir, "${r.message}")
                }
            }
        }
        .sortedBy { it.second }
        .toList()

    val end = AtSys_now_ms
    val endstr = AT3.dt_datetime_str_logger()

    val VER = "V1"
    val tfname = "check_pnames_${VER}_${AtSys_now_ms.mod(5)}.txt"
    val tfile = File(appDirLayout.app_index_data_dir, "check_video/$tfname")
    tfile.parentFile.makedirsIfNotExist()

    //进入全局统计数据
    AT2.record_reset(
        key = "${TakaServerLogEvent.v2269_CheckVideoDir}_ErrDirCnt",
        v = rsErrs.size,
        msg = AT3.dt_datetime_str_logger()
    )

    tfile.bufferedWriter().use { writer ->

        writer.appendLine(
            "#step19928 " +
                    "err-cnt:${rsErrs.size} " +
                    "allok:${rsErrs.size == 0} " +
                    "dur:${(end - start).milliseconds} " +
                    "start: ${startstr} end:$endstr " +
                    "\n\n"
        )

        rsErrs.forEach {
            writer.appendLine("${it.second}, ${it.first}")
        }

        writer.write("\n".repeat(3))

        rsErrs.forEach {
            writer.appendLine("${it.first}")
        }

        writer.write("\n".repeat(3))

        writer.write(checkVideoErrInfos)


    }


    fcheck_fnames()


}


private fun fcheck_fnames() {
    /*
    扫描save repo目录
    寻找文件名称不对的情况
    保存到
     */
    val VER = "v2"
    val tfname = "_" + "check_names_${VER}_${AtSys_now_ms.mod(5)}.txt"
    val tfile = File(appDirLayout.app_index_data_dir, "check_video/$tfname")
    tfile.parentFile.makedirsIfNotExist()
    tfile.deleteIgnoreError()
    tfile.renameToNameDropFirstChars().deleteIgnoreError()

    val dirs = arrayOf(appDirLayout.work_save_dir, appDirLayout.app_repo_base)


    tfile.bufferedWriter().use { writer ->

        writer.appendLine("start run\n\n")

        fun fcmd(file: File): String? {
            val nname = file.name.to_normalized_filename_v2026()
            if (nname != file.name) {
                val nfile = File(file.parentFile, nname)
                when {
                    nfile.exists() && file.isDirectory -> {
                        ATAssert(false) { "err28412 $nfile" }

                    }

                    else -> {}
                }

                val rmstr = if (nfile.exists()) """ rm -f "${nfile.absolutePath}" """.trim() else ""

                val cmd = """
                    $rmstr
                    mv "${file.absolutePath}" "${nfile.absolutePath}"
                    """.trimIndent().trim()
                return cmd
            } else {
                return null
            }
        }

        /*
        首先修改文件名称 再后面修改目录名称。可以在一个脚本中运行。
         */

        filesSeqSimple202609(*dirs)
            .forEach { (file, sfi) ->
                fcmd(file)?.let { writer.appendLine(it) }
            }

        filesSeqSimple202609(*dirs)
            .map { (file, sfi) ->
                file.parentFile
            }
            .distinctBy { it.name }
            .forEach { dir ->
                fcmd(dir)?.let { writer.appendLine(it) }
            }
    }

    tfile.renameToNameDropFirstChars()
}