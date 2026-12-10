@file:Suppress("FunctionName", "SpellCheckingInspection")

package com.dkn.z_taka_etc.p42etc

//import org.example.project.etc.BrowserUtil
import com.dkn.common.acommon.EDatasourceType
import com.dkn.common.acommon.EUserResItem
import com.dkn.dkmp.ytb.IYtbidAndTitle
import com.dkn.jvm.bcommon.log2_info
import com.dkn.jvm.bcommon.log_warnold
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.dkn.jvm.ytbtool.YtbRepoVideo
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.takahome.server.jcommon.MyGuidJava
import com.takahome.server.jcommon.UserResItemJava
import com.takahome.server.p33download.user_data.bookmark.etc.OLDFirefoxBookmarkServiceIfc
import com.takahome.server.p33download.zetc.ConfigUnknownCIfc
import java.io.File
import kotlin.concurrent.thread
import kotlinx.io.files.Path as KPath


interface IFilesService {

    val user_repo: UserRepoPojo

    val cfgx: ConfigUnknownCIfc

    val ytb_repo_core: YtbRepoBag


    fun find_resitem_byguid(dst: EDatasourceType, guid: MyGuidJava): UserResItemJava?

    fun list_all_resitems(dst: EDatasourceType): List<UserResItemJava>

    fun play_local_file(path: KPath) {
        val cmd = CmdRunnerIfc.defaultCmdRunner
        when {
            true -> {
//                todo 这个最好改一下？ 如何启动进程执行 然后不等待结果？
                log_warnold("warn34664 todo run-process no wait?")

                fun fa() {
                    cmd.run_process_b(""" vlc "${path.toString()}" """)
                    log2_info("step22150 play end")
                }

                thread(start = true, isDaemon = true) { fa() }

            }

            false -> {
                browser_open_url(File(path.toString()).toURI().toString())
            }
        }

    }

    fun browser_open_url(urlstr: String) {
        AT3.unimplemented()
//        when {
//            urlstr.startsWith("/") -> {
//                BrowserUtil.open_url("file://${urlstr}")
//            }
//
//            else -> BrowserUtil.open_url(urlstr)
//        }

    }

    fun f_打开编辑视频主目录文件(urlitem: IYtbidAndTitle)

    /*
    传入视频 ResItem对应的guid 返回该视频相关的各种文件。
     */
    fun f_local_files(dst: EDatasourceType, guid: MyGuidJava): List<KPath>

    companion object {
        lateinit var curr: IFilesService
    }

}

class MyFileService(
    override val cfgx: ConfigUnknownCIfc,
    override val user_repo: UserRepoPojo,
    override val ytb_repo_core: YtbRepoBag,
    val user_allitems: List<UserResItemJava>,
    val user_guidmap: Map<MyGuidJava, UserResItemJava>,
    val user_yidmap: Map<String, UserResItemJava>,
    val ytb_allitems: List<UserResItemJava>,
    val ytb_guidmap: Map<MyGuidJava, UserResItemJava>,
    val ytb_yidmap: Map<String, UserResItemJava>,
    val ffbookmarks_guidmap: Map<MyGuidJava, UserResItemJava>,
    val ffbookmarks_allitems: List<UserResItemJava>,
    val ffbookmarks_yidmap: Map<String, UserResItemJava>,
    val ffis: OLDFirefoxBookmarkServiceIfc,
) : IFilesService {


    override fun find_resitem_byguid(dst: EDatasourceType, guid: MyGuidJava): UserResItemJava? {
        val m = when {
            dst == EDatasourceType.user -> user_guidmap
            dst == EDatasourceType.ytbrepo -> ytb_guidmap
            dst == EDatasourceType.firefox_bookmark -> ffbookmarks_guidmap
            else -> AT3.unsupported()
        }

        val r = m[guid]
        return r
    }


    override fun list_all_resitems(dst: EDatasourceType): List<UserResItemJava> {
        return when {
            dst == EDatasourceType.user -> {
                user_allitems
            }

            dst == EDatasourceType.ytbrepo -> {
                ytb_allitems
            }

            dst == EDatasourceType.firefox_bookmark -> {
                ffbookmarks_allitems
            }

            else -> {
                AT3.unsupported()
            }
        }

    }

    override fun f_打开编辑视频主目录文件(urlitem: IYtbidAndTitle) =
        _f_打开编辑视频主目录文件(urlitem = urlitem)

    override fun f_local_files(dst: EDatasourceType, guid: MyGuidJava): List<KPath> {
        val fserv = this
        val m = when {
            dst == EDatasourceType.user -> user_guidmap
            dst == EDatasourceType.ytbrepo -> ytb_guidmap
            dst == EDatasourceType.firefox_bookmark -> ffbookmarks_guidmap
            else -> AT3.unsupported()
        }
        val yvid = m[guid]!!.yvid
        val vits: YtbRepoVideo =
            fserv.ytb_repo_core.pvideos_map[yvid!!.toYtbIdJava()] ?: return emptyList()
        return vits.src文件.map { KPath(it.file.absolutePath) }
    }


}


fun f_build_service(cfg: ConfigUnknownCIfc, user_repo: UserRepoPojo, ytb_repo: YtbRepoBag): MyFileService {

    val ffis: OLDFirefoxBookmarkServiceIfc = fimport_导入ffbookmark数据(cfg = cfg, ytbrepo = ytb_repo)

    val ffbookmarks_allitems = ffis.all_url_items

    val ffbookmarks_guidmap: Map<MyGuidJava, UserResItemJava> =
        ffbookmarks_allitems.associateBy { it.guid }

    val ffb_yidmap: Map<String, UserResItemJava> = ffbookmarks_allitems.associateBy { it.yvid!! }

    val ytb_allitems2: List<UserResItemJava> = fimport_导入ytbrepo以及DP目录下清单数据(
        cfgx = cfg, repo_core = ytb_repo
    )

    val ytb_allitems = ytb_allitems2.flatMap { listOf(it) + it.children }.distinct()

    val ytb_guidmap: Map<MyGuidJava, UserResItemJava> = ytb_allitems.associateBy { it.guid }

    val ytb_yidmap: Map<String, UserResItemJava> = ytb_allitems.asSequence()
        .filter { it.type == EUserResItem.url }
        .associateBy { it.yvid!! }

    val user_allitems: List<UserResItemJava> = user_repo.item_root.list_eles()
        .asSequence().toList()

    user_allitems.asSequence()
        .filter { it.yvid != null && (it.title.isEmpty()) }
        .forEach {
//            val mj = ytb_repo.video_metajson(it.yvid!!.toYtbid())
//            if (mj != null) {
//                it.title = mj.name ?: ""
//            }
        }

    val user_guidmap: Map<MyGuidJava, UserResItemJava> = user_allitems.associateBy { it.guid }

    val user_yidmap: Map<String, UserResItemJava> = user_allitems.asSequence()
        .filter { it.type == EUserResItem.url }
        .associateBy { it.yvid!! }

    return MyFileService(
        cfgx = cfg,
        user_repo = user_repo,
        ytb_repo_core = ytb_repo,
        ffbookmarks_allitems = ffbookmarks_allitems,
        ffbookmarks_guidmap = ffbookmarks_guidmap,
        ffbookmarks_yidmap = ffb_yidmap,
        user_allitems = user_allitems,
        user_guidmap = user_guidmap,
        user_yidmap = user_yidmap,
        ytb_allitems = ytb_allitems,
        ytb_guidmap = ytb_guidmap,
        ytb_yidmap = ytb_yidmap,

        ffis = ffis,
    )
}

