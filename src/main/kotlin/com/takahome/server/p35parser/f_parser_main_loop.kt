package com.takahome.server.p35parser


import com.dkn.common.acommon.*
import com.dkn.jvm.bcommon.*
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.dkn.jvm.ytbtool.YtbIdJava
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.dkn.jvm.ytbtool.toYtbIdJava
import com.dkn.jvm.ytbtool.to_normalized_filename_v2026
import com.takahome.server.APPVERSION
import com.takahome.server.dev_parser_mp4_LMT
import com.takahome.server.p30service.CommonServiceIfc
import com.takahome.server.p30service.GetMp4fileIfc
import com.takahome.server.p30service.etc.AppDirLayout
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.etc.work_dir
import com.takahome.server.p30service.web.etc.PathUtils
import com.takahome.server.p30service.web.etc.PathUtils.getUtf8Path
import com.takahome.server.p30service.web.f_gen_videos_index_first
import com.takahome.server.p30service.web.page_videos_index_html
import com.takahome.server.p33download.appCtx
import com.takahome.server.p33download.starter.app_gen_t110_dir
import com.takahome.server.p33download.starter.ytb_generate_t110_sfijszip_files_heavy
import com.takahome.server.p33download.user_data.bookmark.f_parse_ffbk_tags_map
import com.takahome.server.p35parser.etc.PrintJvmEncoding.print_envs
import com.takahome.server.p35parser.links.*
import com.takahome.server.p35parser.meili.app_meili_search_service
import com.takahome.server.p35parser.search.f_insert_meili_docs
import com.takahome.server.p35parser.search.gen.f_gen_iframe_test
import kotlinx.coroutines.launch
import org.apache.commons.io.FileUtils
import org.slf4j.Logger
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import kotlin.concurrent.withLock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

val app_logger_parser: Logger by lazy { _app_get_logger(s = "parser") }
val log_parser_a by lazy { app_logger_parser.atInfo() }
val log_parser_b by lazy { app_logger_parser.atDebug() }

private val app_logger get() = app_logger_parser
fun f_parser_main_loop() {
    log_info("step45559 f_parser_main2 start")

    val jobstart = AT3.fepochMS()
    val jobstartstr = AT3.dt_datetime_str_logger()

    f_rm_index_video_tmp()

    FileUtils.cleanDirectory(appDirLayout.ytb_video_data.makedirsIfNotExist())

    val linkDirTmpWork = "${app_index_video_path}/_tmp/work"

    return

    L_Prepare@ run {
        val ss = app_meili_search_service
        val plcnt = ss.listAllYtbPList().count()
        log_info("step94417 plcnt: $plcnt")

        LTest@ run {
            f_gen_iframe_test(File("${app_index_video_path}/tmp/ytb_iframe_test"))
        }


    }

    val webserv: WebService2 = WebService2.curr

    val inst = appCtx.envInstance

    val files_outdated: Boolean by lazy {
        app_gen_t110_dir.listFilesAsList()[0].lastModified() < AtSys.fepochMS() - 6.hours.inWholeMilliseconds
    }
    val genbefore = app_gen_t110_dir.listFilesAsList().isEmpty() || files_outdated
    val genbefore_strict = genbefore || (app_is_prod)
    if (genbefore && false) {
        /*
        如果不严格要求 并不会影响正确性。不调用可以节省20分钟时间。
        如果不调用 就不是最新索引数据。
        可以放在最后面。如此能节省调试运行的时间。
         */
        appCtx.READ_FileSystem_HEAVY.withLock {
            ytb_generate_t110_sfijszip_files_heavy()
        }
    }

    val ddir = app_gen_t110_dir

    /*
    可以一般设置为
    export LinksDir=/takahome/download/links
    在immich中为了让界面简短一些
    export LinksDir=/ytb_links

    在 n142-parser容器之中
    export LinksDir=/ytb_video

     */

    val worketc = File(work_dir(), "etc/$inst").makedirsIfNotExist()

    lateinit var shfile_curr: File
    shfile_curr = File(worketc, "create-links-v2-curr.txt")

    val createByJava = true

    val links_dir = if (createByJava) linkDirTmpWork else $$"$LinksDir" // 脚本中会读取环境变量值


    val reposerv = appCtx.repo_service_old.snapshot()

    val yvidTagMap = f_parse_ffbk_tags_map()

    val cserv = CommonServiceIfc.current
    run {

        val ymjs: List<YtbMetaJson> =
            reposerv.all_metajson_seq()
//            repobag.cc文件FAmp4.asSequence()
//            .sortedBy { -it.sfi.mtime }
//            .distinctBy { it.yid }
                .map { metajson ->
                    /*
                    这样写效率偏低的？？。虽然目前还可以忍受。实际上前方的缓存中已经有这个文件数据了。
                     */
//                val fname = yrdi.sfij.name
//                ATassert(yrdi.metajson != null) { "err33854" }
                    ATAssert(metajson.tmpSFIJ != null) { "err25352" }
//                val ymj = metajson!!.also { ymj -> ymj.tmpSFIJ = yrdi.sfi }
                    metajson
                }
                .take(dev_parser_mp4_LMT)
                .toList()

        /*
        https://www.youtube.com/watch?v=AP6yna8dBFY&list=PLK118D9qdsiH3dlrcgkLCrU5hBWqDsLgA
                    val jsonstr = dkn_json.encodeToString(PListMeta.serializer(), pm)
                    File(app_data_plist_dir, pm.fname_of_plist())
         */

        if (true) {

            f_insert_meili_docs(ymjs)

            webserv.updateSFIJ(ymjs)

            webserv.gen_test_simple01()

            log_info("step73942")
        }


        val plist_links_gens: Sequence<() -> IGenSoftLinks> =
            f_plist_linksGenerator().map { g -> { -> g } }

        val compoCmds: List<() -> IGenSoftLinks> = listOf(
            { GenLinksRecentUDate() },
            { GenLinksRecentMDate() },
            { GenLinksStarsTags(yvid_tag_map = yvidTagMap) },
            { GenLinksAllCustomeChans(filePath = "channel_phrase_M.clist.md") },
            { GenLinksAllGeneral() },
            { GenLinksEdu2026() },
            {
                GenLinks分类频道V1(
                    data = f_build_from_DirChannel(
                        cdir = File(AppDirLayout.curr.list_user_dir_last(), "Channel"),
                    ),
                )
            },
            {
                f_build_GenLinks分类列表1()
            },
        ) + plist_links_gens

        val GetMp4File = object : GetMp4fileIfc {
            val m: Map<YtbIdJava, File?> = ymjs.map {
                val yid = it.yvid!!.toYtbIdJava();
                yid to reposerv.file_mp4(yid)
            }.toMap()

            override fun file_mp4(yvid: YtbIdJava): File? {
                return m[yvid]
            }

        }

        fun fgenlns() = sequence<String?> {
            yield("#now:${AT3.dt_datetime_str_logger()} app:${APPVERSION}")
            yield("echo gen begin")

            compoCmds.forEach { grud ->
                val linkGen: IGenSoftLinks = grud.invoke()

                ymjs.forEachIndexed { index, ymj: YtbMetaJson ->
                    if (index % 1000 == 0) {
                        log_parser_b.log("step98830 ${index} ${ymjs.size} ${linkGen.javaClass.simpleName}")
                    }

                    val yij = ymj.ytb_info_json!!

                    val chanid = yij.channel_id.NN("err34671")
                    val chantitle = yij.channel.orEmpty().to_normalized_filename_v2026().take(25)
                    val udate = yij.upload_date!!
                    val res = "${yij.width}x${yij.height}"
                    val title = yij.title.orEmpty().take(60).to_normalized_filename_v2026()

                    val nname = "tt-${title}_s-${res}_ud-${udate}[$chanid][${ymj.yvid}].mp4"

                    val gr: GenResult = runCatching {
                        linkGen.handleEle(
                            GenEle(
                                index = index,
                                chan_id = chanid,
                                chan_title = chantitle,
                                ymj = ymj,
                                yij = yij,
                                links_dir = links_dir,
                                nname = nname,
                                allsize = ymjs.size,
                                getMp4file = GetMp4File,
                            )
                        )
                    }.getOrNull() ?: run { GenResult.empty }

                    for (lk: SoftLinkPojo in gr.slinks_) {
                        val mkdir = """ mkdir -p ${lk.linkParent.WDQ_} """
                        val linkcmd = """ ln -s "${lk.target}" "${lk.linkParent}/${lk.linkName}" """.trim()
                        //touch -h -r target link 让软链接 link 的修改时间（mtime）变得和它的目标文件 target 完全一样
                        val touchcmd = """ touch -h -r "${lk.target}" "${lk.linkParent}/${lk.linkName}" """.trim()
                        yield(mkdir)
                        yield(linkcmd)
                        yield(touchcmd)

                        if (createByJava) {
                            val lkpath = "${lk.linkParent}/${lk.linkName}"

                            val lkp = lk.linkParent.toFile().makedirsIfNotExist()
                            val lkname = PathUtils.sanitizeFilename(lk.linkName)

                            runCatching {
                                val lkpath2 = lkpath.toUtf8Path()
                                if (!Files.exists(lkpath2, LinkOption.NOFOLLOW_LINKS)) {
//                                    Files.createSymbolicLink(a, b);
                                    Files.createSymbolicLink(lkpath2, lk.target!!.toUtf8Path())

                                }

                            }.onFailure { t ->
                                /*
                                路径str
                                str.toByteArray(utf-8).toHexString()产生的结果是 2f7974625f766964656f2f5f746d702f776f726b2f504c697374e58886e7b1bbe58897e8a1a82f5a5f4554435f4f74686572732f576f726c6420486973746f727920426f6f6b20436c7562205265636f6d6d656e646174696f6e735b504c44514d31357679466f4f544d5154446f7473586c38336769724b42655054494e5d2f74742d54656e20486973746f727920426f6f6b7320546f20526561642057697468204d6520696e20323032365f732d383534783438305f75642d32303236303133305b55437a6d493243456e624b713079737754707164516679675d5b6667514867786b742d6d595d2e6d7034
                                那么str中异常的字符是什么呢？ PathUtils.sanitizeFilename函数似乎无法去掉这些非法字符？

                                2026-08-01 22:15:21,554 INFO -- file.encoding    : UTF-8
                                2026-08-01 22:15:21,555 INFO -- sun.jnu.encoding : UTF-8
                                2026-08-01 22:15:21,555 INFO -- Default Charset  : UTF-8

                                 */

                                val lkphex = lkpath.toByteArray().toHexString()
                                app_logger.error("err56015 $lkpath")
                                app_logger.error("err66101 $lkphex")
                                print_envs()
                                app_logger.error(null, t)

                            }
                            //todo touch cmd
                        }

                    }

                    val echoCmd =
                        if (index % 1000 == 0) """ echo `date` ${index} ${ymjs.size} ${linkGen.javaClass.simpleName}   """.trim() else ""

                    yield(echoCmd)
                }

            }

            yield("echo gen end")
            yield("#end now:${AT3.dt_datetime_str_logger()} app:${APPVERSION}")
        }

        val now = AT3.fepochMS()
        val shfile = File(worketc, "create-links-v2-$now.txt")
        fgenlns()
            .filterNotNull()
            .writeToFile(shfile, shfile_curr)

        /*
        此时已经将所有成果都保存到bash脚本文件之中。shfile_curr 文件之中。
         */

    }

    thread_sleep(1.seconds)

    if (app_is_prod) {
        log_parser_b.log("step32327")
        log_info("step43576 create links begin")

        val logfile = File(worketc, "crlinks.log")

        val cr = CmdRunnerIfc.defaultCmdRunner

        if (!createByJava) {
            val cmd = """
            mkdir -p $linkDirTmpWork
            export LinksDir=$linkDirTmpWork
            bash "$shfile_curr" &> ${logfile}
            
        """.trimIndent().trim()
            cr.run_process_b(cmd = cmd).alsoAssure("err80993") { it.code_ok }

        }

        log_info("step44717")
        page_videos_index_html(linkDirTmpWork.toFile())
        log_info("step87521")

        f_gen_readme_default(linkDirTmpWork.toFile(), jobstartstr = jobstartstr)

        f_gen_videos_index_first(linkDirTmpWork.toFile())

        f_mv_ytbvideo_dir_to_tmp()

        cr.run_process_b(
            cmd = """
            mv $linkDirTmpWork/* /ytb_video
            
        """.trimIndent()
        )

        log_info("step43576 create links end")
        /*
        创建软链接。
        可以将软链接文件创建在通过mount挂载在文件系统之中的samba共享目录之中吗

        在da之中创建
            cd /takahome/download/work/

            直接在视频服务器之中创建这些软链接
        然后在db之中查看 看是否可以正常？
         */
    }

    if (true && app_is_prod) {
        AT3.corIoScope.launch {
            f_rm_index_video_tmp()
        }
//        thread(start = true, isDaemon = true) {
//        }.join()
    }

//    if (false && app_is_prod) {
//        /*
//        运行一次 大概需要20分钟左右时间。根据文件数量等不同则时间不同。
//
//        如果不严格要求 并不会影响正确性。不调用可以节省20分钟时间。
//        如果不调用 就不是最新索引数据。
//        可以放在最后面。如此能节省调试运行的时间。
//         */
//        app_ctx.READ_FileSystem_HEAVY.withLock {
//            ytb_generate_t110_sfijszip_files_heavy()
//        }
//
//    }

    log_info("step45559 f_parser_main2 end. span:${(AtSys_now_ms - jobstart).milliseconds}")


}

val app_index_video_path get() = appDirLayout.ytb_video.absolutePath// ytb_video_path__

fun f_mv_ytbvideo_dir_to_tmp() {
    /*

     */
    log_parser_a.log("step10274 clean ytbvideo_dir begin")
    val nowms = AT3.fepochMS()
    val ytb_video_tmp_nowms = "${app_index_video_path}/_tmp/$nowms"
    val cr = CmdRunnerIfc.defaultCmdRunner

    val exclude_dirs = run {
        listOf("_tmp", "tmp", "file", "_*")
            .map { """ ! -name "$it" """ }
            .joinToString(" ")
    }

    val cmd = """
            # 1. 确保目标目录存在
            mkdir -p $ytb_video_tmp_nowms
            
            # 2. 将 /xyz 下的所有一级子目录移动到 _tmp
            # -maxdepth 1: 只查找 /xyz 这一层，不进入子目录
            # -mindepth 1: 排除 /xyz 自己
            # -type d: 只寻找目录
            # ! -name "_tmp": 排除 _tmp 目录本身
            find ${app_index_video_path} -maxdepth 1 -mindepth 1 -type d ! -name "_tmp" ! -name "tmp" $exclude_dirs -exec mv -t /$ytb_video_tmp_nowms {} +            
            
            #直接delete速度太慢 不再使用
            #cd ${app_index_video_path} && find . -mindepth 1 -delete
            
        """.trimIndent().trim()
    cr.run_process_b(cmd = cmd).alsoAssure("err98453") { it.code_ok }
    thread_sleep(1.seconds)
    log_parser_a.log("step10274 clean ytbvideo_dir end")
}

fun f_rm_index_video_tmp() {
    log_info("step75288 f_rm_ytbvideo_tmp begin ")

    val cr = CmdRunnerIfc.defaultCmdRunner
    //    #删除以前的所有目录和软链接 直接删除目录（千万不要使用shell的*符号自动展开）是不会删除连接目标文件的。
    val cmd = """
            mkdir -p ${app_index_video_path}/_tmp
            rm -rf ${app_index_video_path}/_tmp &> /dev/null
            #cd ${app_index_video_path}/_tmp && find . -mindepth 1 -delete
            
        """.trimIndent().trim()
    cr.run_process_b(cmd = cmd).alsoAssure("err40861") { it.code_ok }

    log_info("step75288 f_rm_ytbvideo_tmp end ")
}


fun String.toUtf8Path(): Path {
    return getUtf8Path(this)
}


