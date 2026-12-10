@file:Suppress("LocalVariableName")

package com.takahome.server.p35parser.etc.etc03

import com.dkn.common.acommon.AT_fail
import com.dkn.common.acommon.size_1KB
import com.dkn.dkmp.ytb.ext_webp
import com.dkn.jvm.bcommon.appLogger
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.listSequence_WalkAllFilesAndDirs
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.CT20Prefix
import com.dkn.jvm.ytbtool.YtbIdIfc
import com.dkn.jvm.ytbtool.download.cmdRunnerDefault
import com.dkn.jvm.ytbtool.parse_dir_parts_from_dir_name
import com.dkn.jvm.ytbtool.toYtbIdSimple
import com.takahome.server.jcommon.symlinks.SoftLinkMeta
import com.takahome.server.jcommon.symlinks.execute_fs_symlinks
import com.takahome.server.jcommon.symlinks.isSymbolicLink
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import com.takahome.server.p30service.pgsql.log_pg_b
import com.takahome.server.p30service.pgsql.log_pgdev_c
import com.takahome.server.p30service.pgsql.toAbsolutePathAndNormalize
import generated.jooq.tables.pojos.VYtbidPname
import generated.jooq.tables.references.V_YTBID_PNAME
import org.jooq.impl.DSL
import java.io.File


val _azAZ_regex: Regex by lazy {
//    """[^a-zA-Z0-9]""".toRegex()
    """[^a-zA-Z]""".toRegex()
}

fun YtbIdIfc.asVideoIdCalPre2Chars(): String {
    var r = this.id.replace(_azAZ_regex, "").take(2).lowercase()
    r = if (r.length == 2) r else "aa"
    return r
}


val fish_clean_broken_links by lazy {

    /*
    写一个fish脚本
    遍历某个目录下，递归遍历目录树
    将其中所有的无效的softlinks都删除（不跨越文件系统 不删除target内容）

fish ./clean_broken_links.fish /media/d

     */

    $$"""
        
#!/usr/bin/env fish

if test (count $argv) -ne 1
    echo "Usage: $argv[0] <directory>"
    exit 1
end

set root $argv[1]

if not test -d "$root"
    echo "Not a directory: $root"
    exit 1
end

echo "Scanning: $root"

find "$root" -type l | while read -l link
    if not test -e "$link"
        echo "Delete broken symlink: $link"
        rm -- "$link"
    end
end
       
        
        
    """.trimIndent().trim()
}


fun clean_filedir_broken_links() {

    val fishfile = File(appDirLayout.work_tmp_tmp_dir, "clean_broken_links.fish")
    fishfile.writeText(fish_clean_broken_links)

    val tdir = appDirLayout.app_index_video_dir
    val cmd = """  fish $fishfile $tdir """

    cmdRunnerDefault.run_process_b(cmd, verbose = false).drop_on_failure() ?: AT_fail("err54630")

}


fun f_generate_soft_links() {
    /*
    目前 运行一遍大概要60分钟。即便是不生成任何文件，仅仅过一遍也许要这么久。
    根据ytbid个数，划分为3部分才行。大概3000个ytbid一组。


     */

    val repo = PgSqlRepoIfc.curr

    val v清除目录中不存在的目录links = true
    if (v清除目录中不存在的目录links) {
        clean_filedir_broken_links()
    }

    val dsl = repo.curr_dsl()
    val rs: List<VYtbidPname> = dsl.selectFrom(V_YTBID_PNAME)
        .where(DSL.noCondition())
        .fetchInto(VYtbidPname::class.java)


    run {
        val linkMetas = rs.asSequence()
            .map { pojo ->
                val ytbid = pojo.ytbid!!.toYtbIdSimple()
                val pre = ytbid.asVideoIdCalPre2Chars()
                val tdir = "${pojo.pppath}/${pojo.pname}"
                val linkname = pojo.pname!!
                //此处是repo中的目录 必须使用绝对路径
                val lkp = appDirLayout.app_index_video_dir_byId(ytbid.id)
                val linkparent = lkp// File(app_dir_layout.app_file_dir, "video/$pre/${ytbid.id}")
                linkparent.mkdirs()

                SoftLinkMeta(
                    target = tdir,
                    linkName = linkname,
                    linkParent = linkparent.absolutePath
                )
            }

        log_pg_b.log("step33994 dir links begin")
        execute_fs_symlinks(linkMetas)
        log_pg_b.log("step33994 dir links end")
    }


    run {
        /*
        这个可以成为独立job
         */
        val vidiodir = appDirLayout.app_index_video_dir//.let { File(it, "video") }

        val smallLMT = size_1KB * 20

        val yvidset = rs.asSequence().map { it.ytbid!! }.toSet()

        yvidset.forEachIndexed { idx, yvid ->

            val videoDir = appDirLayout.app_index_video_dir_byId(yvid)

            val VER = "V2"
            val webpLinks = File(videoDir, "link_default_$VER.webp")

            fun dirs_seq(ok: Boolean): Sequence<File> {
                return videoDir.listFilesAsList()
                    .asSequence()
                    .filter {
                        val dirparts by lazy { parse_dir_parts_from_dir_name(it.name)!! }
                        it.isDirectory && it.name.startsWith(CT20Prefix) && (dirparts.ok_really == ok)
                    }
            }

            val ok_dirs_cnt = dirs_seq(ok = true).count()

            val webps = dirs_seq(ok = true)
                .flatMap { ct20dir -> ct20dir.listSequence_WalkAllFilesAndDirs() }
                .filter {
                    it.isFile && it.name.endsWith(ext_webp)
                }.toList()

            val webpTarget = webps.maxByOrNull { it.length() }
            val smallTarget = webps.firstOrNull { it.length() < smallLMT }

            if (webpTarget == null) {
                if (ok_dirs_cnt > 0) {
                    appLogger.warn("warn98156 not found webp $videoDir")
                }
                return@forEachIndexed
            }


            run {
                /*
                此处尽量使用相对路径
                如何将target的路径转化为 webpLinks的相对路径？

                假设：

                webpLinks.parent = /media/d/videos/abc
                webpTarget       = /media/d/images/x.webp

                那么：

                relativeTarget = ../../images/x.webp

                 */
                val parent = webpLinks.parentFile.toAbsolutePathAndNormalize()
                val relativePath = parent.relativize(webpTarget.toAbsolutePathAndNormalize())
                val linkMeta = SoftLinkMeta(
                    target = relativePath.toString(),// webpTarget.absolutePath,
                    linkName = webpLinks.name,
                    linkParent = webpLinks.parentFile.absolutePath
                )
                execute_fs_symlinks(sequenceOf(linkMeta))
                ATAssert(webpLinks.exists() && webpLinks.lastModified() == webpTarget.lastModified()) { "err14529" }

            }

            run {
                /*
                如果smalltarget不存在 则使用原始webp文件 不管这些细节了。
                我已经用py脚本生成了大部分的small webp
                不知道为何有部分目录还是不正常。
                关键是这个python脚本就不正常。
                 */
                val smallTarget = smallTarget ?: webpTarget

                val smallfile = File(videoDir, "link_default_small_$VER.webp")
                if (!smallfile.isSymbolicLink() && smallfile.exists()) {
                    smallfile.deleteIgnoreError()
                }

                val parent = smallfile.parentFile.toAbsolutePathAndNormalize()
                val relativePath = parent.relativize(smallTarget.toAbsolutePathAndNormalize())
                val linkmeta = SoftLinkMeta(
                    target = relativePath.toString(),// smallTarget.absolutePath,
                    linkName = smallfile.name,
                    linkParent = smallfile.parentFile.absolutePath
                )
                execute_fs_symlinks(sequenceOf(linkmeta))

                ATAssert(smallfile.exists() && smallfile.length() == smallTarget.length()) { "err88393 $linkmeta" }
                log_pgdev_c.log("step95395 small webp linked")
            }

        }
    }


    /*

find -H
    find缺省情况
    -type f不会跟随symbolink
    -type d也不会跟随

find -P模式
    find 把它当作一个 symlink 文件处理，而不会把它当成目录继续遍历。

find -L模式
    会跟随symlink 包括目录和文件

    find -L /path -type f

使用find删除目录树中的所有的symlink 但是不删除原始文件
find -P . -type l -delete
    其实 这个命令没有太大的作用。因为删除很慢，不如直接删除整个目录树。




        遍历所有目录
        在 file/video/PRE/xxxx/ct-xxxx -> target
        创建同名链接。
        或者说 确保所有的目录都有效。
        为所有目录创建软链接。

        然后遍历目录
            为所有的 mp4文件生成软链接
            使用已经成熟的完整的函数。


        创建缺省的链接
        link_default_v1_s-123x345.mp4
        link_default_v1.webp




            mp4生成有关
                从fsctt中 对应mp4文件同目录下的metajson文件 找到分辨率数据。

                对于符合条件的行 将json内的数据更新到列中
     */


}


fun main() {

    fun fa() = sequence {
        val start = 90.0
        val end = 15.0
        val step = 5.0
        var i = start
        while (i >= end) {
            yield(i)
            i -= step
        }
    }

    println(fa().toList())

}




