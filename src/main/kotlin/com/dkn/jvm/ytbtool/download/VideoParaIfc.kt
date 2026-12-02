package com.dkn.jvm.ytbtool.download

import androidx.compose.runtime.NoLiveLiterals
import com.dkn.common.acommon.NN
import com.dkn.common.acommon.size_1MB
import com.dkn.dkmp.ytb.YtbCtt
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.dkmp.ytb.media_min_filesize_音频视频文件最小长度
import com.dkn.jvm.dcommon.AT3
import java.io.File


interface VideoParaIfc : DownloadBaseReqIfc {


    /*
    todo 什么作用

     */
    val infos: MutableList<String>

    val yvid: String

    val channel_id: String

    /*
    就是 /takahome/cache
    是不带yid的
    video_cache_dir是其子目录
     */
    private val localCacheDirOLD: File? get() = null
    private fun localCacheDirOLD_with_id() = File(localCacheDirOLD, yvid)
    private val videoOLD_local_cache_dir get() = localCacheDirOLD_with_id()


    /*
    path内部已经有yid-subdir的部分
     */
    var _video_local_cache_dir: File


    /*
        在下载的时候 被设置的数据。
        path内部已经有yid-subdir的部分
     */
    var _remote_dir: String

//    fun remote_dir_with_id() = "$remote_dir/$yid"


    /*
    什么作用
    文件首先保存到ssh server。并在其中目录 remote-dir 中保存下载文件。
    然后拷贝到 _video_local_cache_dir
    然后拷贝到 dest_dir目录之下的特定子目录之中。
        $dest-dir/2026-10/ct-xxxxx/yyy.mp4

     */
    val dest_dir: File

    val url get() = "${YtbCtt.ytb_url_prefix_www_youtube_com_watch}?v=${yvid}"

    val uuid get() = yvid


    /*
    ？？ 什么作用 todo

     */
    val ignore_msg_dir get() = false

    /*
    ?? todo 什么作用？

     */
    val tag_audio get() = false

    val force_ipv4 get() = true


    // return "3000M"//以前是5000M 感觉太大了。
    val maxsize: String get() = maxsize_default_3G// "3000M"


    fun listSubdirFiles(): List<File> {
        return _video_local_cache_dir
            .also { dir -> assert(dir.exists() && dir.isDirectory) }
            .listFiles().NN("err98549")
            .asSequence()
            .filter { it.isFile }
            //将mp4文件排在最后面。有时候读取文件 mp4文件容易出问题，其他文件没有问题。
            .sortedBy { if (it.name.endsWith(ext_mp4)) 1 else 0 }
            .toList()
    }

    fun listSubdirMp4(): List<File> {
        val mp4ext = listOf(ext_mp4)
        val req = this
        val files_big = req.listSubdirFiles().asSequence()
            .filter { it.isFile }
            .filter { f -> f.extension in mp4ext }
            .filter { it.length() >= media_min_filesize_音频视频文件最小长度 }
            .toList()
        return files_big
    }

    fun listSubdirMp4_first() = listSubdirMp4()[0]


    val down_thumbnails get() = true


    val videoThumbnailOpt: String
        get() {
            /*
            --write-thumbnail --convert-thumbnails webp
             */
            return if (!skip_download_video && down_thumbnails) {
                "--write-thumbnail --convert-thumbnails webp  "
            } else {
                "--no-write-thumbnail "
            }
        }

    @NoLiveLiterals
    val match_filters_min_size: String?
        get() {
            /*

https://github.com/yt-dlp/yt-dlp

--match-filters "filesize_approx > 23324324324"

filesize_approx


             */
            "100M"
            "1M"
//            return "10K"
            return null

            /*
2025-10-12 20:50:18,163 DEBUG foo -- step77144 start cmd 1006 C1150448:
yt-dlp \
    --no-progress --ignore-config --continue --no-cache-dir --windows-filenames  --cookies-from-browser firefox --socket-timeout 120 --limit-rate 629K --retries 20  \
     \
     \
     --proxy "socks5://192.168.0.80:7890" \
            --part --max-filesize 3000M  --match-filter "filesize > 10K" --write-description --write-info-json   \
 --output "/media/d/takahome/cache/%(id)s/[%(playlist_index)s]-%(title).60s.[%(id)s].%(ext)s"   \
--format "bestvideo*[ext=mp4][filesize<=3000M]+bestaudio[ext=m4a][filesize<=3000M]/best[ext=mp4][filesize<=3000M]"  \
 --format-sort "res:480"  \
--write-thumbnail --convert-thumbnails webp \
            "https://www.youtube.com/watch?v=knDZKVaNt9U"
2025-10-12 20:50:28,361 DEBUG foo -- step51514 end cmd 1006 C1150448:
========== rcode:
0
========== out:
Extracting cookies from firefox
Extracted 161 cookies from firefox
[youtube] Extracting URL: https://www.youtube.com/watch?v=knDZKVaNt9U
[youtube] knDZKVaNt9U: Downloading webpage
[youtube] knDZKVaNt9U: Downloading tv client config
[youtube] knDZKVaNt9U: Downloading tv player API JSON
[youtube] knDZKVaNt9U: Downloading web safari player API JSON
[youtube] knDZKVaNt9U: Downloading player 0004de42-com.takahome.installer.main
[youtube] knDZKVaNt9U: Downloading m3u8 information
[info] knDZKVaNt9U: Downloading 1 format(s): 397+140
[download] 【4k】客室乗務員の魅力的な瞬間 | Captivating Moments of Flight Attendants | 매력적인 승무원의 순간 | 空姐的迷人瞬间 does not pass filter (filesize > 10K), skipping ..

             */
        }

    val video_etc_opt: String
        get() {
            /*

20260325 增加两个选项

    # Remove "formats" field from the infojson by setting it to an empty string
    # 这个参数的意义是将输出json中的formats字段设置为空字符串。
    $ yt-dlp --parse-metadata "video::(?P<formats>)" --write-info-json

    这个没有加入。因为容易导致title的内容变化。
        # Replace all spaces and "_" in title and uploader with a `-`
        $ yt-dlp --replace-in-metadata "title,uploader" "[ _]" "-"

20260719 增加参数 --force-ipv4

--pretty-pages：强制将写入的 JSON 文件进行缩进和换行格式化（Pretty-print）。
    可以让info-json文件保存的时候pretty format 似乎是不行的。最后使用jq完成转换格式。

             */

            return """

--part \
${(if (match_filters_min_size != null) """ --match-filters "filesize > $match_filters_min_size" """ else "")}  \
${(if (!skip_download_video) "--write-description " else "")} \
${(if (!skip_download_video) """  --parse-metadata "video::(?P<formats>)"  --write-info-json  """ else "")} \
${(if (skip_download_video && dump_json) "--dump-json  " else "")} \
${if (force_ipv4) """ --force-ipv4  """ else ""} \
--max-filesize $maxsize 

                
            """.trimIndent().trim()


        }

    val ytb_resolution: String// get() //= "480"

    //    --format-sort "{FMS}"
    val video_format_sort_opt
        get() = """ --format-sort "res:$ytb_resolution" """


    val video_output_opt_FileNameTemplate: String
        get() {

            val output_文件名模板_fname_tpl: String = run {
                /*

                进阶技巧

                多 URL 批量下载时，建议在 -o 模板里加 %(id)s 或 %(title)s，避免重名覆盖。

                安全文件名（避免特殊字符报错）：
                yt-dlp -o "%(id)s/%(title).200B.%(ext)s"
                → .200B 表示标题最多 200 字节。

                202411改成下面的形式看看
                val output_文件名模板_fname_tpl get() = "[%(playlist_index)s]-%(title).70s[%(id)s].%(ext)s"


                20250906 改成如下的形式
                val output_文件名模板_fname_tpl get() = "%(id)s/[%(playlist_index)s]-%(title).120B.[%(id)s].%(ext)s"
                上面的形式使用.80B的格式定义方法，似乎存在问题。会产生一些非法的文件名称，导致文件无法读出。
                后来改成.70s的限定形式。

                20260324 增加 %(resolution)s 部分
                相当于在title后面附加了一部分。

                [NA]_tt-xxxxxxxx_s-123x345_[xxxxxxx].mp4
                可以将title中所有的_全部替换为-
                yt-dlp --output "%(title|replace([ _], -))s.%(ext)s" "URL"

                id部分不能替换。此处还是绝对保持原来数据最好。


                //           yt-dlp -o "%(id)s/%(title).200B.%(ext)s"

                yt-dlp -o "%(title)s_%(resolution)s.%(ext)s" "视频URL"

                s-%(resolution)s


                注意 在模板中写了 subdir=yid
                所有的相关下载文件都在 cache-dir/yid/ 目录之下

                &replace( ,-)&replace(_,-)


                https://www.youtube.com/watch?v=ZUgU0SbTf94

                这些写法都有问题

                yt-dlp --get-filename -o "%(title&re_replace('[_ ]', '-'))s.60s" https://www.youtube.com/watch?v=ZUgU0SbTf94
                yt-dlp --get-filename -o '%(title&re_replace("[_ ]", "-"))s.60s' https://www.youtube.com/watch?v=ZUgU0SbTf94


                yt-dlp --restrict-filenames -o '%(title&replace("_", "-"))s.60s' https://www.youtube.com/watch?v=ZUgU0SbTf94

                yt-dlp --get-filename -o '%(title&re_replace("[ _]", "-")).60s' https://www.youtube.com/watch?v=ZUgU0SbTf94

                yt-dlp --get-filename -o '%(title&replace(" ", "-")&replace("_", "-")).60s' https://www.youtube.com/watch?v=ZUgU0SbTf94

                yt-dlp --restrict-filenames -o '%(title&replace("_", "-"))s.60s' https://www.youtube.com/watch?v=ZUgU0SbTf94

                yt-dlp \
                --restrict-filenames \
                --replace-in-metadata title "_" "-" \
                -o "%(title).60s.%(ext)s" \
                https://www.youtube.com/watch?v=ZUgU0SbTf94

                yt-dlp --get-filename -o "%(title)s" https://www.youtube.com/watch?v=ZUgU0SbTf94


                %(upload_date)s

                 */

                val v1 = "%(id)s" +
                        "/" +
                        "[%(playlist_index)s]_%(title)s.60s.[%(id)s].%(ext)s"


                val v2 = "%(id)s" +
                        "/" +
                        "tt-%(title).60s_s-%(resolution)s_[%(id)s].%(ext)s"

                /*
                原来是60s 后来有些文件保存中出现错误
                Cannot write video metadata to JSON file
                尝试改为更短一些 看是否能改善这个错误的出现

                yt-dlp --output参数 为了防止文件超出linux限制 如何限制title的长度？

                一般不会造成 Unicode 编码损坏。%(title).200B 的目的就是让 yt-dlp 按 bytes 限制字段长度；官方 FAQ 也明确推荐这种写法来处理文件名长度限制。

                这个长度设置，还要考虑到给附加扩展名提供冗余。
                比如mp4文件 可能产生
                    tt-xxx[yyyy].mp4.ffpb.json
                    tt-xxx[yyyy].description
                    等等


                 */
                val titleLMT = 50

                /*
                v3增加 channel-id upload-date
                增加 au 用来作为 audio下载类型的标记

                 */
                val v4 = "%(id)s" + //这是用id作为子目录名称
                        "/" +
                        //下面开始是文件名称 title中应该替换 _[] 这3个字符
                        "tt-%(title).${titleLMT}s_" +
                        (if (tag_audio) "au_" else "") +
                        "s-%(resolution)s_" +
                        "ud-%(upload_date)s" +
                        //这是用来分开后续的id部分的关键词
                        "_E_" +
                        "[%(channel_id)s]" +
                        "[%(id)s]" +
                        ".%(ext)s"

                /*
                增加 filename_title
                 */

                val idpart = when {
                    true -> {
                        //以前还包括id作为子目录名称.现在将这个功能改动到其他部分。此处不再写id的部分。
                        ""
                    }

                    false -> {
                        "%(id)s/"
                    }

                    else -> {
                        AT3.never()
                    }
                }

                val v5 = idpart +
                        //下面开始是文件名称 title中应该替换 _[] 这3个字符
                        "tt-%(filename_title).${titleLMT}s_" +
                        (if (tag_audio) "au_" else "") +
                        "s-%(resolution)s_" +
                        "ud-%(upload_date)s" +
                        //这是用来分开后续的id部分的终止符
                        "_E_" +
                        "[%(channel_id)s]" +
                        "[%(id)s]" +
                        ".%(ext)s"

                v5
            }

            return when {
                !skip_download_video -> {
                    val VER = 3
                    when (VER) {
                        3 -> {
                            /*

                            filename_title 去掉占用4个字节的所有字符

                            yt-dlp \
                            --parse-metadata "%(title)s:%(filename_title)s" \
                            --replace-in-metadata filename_title '[\[\]_]' '-' \
                            --replace-in-metadata filename_title '[\U00010000-\U0010FFFF]' '' \
                            -o '%(filename_title).50s.%(ext)s' \
                            --write-info-json \
                            URL

                            ytdlp 能夠在參數中 將 filename_title 調用strip去掉空格嗎
                            可以。yt-dlp 的 --replace-in-metadata 可以用正則表達式實現 strip() 的效果，也就是去掉 filename_title 兩端的空白。
                            --replace-in-metadata filename_title '^\s+|\s+$' '' \

                            */

                            """
                                    \
                                    --parse-metadata "%(title)s:%(filename_title)s" \
                                    --replace-in-metadata "filename_title" '[\[\]_]' '-' \
                                    --replace-in-metadata "filename_title" '[\-]+' '-' \
                                    --replace-in-metadata "filename_title" '[\U00010000-\U0010FFFF]' '' \
                                    --replace-in-metadata "filename_title" '^\s+|\s+$' '' \
                                    \
                                    --output "${_remote_dir}/${output_文件名模板_fname_tpl}"
                                        
                                    """.trimIndent().trim().trimRightBackSlash()

                        }

                        2 -> {

                            //--restrict-filenames \ 这个是替换名称中的空格？我无所谓的空格的。这个选项不要打开，会仅仅保留ascii字符。
                            /*
                            yt-dlp --replace-in-metadata "title" "\[" ""

                            可以同时写多个
                            yt-dlp \
                              --replace-in-metadata "title" "😀" "" \
                              --replace-in-metadata "title" "🚀" "" \
                              --replace-in-metadata "title" "｜" "|" \
  ...

                            支持正则表达式的 python regex
                            yt-dlp --replace-in-metadata "title" "[\[\]]" ""

                            可以，用 regex 的 character class：

                            yt-dlp --replace-in-metadata "title" '[\[\]_]' ''

                             */

                            """
                                    --replace-in-metadata "title" "[\[\]_]" "-" \
                                    --output "${_remote_dir}/${output_文件名模板_fname_tpl}"
                                        
                                    """.trimIndent().trim()

                        }

                        else -> {
                            """ --output "${_remote_dir}/${output_文件名模板_fname_tpl}"  """

                        }
                    }
                }

                else -> ""
            }
        }


    val video_format_opt: String
        get() {

            val FA = "bestvideo+bestaudio/best"
            val FB = "bestvideo[height<=?1080]+bestaudio/best"
            val FC = "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"
            val FD = "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"

//        # 目前的FH的这种LS的condition 可以保证下载的文件不会太大 但是 也可能因为size的限制而下载较低分辨率的文件
//                maxsize = req.down_maxsize_lmt

            val LS = "[filesize<=${maxsize}]"
//        FH = f"bestvideo*[ext=mp4]{LS}+bestaudio[ext=m4a]{LS}/best[ext=mp4]{LS}/bestvideo*{LS}+bestaudio{LS}/best{LS}"
//        # FI只下载mp4 m4a两种格式的文件 最终会合并到mp4文件
            val FI = "bestvideo*[ext=mp4]${LS}+bestaudio[ext=m4a]${LS}/best[ext=mp4]${LS}"

            val FJ_Audio = "bestaudio[ext=m4a]${LS}"

//            --format "{fmt}"
            val fmt = if (!tag_audio) """--format "$FI" """ else """--format "$FJ_Audio" """
            return if (!skip_download_video) fmt else ""

        }

    val video_cmd_: String
        get() {
            //这个顺序有讲究。 etc-opt thumbnail-opt 都不会被trim掉。所以放在第一和最后位置。
            return """
$video_etc_opt \
$video_output_opt_FileNameTemplate \
$video_format_opt \
$video_format_sort_opt \
$videoThumbnailOpt
            
        """.trimIndent().trim().trimRightBackSlash()

        }

    /*
    -o --output
    -f --format
    -S --format-sort
     */

    companion object {

        var v下载期间校验ffmpeg的文件大小上限 = run {
            /*
            这个设置似乎没必要太大 因为校验是比较需要时间计算的。
        //用ffmpeg检验mp4数据文件是否正常 检查大型文件过于耗时。暂时关闭。
        // 也许可以限制在对100M以下的文件进行。对于超过这个size的文件跳过校验。

             */
            size_1MB * 300
        }

        val maxsize_default_3G = "3000M"
        val maxsize_lmt_1G = "1024M"
        val maxsize_lmt_5G = "5000M"
        val Resolution_default_480 = "480"

    }


}

fun String.trimRightBackSlash(): String {
    // trailing = 尾部 / 末尾。
    return this.trim().trimEnd('\\')
}

/*

简单来说，--restrict-filenames 是 yt-dlp 的一个**“安全命名”**开关。它的核心作用是：把文件名中可能引起系统报错、脚本断开或特殊字符冲突的部分，全部强制替换为最稳健的格式。

当你开启这个参数时，yt-dlp 会对文件名执行以下操作：
1. 它具体做了什么？
    空格变下划线： 所有的空格（ ）都会被替换为下划线（_）。
    删除特殊字符： 移除所有非 ASCII 字符（如中文、日文、表情符号等）以及 Linux/Windows 下敏感的符号（如 &, (, ), ', ", ;, # 等）。
    统一编码： 只保留字母、数字、点（.）、下划线（_）和横杠（-）。



 */