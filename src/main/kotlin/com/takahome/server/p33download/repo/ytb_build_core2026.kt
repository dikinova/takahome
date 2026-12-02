package com.takahome.server.p33download.repo

import com.dkn.common.acommon.NN
import com.dkn.common.acommon.ktx_json_oneline
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.file.scan.IScanCacheDataFilterC
import com.dkn.jvm.bcommon.file.scan.IScanFilesFilterB
import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava
import com.dkn.jvm.bcommon.file.scan.f_扫描多文件的目录常用模式C_linux
import com.dkn.jvm.ccommon.WTS_
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.*
import com.takahome.server.app_Cache30_Version
import com.takahome.server.jcommon.FnPD
import com.takahome.server.p35parser.DirRepoMeta
import java.io.File
import kotlin.time.Duration


fun ytb_build_core_202630_heavy(
    para: IBuildRepoCorePara2026,
    repoMetas: List<DirRepoMeta>
): YtbRepoBag2026 {
    fun log_info(s: Any) = para.log_info(s)

    val startcore = AT3.fepochSecs_double()

    val scan_dirs: List<File> = para.scan_dirs
    assert(scan_dirs.isEmpty() || scan_dirs.isNotEmpty()) { "err" }
    assert(scan_dirs.distinctBy { it.name }.size == scan_dirs.size) { "err34638" }

    log_info("step28738 read-core start scandirs:${scan_dirs}")

    /*
    从文件系统中加载文件元数据，以及部分json等文本文件的文件数据。使用了缓存文件cache30文件。
     */
    val all_sfis: Sequence<SimpleFileItemJava> = scan_dirs.asSequence()
        .map { scan_dir ->
            val CT_20 = CT20Prefix
            val scanFilterB = object : IScanFilesFilterB {
                override val scan_dir: File = scan_dir
                override val find_cmd_cons: String
                    get() {
                        /*
                        find . \( -type d -name "ct-20*" -o -type f -name "*.mp4" \)  -printf "%M %TF %TT %s bytes %p\n" | head 10
                        文件列表包括
                            CT20目标
                            mp4文件
                            json文件
                                严格来说 *.json是超出需求的。仅仅需要 meta.json 但是此处也读入其他json文件 尤其是error目录下的result.json文件 方便增加其他功能。
                                比如，可以考虑增加，对于CT20目录，如果该目录是空目录，则直接忽略该目录。
                                或者根据目录下的文件结构，来分别的目录进行处理（比如删除，修改等等）。
                         */
                        return """\( """ +
                                """-type d -name "${CT_20}*" -o """ +
                                """-type f -name "*.mp4" -o """ +
                                """-type f -name "*.meta.json" """ +
                                """\)  """
                    }

                override fun file_filter(sfi: SimpleFileItemJava): Boolean = true
            }

            val scanCacheC = object : IScanCacheDataFilterC {
                override val catchfile_expiration: Duration =
                    repoMetas.first { it.name == scan_dir.name }.expiration
                override val cache_file: File = para.fs_cachefile(scan_dir).NN("err67955")

                override fun auto_load_file_content_filter(item: SimpleFileItemJava): Boolean {
                    /*
                    读取 metajson 的内容到缓存文件之中。(没有另外读取md5文件了）
                     */
                    val metaJson = item.name.endsWith(".meta.json")
                    val md5 = false//item.name.endsWith(".md5")
                    return metaJson || md5
                }
            }

            val dir_sfis: Sequence<SimpleFileItemJava> =
                f_扫描多文件的目录常用模式C_linux(scanFilter = scanFilterB, cacheFilter = scanCacheC)

            dir_sfis.onEach {
                assert(it.root_dir == scan_dir) { "err97127" }
            }

        }
        .flatten()


    val items: List<YtbRepoDItem> = all_sfis.mapNotNull { sfi ->
        if (sfi.name.startsWith("__")) {
            return@mapNotNull null
        }

        val okPathNoTmp = FnPD.PD15_目录路径中不存在_tmp_之类的目录(
            sfi.file.parentFile.absolutePath.drop(sfi.root_dir!!.absolutePath.length)
        )
        if (!okPathNoTmp) {
            return@mapNotNull null
        }

        when {
            /*
            实现了搜索规则A RuleA
             */
            sfi.isDir -> {
                if (!sfi.name.startsWith(CT20Prefix)) {
                    //这是重复检查。考虑到缓存文件可能是以前的格式。其实没有用处了。
                    return@mapNotNull null
                }
                val dnp: DirNameParts = parse_dir_parts_from_dir_name(sfi.name)
                    .NN("err25890 bad dir name ${sfi.path}")
                if (dnp.ytbid_encoded == null) {
                    return@mapNotNull null
                }
                YtbRepoDItem(
                    isNormalFile = false,
                    iv = dnp.ytbid_encoded!!.toYtbIdJava().id,// parse_yid_from_filename_by_最后一个正则匹配区域(sfi.name)!!.id,
                    ext = null,
                    length = -1,
                    sfi = sfi
                )
            }

            sfi.isNormalFile -> {
                //该条件已经去掉。
                val underCT20 = true//sfi.file.parentFile.name.startsWith(CT20Prefix)
                val ytbid = parse_yid_from_filename_by_最后一个正则匹配区域(sfi.name)
                if ((!underCT20) || ytbid == null) {
                    return@mapNotNull null
                }
                YtbRepoDItem(
                    isNormalFile = true,
                    iv = ytbid.id,
                    ext = sfi.ext!!,
                    length = sfi.length,
                    sfi = sfi
                )
            }

            else -> AT3.never()
        }


    }.toList()


    val its_folder = items.asSequence().filter { !it.isNormalFile }.toSet()
    val yvids_folder = its_folder.asSequence().map { it.iv!!.toYtbIdJava() }.toSet()

    val its_mp4: Set<YtbRepoDItem> = items.asSequence().filter { it.isFileMP4 }.toSet()
    val yvids_mp4: Map<YtbIdJava, SimpleFileItemJava> = its_mp4.asSequence().map { it.iv!!.toYtbIdJava() to it.sfi }.toMap()

    val _yvids_all = yvids_folder + yvids_mp4

    val pfile2metaJson: Map<File, YtbMetaJson> = items.asSequence()
        .filter { it.isFileMetaJson }
        .map { yrdi: YtbRepoDItem ->
            val fctt: YtbMetaJson = yrdi.sfi.file_ctt.NN("err12374")
                .toString(Charsets.UTF_8).asJsonToYtbMetaJson()
            yrdi.sfi.file_ctt = null//文件内容不再需要 尽快释放内存
            fctt.tmpSFIJ = yrdi.sfi
            yrdi.file.parentFile!! to fctt
        }
        .toMap()

    val mp4map: Map<YtbIdJava, YtbMetaJson> = its_mp4.asSequence()
        .mapNotNull { yrdi ->
            val meta = pfile2metaJson[yrdi.file.parentFile!!]
            if (meta != null) (yrdi.yid!!.toYtbIdJava() to meta) else null
        }
        .toMap()

    log_info("step60570 mp4: ${its_mp4.size} mp4map: ${mp4map.size} dv-size: ${its_folder.size}")
    log_info("step90812 files: all:${items.size} dirs:${its_folder.size} mp4s:${its_mp4.size}")
    log_info("step60190 yvids: all:${_yvids_all.size} dirs:${yvids_folder.size} mp4s:${yvids_mp4.size}")

    val endcore = AT3.fepochSecs_double()
    log_info("step62216 handle-core end. secs:${(endcore - startcore).toInt().WTS_}")

    val coreSimple = YtbRepoBag2026(
        yvids_mp4 = yvids_mp4,
        cc文件FAmp4 = its_mp4,
        cc目录DV = its_folder,
        yvids_ctfolder = yvids_folder,
        yvidToMetaJsonMap = mp4map,
    )
    return coreSimple
}


val YtbRepoDItem.isFileMP4 get() = this.isNormalFile && this.ext == ext_mp4
val YtbRepoDItem.isFileMetaJson get() = this.isNormalFile && this.sfi.name.endsWith(".meta.json")

fun String.asJsonToYtbMetaJson() = ktx_json_oneline.decodeFromString<YtbMetaJson>(this)

fun cache30_fname(dir: File) = "Cache30_${app_Cache30_Version}_${dir.name}.tmp"
