package com.takahome.server.p30service.etc

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.alsoAssure
import com.dkn.jvm.bcommon.assure_dir_exists
import com.dkn.jvm.bcommon.makedirsIfNotExist
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.toYtbIdSimple
import com.takahome.server.jcommon.etc.DirectoryAccessChecker
import com.takahome.server.p33download.service.app_title_lower
import com.takahome.server.p35parser.DirRepoMeta
import com.takahome.server.p35parser.etc.etc03.asVideoIdCalPre2Chars
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class AppDirLayout {

    val _app_dir_taka_ = File("/${app_title_lower}").assure_dir_exists()

    val _app_bin_dir: File
        get() {
            //这是真的 /app/bin 目录。
            return File("/app/bin").makedirsIfNotExist()
        }

    val _app_conf_dir: File
        get() {
            //这是真的 /app/conf 目录。
            return File("/app/conf").makedirsIfNotExist()
        }

    val app_repo_base = File(_app_dir_taka_, "repo").makedirsIfNotExist()

    //    val app_file_dir = File(app_dir_taka_, "file").makedirs_if_not_exist()
    val app_index_dir = File(_app_dir_taka_, "index").makedirsIfNotExist()
    val app_index_video_dir = File(app_index_dir, "video").makedirsIfNotExist()

    val app_index_etc_RecentVideos_dir = File(app_index_dir, "etc/recent_videos").makedirsIfNotExist()
    val app_index_etc_dlog_dir = File(app_index_dir, "etc/dlog").makedirsIfNotExist()

    val app_index_data_dir = File(app_index_dir, "data").makedirsIfNotExist()
    val app_index_publicInfo_dir = File(app_index_dir, "public_info").makedirsIfNotExist()
    val app_index_tmp_dir = File(app_index_dir, "tmp").makedirsIfNotExist()

    fun app_index_video_dir_byId(yvid: String): File {
        val pre = yvid.toYtbIdSimple().asVideoIdCalPre2Chars()
        return File(app_index_video_dir, "$pre/$yvid").makedirsIfNotExist()
    }


    val work_dir = File(_app_dir_taka_, "work").makedirsIfNotExist()

    /*
    下面这个三个目录都放在work下。
     */
    val work_msg_dir by lazy { File(work_dir, "msg").makedirsIfNotExist() }

    val work_save_dir by lazy { File(work_dir, "save").makedirsIfNotExist() }
    val work_etc_dir by lazy { File(work_dir, "etc").makedirsIfNotExist() }

    val work_cache_dir by lazy { File(work_dir, "cache").makedirsIfNotExist() }
    val work_log_dir by lazy { File(work_dir, "log").makedirsIfNotExist() }
    val work_file_dir by lazy { File(work_dir, "file").makedirsIfNotExist() }

//    val work_log_dva_dir by lazy { File(work_log_dir, "dva").makedirsIfNotExist() }

//    val work_log_dir = File(work_dir, "log").makedirs_if_not_exist()

    val work_test_dir by lazy { File(work_dir, "test").makedirsIfNotExist() }
    val work_tmp_dir by lazy { File(work_dir, "tmp").makedirsIfNotExist() }
    val work_tmp_tmp_dir by lazy { File(work_dir, "tmp/tmp").makedirsIfNotExist() }
    val work_tmp_video_dir by lazy { File(work_dir, "tmp/video").makedirsIfNotExist() }

    val repos_dirs: List<File> by lazy { list_repo_dirs() }

    fun list_user_dirs(): List<File> {
        return File(_app_dir_taka_, "user")
            .listFilesAsList()
            .filter { !it.name.startsWith("__") }
            .sortedBy { it.name }
    }

    fun list_user_dir_last() = list_user_dirs().lastOrNull().NN("err65692 user dir")
    private fun list_user_dir_first() = list_user_dirs().firstOrNull().NN("err42117 user dir")


    val all_repo_metas_cache30: List<DirRepoMeta> by lazy {
        val repos = repos_dirs.map {
            ATAssert(3.minutes * 2 == (3 * 2).minutes) { "err67779" }
            DirRepoMeta(file = it, name = it.name, expiration = 66.minutes * 24 * 5)
        }
        val save_dir_meta = DirRepoMeta(file = work_save_dir, name = work_save_dir.name, expiration = Duration.ZERO)
        repos + listOf(save_dir_meta)
    }


    /*
    目前不支持repo目录动态的改变。必须在启动的时候明确固定，不会有任何变动。
     */

    val ytb_video get() = File(app_index_dir, "ytb_video").makedirsIfNotExist()
    val ytb_video_tmp_dir get() = File(this.ytb_video, "tmp").makedirsIfNotExist()
    val ytb_video_data get() = File(ytb_video, "data").makedirsIfNotExist()
    val ytb_video_data_html get() = File(ytb_video_data, "html").makedirsIfNotExist()

//    val video_etc_dir get() = File(this.ytb_video, "etc").makedirs_if_not_exist()

    private fun list_repo_dirs(): List<File> {

        return app_repo_base.listFilesAsList()
            .filter { it.isDirectory && !it.name.startsWith("__") }
            .sorted()
    }

    companion object {
        val curr by lazy { AppDirLayout() }


        fun app_check目录读写权限() {

            val dlu = AppDirLayout.curr

            fun fc(d: File) = DirectoryAccessChecker.isDirectoryReadableAndWritable(d)
                .alsoAssure("err56885 dir not exists or has no read and write permission $d") { it }

            val subdir = listOf(
                "cache",
                "data",
                "etc",
                "log",
                "msg",
                "report",
                "save",
                "test",
                "tmp",
            )

            subdir.map { File(dlu.work_dir, it).makedirsIfNotExist() }
                .forEach {
                    fc(it)
                }

        }


    }

}