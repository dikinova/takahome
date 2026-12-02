package com.takahome.server.p33download.service

import com.dkn.common.acommon.AtSys_now_ms
import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.dk_ignore_exception
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsSequence
import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name
import com.dkn.jvm.ytbtool.toYtbIdSimple
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.appEnvInstance
import com.takahome.server.p30service.pgsql.PgsqlDataBaseService
import com.takahome.server.p30service.pgsql.profileValue
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.jobs.inSeconds
import com.takahome.server.p33download.msg.renameToNameDropFirstChars
import com.takahome.server.p33download.starter.app_timer_scheduler_fast
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes


/*

TKH_TMP_EXCD_DIR=/mnt/s/_DISC_S_/2025etc/prod_v100/etc/yvid-exclude-dir

    这个环境变量如果存在 并且是 非空字符串
    周期扫描目录 周期5分钟。对于_字符开头的文件忽略。读取其他文件。
        读取文件的访问者，也需要周期（5分钟）重新读取文件内容。获得所有的yvid的集合。




    *.json 文件名称 不是_开头
    [^_]+\.txt
    excd_i-inst_xxxxxxx.txt

    app.para.dev_write_exclude_dir:String?
        每隔10分钟 将全部的yvid（无论成功或者失败）的数据 全部写入该目录之中。
        该文件每行是一个单独的yvid字符串。包括下载成功以及失败的yvid。
        首先写入临时文件_tmp.txt 然后对文件进行重命名。
        保留最多n=2个文件存在。旧的文件删除。（不是仅仅只有1个文件，这是防止低概率的数据丢失）

    注意 这个设计并不好。应该是一个开关变量，然后输出的目录应该是固定的。这才符合docker容器的设计思路。
    后来已经完成修改。


 */


fun jobExcdStart() {
    run Dev状态运行dkse的特殊功能@{

        run writeExcdDir@{

            val excd = appPara.dev_para_write_exclude_dir
            if (!excd) {
                return@writeExcdDir
            }
            val outDir = File(appDirLayout.work_etc_dir, CttExcd).makedirsIfNotExist()
            ATAssert(outDir.exists() && outDir.isDirectory) { "err95891 $outDir" }

            val period = profileValue(10.minutes)
            app_timer_scheduler_fast.scheduleWithFixedDelay(
                {
                    dk_ignore_exception(loge = appLogger.atWarn()) {
                        writeExcdDir(outDir)
                    }
                },
                period.inSeconds / 5, period.inSeconds, TimeUnit.SECONDS
            )
        }

        run scanExcdDir@{
            val ekey = "TKH_TMP_EXCD_DIR"
            val readDir = System.getenv(ekey)?.trimToNull()?.toFile() ?: return@scanExcdDir
            jobScanCttExcdDir(readDir)
        }

    }
}



private fun scanExcdDir(dir: File): Set<YtbIdSimple> {

    val yvids = mutableSetOf<YtbIdSimple>()

    val files = dir.listFilesAsSequence()
        .filter { it.name.startsWith(CttExcd) && it.name.endsWith(".txt") }

    files.forEach { file ->
        file.useLines { lns ->
            lns.forEach { ln ->
                yvids.add(ln.toYtbIdSimple())
            }
        }
    }
    return yvids


}


fun jobScanCttExcdDir(dir:File) {

    ATAssert(dir.exists() && dir.isDirectory) { "err82502 $dir" }

    val period = profileValue(5.minutes)
    app_timer_scheduler_fast.scheduleWithFixedDelay(
        {
            dk_ignore_exception(loge = appLogger.atWarn()) {
                appCtx.devTmpExcdYvidSet = scanExcdDir(dir)
            }
        },
        period.inSeconds / 11, period.inSeconds, TimeUnit.SECONDS
    )

}

val CttExcd = "excd"


private fun writeExcdDir(dir: File) {

    val remainN = 3

    run newFile@{
        val tmpfile = File(
            dir,
            "_${CttExcd}_i-${appEnvInstance}_${AtSys_now_ms}.txt"
        )

        tmpfile.bufferedWriter(Charsets.UTF_8).use { w ->
            PgsqlDataBaseService.curr.all_yvids_from_database()
                .forEach { yvid ->
                    ATAssert(yvid.trimToNull() != null) { "err59086" }
                    w.appendLine(yvid)
                }
        }
        tmpfile.renameToNameDropFirstChars()
    }

    run deleteTooManyFiles@{

        val fs = dir.listFilesAsSequence()
            .filter { f ->
                val oka = f.name.startsWith(CttExcd) && f.name.endsWith(".txt")
                val okb by lazy {
                    val m = parse_map_from_dirlike_name(f.nameWithoutExtension)
                    m["i"] == appEnvInstance
                }
                oka && okb
            }
            .sortedBy { it.lastModified() }
            .toList()

        fs.dropLast(remainN)
            .forEach { f -> f.deleteIgnoreError() }


    }


}