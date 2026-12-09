package com.takahome.server.p33download.ytdlp.video

import com.dkn.common.acommon.NN
import com.dkn.dkmp.etc.SimpleFileItem
import com.dkn.dkmp.ytb.ext_json
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.dkmp.ytb.ext_webp
import com.dkn.jvm.bcommon.file.scan.fetchMetadataIntoSFI
import com.dkn.jvm.bcommon.toEpochMillis
import com.dkn.jvm.bcommon.toFile
import com.dkn.jvm.ccommon.etc.StringResult
import com.dkn.jvm.dcommon.createATassert
import com.dkn.jvm.dcommon.listFilesAsList
import com.dkn.jvm.ytbtool.*
import com.takahome.server.p30service.pgsql.FileFilterMySimple202609
import com.takahome.server.p30service.pgsql.log_pg_b
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppConfigJson
import java.io.File
import java.time.LocalDate


val ATassert_NoLog: (Boolean, (() -> Any)?) -> Unit by lazy {
    createATassert(logErr = false)
}


enum class CheckErrors {
    Err1100_DirBad,
    Err1120_SomeFileZeroLength,
    Err1122_FilenameBad,
    Err1124_FileSizeBad,

    ;

    companion object {


    }

}

val checkVideoErrInfos by lazy {
    """
        

${CheckErrors.entries.map { it.name }.joinToString("\n")}        
err2xxxx是ok-yes的目录的文件个数错误
err3xxxx是ok-no的目录的文件个数错误
        
    """.trimIndent().trim()
}

fun check_video_dir(dir: File, yvid: String, dirok: Boolean): StringResult<Boolean> {
    /*

    检验下载结果 是否正常
    特定文件列表 是否正常

    下载视频 需要确保 其中所有重要文件的格式。名称和大小，等等。

    */

    data class VFileCnt(
        val mp4_download: Int,
        val webp_download: Int,
        val json: Int,
        val result_json: Int,
        val meta_json: Int,
        val info_json: Int,
    )

    try {
        /*
        注意 这是磁盘io 当然存在各种出错的可能性
         */
        ATassert_NoLog(dir.isDirectory) { CheckErrors.Err1100_DirBad.name }

        val fs: List<SimpleFileItem> = dir.listFilesAsList()
            .asSequence()
            .map { it.fetchMetadataIntoSFI() }
            .filter { (file, sfi) ->
                FileFilterMySimple202609.filter_sfi(file, sfi)
            }
            .map { it.second }
            .toList()

        /*
            mp4_down = fs.count { it.ext == ext_mp4 && !it.name.startsWith("_") },
            webp_down = fs.count { it.ext == ext_webp && !it.name.startsWith("_") },
            json = fs.count { it.ext == ext_json },
            result_json = fs.count { it.ext == ext_json && it.name.startsWith("_result_") },
            meta_json = fs.count { it.ext == ext_json && it.name.endsWith(".meta.json") },
            info_json = fs.count { it.ext == ext_json && it.name.endsWith(".info.json") },

         */

        val fs_metajson = fs.filter { it.ext == ext_json && it.name.endsWith(".meta.json") }
        val fs_result_json = fs.filter { it.ext == ext_json && it.name.startsWith("_result_") }
        val fs_ffpb_json = fs.filter { it.ext == ext_json && it.name.endsWith(".ffpb.json") }

        if (fs.isEmpty()) {
            //空目录认为是正常的（就是有待删除 但是还没有删除的 可以随时删除）
            return StringResult.Ok(true)
        }

        ATassert_NoLog(
            fs.asSequence()
                .filter { it.ext in listOf(ext_mp4, ext_webp, ext_json) }
                .all { it.length > 0 }
        ) { CheckErrors.Err1120_SomeFileZeroLength }

        ATassert_NoLog(
            listOf(fs_metajson, fs_result_json, fs_ffpb_json)
                .asSequence()
                .flatten()
                .all { it.length < (appPara.sys_fsctt_sizeLMT / 2) }
        ) { CheckErrors.Err1124_FileSizeBad }

        val ms202605 = LocalDate.of(2026, 5, 1).atStartOfDay().toEpochMillis()

        fun f文件名称检查() {
            val rs: List<Boolean> = fs
                .map { sfi ->
                    when {
                        sfi.mtime >= ms202605 ->
                            parse_yid_from_filename_202509标准(sfi.path.toFile(), yvid)

                        else -> parse_yid_from_filename_2025OLDA标准(sfi.path.toFile().name, yvid)
                    }
                }

            if (rs.count { !it } > 0) {
                val msg = CheckErrors.Err1122_FilenameBad
                ATassert_NoLog(false) { msg }
            }

        }

        if (dirok && appPara.sys_allow_write_repo) {
            fdev_为过去目录生成缺失的metajson(dir, yvid = yvid)
        }

        val cnt = VFileCnt(
            mp4_download = fs.count { it.ext == ext_mp4 && !it.name.startsWith("_") },
            webp_download = fs.count { it.ext == ext_webp && !it.name.startsWith("_") },
            json = fs.count { it.ext == ext_json },
            result_json = fs_result_json.size,
            meta_json = fs_metajson.size,
            info_json = fs.count { it.ext == ext_json && it.name.endsWith(".info.json") },
        )


        /*
        为什么不能调用这个，因为目录名称可能不是最终的名称。下载过程中可能调用该函数。
         */
//        val dirparts = parse_dir_parts_from_dir_name(dir.name).NN

        /*

  注意
    失败的目录中 可能有多个其他的文件。这些文件的文件名称甚至可能是不符合特定的编码的。
    所以 对于失败的目录 其中的文件 webp info.json description 总之 非 下划线开头的 都删除！

  失败
    _result_ .json 一定有

    没有mp4
        不一定。可能有下载mp4但是没有删除。
    没有webp
        不一定 允许存在一个webp
    没有metajson
    没有infojson


 成功
    1个mp4
    1个metajson

    1个webp?
        不一定。可能有多个webp。
    有多个json文件
        1个  _result_ josn
            不一定 可能没有。
        1个 info-json
            不一定。可能有多个。以前的bug造成的。
 */

        when {
            dirok -> {
                f文件名称检查()
                cnt.apply {
                    ATassert_NoLog(result_json in 0..1) { "err21602" }
                    ATassert_NoLog(meta_json == 1) { "err21218" }
                    ATassert_NoLog(mp4_download == 1) { "err20378" }
                    ATassert_NoLog(webp_download >= 1) { "err23935" }
                    ATassert_NoLog(info_json >= 1) { "err29552" }

                }
            }

            else -> {
                cnt.apply {

                    ATassert_NoLog(result_json == 1) { "err36777" }
                    ATassert_NoLog(meta_json == 0) { "err39835" }
                    ATassert_NoLog(mp4_download == 0) { "err38582" }
                    ATassert_NoLog(webp_download == 0) { "err37736" }
                    ATassert_NoLog(info_json == 0) { "err30793" }

                }
            }
        }

        return StringResult.Ok(true)

    } catch (e: Throwable) {
        log_pg_b.log("$dir", e)
        return StringResult.Err("${e.message}")

    }

}

private fun fdev_为过去目录生成缺失的metajson(dir: File, yvid: String) {

    val meta_fname = YtbMetaJson.get_simple_metajson_fname(yvid)
    val mjfile = File(dir, meta_fname)
    if (mjfile.exists()) {
        return
    }

    val dirparts = parse_dir_parts_from_dir_name(dir.name).NN("err16362")
    ATassert_NoLog(dirparts.ok_really) { "err78968 only suuport ok dir" }

    /*
    查一下 ok目录下有info-json的个数
     */
    val ijfile = dir.listFilesAsList()
        .firstOrNull { it.name.endsWith(".info.json") }.NN("err87102")

    //生成 _simple_[xxxx].meta.json 文件
    val ytbinfojson: YtbInfoJsonJava = YtbInfoJsonJava.parse_from_ytb_infojson_file(ijfile)
    val ymj = YtbMetaJson(
        yvid = yvid,
        name = ytbinfojson.title,
        md5sum = "",
        only_audio = false,
        ytb_info_json = ytbinfojson
    )
    val jsonStr = AppConfigJson.user_json_pretty.encodeToString(ymj)

    mjfile.writeText(jsonStr)
    ATassert_NoLog(mjfile.exists()) { "err45877" }

}





