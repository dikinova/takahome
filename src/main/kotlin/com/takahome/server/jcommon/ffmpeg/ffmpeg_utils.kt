package com.takahome.server.jcommon.ffmpeg

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.printLines
import com.dkn.dkmp.ytb.ext_mp4
import com.dkn.jvm.bcommon.*
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.jvm.server.process.ProcessResult
import com.dkn.jvm.ytbtool.download.cmdRunnerDefault
import com.takahome.server.jcommon.TakaServerLogEvent
import org.slf4j.spi.LoggingEventBuilder
import java.io.File

val ext_mp3 = "mp3"
val ext_m4a = "m4a"

data class SimpleFFmpegLoudnormParas(
    val input_i: String,
    val input_tp: String,
    val input_lra: String,
    val input_thresh: String,
    val target_offset: String,
) {
    /*
    "input_i" : "-27.53",
    "input_tp" : "-5.32",
    "input_lra" : "6.70",
    "input_thresh" : "-38.00",
    "target_offset" : "3.47"
 */

    fun to_measured_str(): String {

        val paa = "loudnorm=${FFMpegUtils.LoudNormPara}"
        val pab = "linear=true:print_format=summary"

//        -af loudnorm=I=-23:TP=-2:LRA=11:
        //        measured_I=-27.53:
        //        measured_TP=-5.32:
        //        measured_LRA=6.70:
        //        measured_thresh=-38.00:
        //        offset=3.47:
        //        linear=true:print_format=summary \

        val mi = "measured_I=$input_i"
        val mtp = "measured_TP=$input_tp"
        val mlra = "measured_LRA=$input_lra"
        val mthresh = "measured_thresh=$input_thresh"
        val moffset = "offset=$target_offset"

        val s = listOf(paa, mi, mtp, mlra, mthresh, moffset, pab).joinToString(":")

        return s

    }

    companion object {

    }
}

fun main() {
    _f_test_loudnorm_音频响度规范化()
}


data class MediaStreamDurationInfo(
    // 从0开始的编号
    val idx: Int,
    // audio video
    val title: String,
    //单位是秒
    val duration: Double,

    val width: Int = -1,
    val height: Int = -1,
)


class FFMpegUtils {

    companion object {
        /*

        注意这个程序中，命令之后要sleep=300ms左右。这是不知为何偶然出现的找不到文件的问题。
        可能是不同进程所看到的文件不同？具体原因未知。
        最后已经定位到问题。是 FileUtils.copyFile造成的mtime过小的问题，从而触发tmpfile的提前删除。

         */

        val KeyLoudnorm = "Parsed_loudnorm"

        fun run_process_b(
            cmd: String,
            verbose: Boolean = true,
            sleepAfter: Long = 500,
            logFile: File? = null,
        ): ProcessResult {
            return cmdRunnerDefault.run_process_b(
                cmd = cmd,
                verbose = verbose,
                sleepAfter = sleepAfter,
                logFile = logFile,
            ).also { pr: ProcessResult ->
                if (!(pr.code_ok)) {
                    if (verbose) {
                        appLogger.info("warn67182 ${pr.stderr.take(500)}")
                    }
                    AT2.recordCnt(TakaServerLogEvent.v2143_JkjFFmpegError).log_info()
                }
            }
        }


        fun convert_audio_to_mp4(
            inputfile: File,
            pic: File,
            outputfile: File,
            res: String = "854x480",
        ): ProcessResult? {

            /*

            同时会设置视频的分辨率，生成h264编码的视频，音频数据重新编码。

can I combine an audio track with a still image into an MP4 video using ffmpeg?

can I explicitly set the output video resolution with some option?

ffmpeg -loop 1 -i image.jpg -i audio.mp3 \
  -c:v libx264 -tune stillimage -c:a aac -b:a 192k \
  -pix_fmt yuv420p -shortest -s 1280x720 output.mp4

Explanation:
-loop 1 → loop the image so it lasts as long as the audio.
-i image.jpg → input image.
-i audio.mp3 → input MP3 file.
-c:v libx264 → encode video with H.264 (needed for MP4).
-tune stillimage → optimize settings for static images.
-c:a aac -b:a 192k → encode audio as AAC (MP4 standard).
-pix_fmt yuv420p → ensure compatibility with most players.
-shortest → stop when the shorter input ends (so video ends with the audio).


       */
            assert(inputfile.exists() && pic.exists() && outputfile.exists().not())

            val cmd = """
            #合并jpg和audio 生成mp4文件
            ffmpeg -loop 1 -i "$pic" -i "$inputfile" \
              -c:v libx264 -tune stillimage $AudioEncoded128 \
              -pix_fmt yuv420p -shortest -s $res \
              "$outputfile"       
                   
            """.trimIndent()

            val prcs = run_process_b(cmd)

            assert(prcs.code == 0) { "err35992 err:${prcs.stderr}" }
            assert(outputfile.exists()) { "err69700 $outputfile" }

            return prcs.drop_on_failure()

        }

        fun f_check_检查视频文件是否格式正常_simple_a(file: File): String? {
            /*
            这个函数 并没有充分的验证过。
            如果格式和数据都正常，返回null
            如果数据有错误 返回错误信息

             */

            assert(file.isFile && file.name.endsWith(ext_mp4))

            log2_debug("step40011 ffmpeg start check video file. file:$file ")

            val cmd = """
                ffmpeg -v error -i "$file" -f null -
                
            """.trimIndent()
            val cp = run_process_b(cmd)
            val ok = cp.stderr.trim().isEmpty()

            log2_debug("step85888 ffmpeg end check video file. ok:$ok, file:$file ")

            return if (ok) null else cp.stderr

        }

        /*



         */

        val FMP4_mime_2026a = """ video/mp4; codecs="avc1.42C01E,mp4a.40.2" """.trim()

        fun f转换为FMP4格式2026A(inputfile: File, outputfile: File): ProcessResult? {

            /*

            对应的mime
        const mime = 'video/mp4; codecs="avc1.42C01E,mp4a.40.2"';


ffmpeg -i input.mp4 \
-c:v libx264 \
-profile:v baseline \
-level:v 3.0 \
-x264-params "level=30:constraint=0xC0" \
-pix_fmt yuv420p \
-c:a aac \
-b:a 128k \
-movflags +frag_keyframe+empty_moov+default_base_moof \
output.mp4


如果我仅仅需要用ffmpeg将mp4文件转换位fmp4格式 而不需要重新对视频和音频编码 应该如何写命令

ffmpeg -i input.mp4 \
-c copy \
-movflags +frag_keyframe+empty_moov+default_base_moof \
output.mp4


            */


            assert(inputfile.exists())
            assert(!(outputfile.exists()))

            val cmd重新特定mime的编码 = """
                
ffmpeg -i "$inputfile" \
-c:v libx264 \
-profile:v baseline \
-level:v 3.0 \
-x264-params "level=30:constraint=0xC0" \
-pix_fmt yuv420p \
-c:a aac \
-b:a 128k \
-movflags +frag_keyframe+empty_moov+default_base_moof \
"$outputfile"
                        
                    
                """.trimIndent()

            //这是不需要重新编码的 仅仅文件格式上转换一下
            val cmd = """
                
ffmpeg -i "$inputfile" \
-c copy \
-movflags +frag_keyframe+empty_moov+default_base_moof \
"$outputfile"
                        
                    
                """.trimIndent()

            val prcs = run_process_b(cmd)

            loga_warn(prcs.code == 0) { "err19150 err:${prcs.stderr}" }

            return prcs.drop_on_failure()
        }


        fun f生成mpd文件m4s文件2026A(
            inputfile: File,
            outfile: File,
            onlyAudio: Boolean = false
        ): ProcessResult? {

            /*

写ffmpeg命令
在 inputfile同样的目录下生成mpd以及m4s文件
数据copy即可

ffmpeg -i "/path/to/inputfile.mp4" \
  -c copy \
  -f dash \
  -seg_duration 4 \
  -use_template 1 \
  -use_timeline 1 \
  "/path/to/inputfile.mpd"

            */


            assert(inputfile.exists()) { "err24432 file not exists. $inputfile" }
            assert(outfile.name.endsWith(".mpd"))

//            val outputfile = File(inputfile.parentFile, outputname)

            val cmd10 = """
                
ffmpeg -i "$inputfile" \
  -c copy \
  -f dash \
  -seg_duration 4 \
  -use_template 1 \
  -use_timeline 1 \
"$outfile"
                        
                    
                """.trimIndent()

            val cmd33_video = $$"""
                
height=$(ffprobe -v error \
  -select_streams v:0 \
  -show_entries stream=height \
  -of csv=p=0 \
  "$$inputfile")

# 没有视频流，或者无法获取分辨率时，按 360p 处理
if [[ -z "$height" ]]; then
    height=360
fi

if (( height <= 480 )); then
    seg_duration=4
elif (( height <= 720 )); then
    seg_duration=3
elif (( height <= 1080 )); then
    seg_duration=2
elif (( height <= 1440 )); then
    seg_duration=1
else
    seg_duration=3
fi

ffmpeg -i "$$inputfile" \
  -c copy \
  -f dash \
  -seg_duration "$seg_duration" \
  -use_template 1 \
  -use_timeline 1 \
  "$$outfile"          
                
            """.trimIndent()


            val cmd44_onlyaudio = """
                
ffmpeg -i "$inputfile" \
  -map 0:a:0 \
  -c copy \
  -f dash \
  -seg_duration 6 \
  -use_template 1 \
  -use_timeline 1 \
  "$outfile"             
                
            """.trimIndent()

            val cmd55_onlyaudio = run {
                //这个会编码视频 速度很慢
                """
                
ffmpeg -i "$inputfile" \
  -map 0:v:0 \
  -map 0:a:0 \
  -c:v libx264 \
  -vf "scale=16:16" \
  -r 1 \
  -b:v 1k \
  -preset ultrafast \
  -c:a copy \
  -f dash \
  -seg_duration 6 \
  -use_template 1 \
  -use_timeline 1 \
  "$outfile"    
                
                
            """.trimIndent()
            }

            val cmd = if (!onlyAudio) cmd33_video else cmd44_onlyaudio
            val prcs = run_process_b(cmd)
            loga_warn(prcs.code == 0) { "err97533 err:${prcs.stderr}" }
            return prcs.drop_on_failure()


        }


        fun f转换为FMP4格式(inputfile: File, outputfile: File): ProcessResult? {

            /*

            ffmpeg -i butterfly.mp4 \
            -c copy \
            -movflags +frag_keyframe+empty_moov+default_base_moof \
            butterfly_a.mp4


            */


            assert(inputfile.exists())
            assert(!(outputfile.exists()))

            val cmd = """
                
                ffmpeg -i "$inputfile" \
                -c copy \
                -movflags +frag_keyframe+empty_moov+default_base_moof \
                "$outputfile"
                    
                """.trimIndent()

            val prcs = run_process_b(cmd)

            loga_warn(prcs.code == 0) { "err19150 err:${prcs.stderr}" }

            return prcs.drop_on_failure()


        }

        fun ffprobe_stream_duration_info(inputfile: File, get_res: Boolean = true): List<MediaStreamDurationInfo> {
            /*

获得mp4文件的分辨率 width height
ffprobe -i input.mp4 -show_entries stream=index,codec_type,duration -v quiet -of csv=p=0

0,video,130.12
1,audio,129.99

[MediaFileInfo(idx=0, title=audio, duration=285.131857)]

ffprobe -v error -select_streams v:0 -show_entries stream=width,height -of csv=p=0 input.mp4

1920,1080

             */
            assert(inputfile.exists())

            val (width, height) = run {
                if (get_res) {

                    val cmd = """
                    
ffprobe -v error -select_streams v:0 -show_entries stream=width,height -of csv=p=0 "$inputfile"
                
            """.trimIndent()

                    val prcs = run_process_b(cmd, verbose = false, sleepAfter = 100)
                    assert(prcs.code == 0) { "err78999 err:${prcs.stderr}" }

                    assert(prcs.stdout.trim().split(",").size == 2) {
                        "err20451 bad. cmd:$cmd \n${prcs.stdout}"
                    }
                    val (ws, hs) = prcs.stdout.trim().split(",")

                    assert(ws.toInt() > 0 && hs.toInt() > 0) { "err69471" }

                    Pair(ws.toInt(), hs.toInt())
                } else {
                    Pair(0, 0)
                }
            }


            val cmd = """
ffprobe -i "$inputfile" -show_entries stream=index,codec_type,duration -v quiet -of csv=p=0
                
            """.trimIndent()

            val prcs = run_process_b(cmd, verbose = false, sleepAfter = 100)
            assert(prcs.code == 0) { "err58343 err:${prcs.stderr}" }

            return prcs.stdout.trim()
                .lines()
                .map { ln ->
                    val (i, v, d) = ln.split(",")
                    assert(v in listOf("video", "audio")) { "err46302 $ln" }
                    MediaStreamDurationInfo(
                        idx = i.toInt(),
                        title = v,
                        duration = d.toDouble(),
                        width = width,
                        height = height,
                    )
                }

        }


        fun ffprobe_info_json_str(file: File): String {

            ATAssert(file.exists() && file.name.endsWith(ext_mp4))

            val cmd = """
                ffprobe -v quiet -print_format json -show_format -show_streams "$file"
            """.trimIndent()

            val prcs = run_process_b(cmd, verbose = false, sleepAfter = 100)
            ATAssert(prcs.code == 0) { "err17322 err:${prcs.stderr}" }

            return prcs.stdout
        }


        fun f将音频的倍率增加(inputfile: File, outputfile: File, ratio: Double): ProcessResult? {
            /*
            inputfile can be mp3 or m4a.
            outputfile must be m4a.

    ffmpeg -i input.m4a -vn -filter:a "atempo=1.5" -c:a aac output.m4a

             */

            assert(inputfile.exists() && outputfile.exists().not())
            assert(outputfile.extension == ext_m4a) { "err43823" }
            assert(ratio in 1.0..2.0)
            val rstr = "%.2f".format(ratio)

            val version = 1

            val cmd = when {
                false && ratio <= 1.1 -> {
                    """
                        
                    """.trimIndent()
                }

                version == 1 -> {
                    val cmd = """
                        
                ffmpeg -i "$inputfile" \
                    -vn -filter:a "atempo=$rstr" \
                    $AudioEncoded128 \
                    "$outputfile"
                
            """.trimIndent()
                    cmd
                }

                version == 2 -> {

                    val cmd = """
                        

            
                
            """.trimIndent()
                    cmd
                }


                else -> AT3.never()
            }

            val prcs = run_process_b(cmd)
            loga_warn(prcs.code == 0) { "err21891 err:${prcs.stderr}" }
            return prcs.drop_on_failure()
        }

        fun f将视频的倍率增加(inputfile: File, outputfile: File, ratio: Double): ProcessResult? {
            /*
            必须是mp4文件格式。

```bash
ffmpeg -i input.mp4 -filter_complex "[0:v]setpts=PTS/1.5[v];[0:a]atempo=1.5[a]" -map "[v]" -map "[a]" output.mp4
```

解释：

* `[0:v]setpts=PTS/1.5[v]` → 视频时长缩短为原来的 2/3，即 1.5 倍速。
* `[0:a]atempo=1.5[a]` → 音频加速为 1.5 倍速。
* `-map "[v]" -map "[a]"` → 输出时指定处理后的视频和音频流。

⚠️ 注意：

* `atempo` 支持的范围是 **0.5 到 2.0**，所以 1.5 是可以的；如果你要更大（比如 3.0 倍速），要多次串联，例如 `atempo=2.0,atempo=1.5`。
* 如果只想调整视频速度，不管音频，可以只写 `-vf "setpts=PTS/1.5"`。


ffmpeg -i input.mp4
    -filter_complex "[0:v]setpts=PTS/1.5[v];[0:a]atempo=1.5[a]" \
    -map "[v]" -map "[a]" \
    output.mp4


             */


            /*

20250928 增加了调整倍率和调整分辨率同时运行的功能。


使用filter_complex调整倍速和分辨率的时候，能否设置为在854x480 并且保持原始分辨率，在两侧在必要时用黑色填补呢


使用filter_complex调整倍速和分辨率的时候，能否设置为在854x480 并且保持原始分辨率，在两侧在必要时用黑色填补呢

ffmpeg -i input.mp4 -filter_complex \
"[0:v]setpts=PTS/1.5,scale=854:480:force_original_aspect_ratio=decrease,\
pad=854:480:(ow-iw)/2:(oh-ih)/2:black[v]; \
 [0:a]atempo=1.5[a]" \
-map "[v]" -map "[a]" -c:v libx264 -c:a aac output.mp4

解释：

setpts=PTS/1.5 → 视频加速 1.5 倍。

scale=854:480:force_original_aspect_ratio=decrease

把视频缩放到 不超过 854×480 的范围；

保持原始宽高比，不会被拉伸。

pad=854:480:(ow-iw)/2:(oh-ih)/2:black

把缩放后的图像放到 854×480 的画布上；

(ow-iw)/2 和 (oh-ih)/2 保证居中；

缺的部分用黑色填充。

[0:a]atempo=1.5 → 音频加快 1.5 倍。



             */



            assert(inputfile.exists() && outputfile.exists().not())
            assert(ratio in 1.0..2.0)
            val rstr = "%.2f".format(ratio)

            val version = 1

            val cmd = when {
                false && ratio <= 1.1 -> {
                    """
                ffmpeg -i "$inputfile" \
                    -c copy \
                    "$outputfile"                        
                        
                    """.trimIndent()
                }

                version == 1 -> {
                    val cmd = """
                
                ffmpeg -i "$inputfile" \
                    -filter_complex "[0:v]setpts=PTS/${rstr}[v];[0:a]atempo=${rstr}[a]" \
                    -map "[v]" -map "[a]" \
                    "$outputfile"
                
            """.trimIndent()
                    cmd
                }

                version == 2 -> {

                    val cmd = """
                        
                ffmpeg -i "$inputfile" -filter_complex \
                    "[0:v]setpts=PTS/${rstr},scale=854:480:force_original_aspect_ratio=decrease,\
                    pad=854:480:(ow-iw)/2:(oh-ih)/2:black[v]; \
                     [0:a]atempo=${rstr}[a]" \
                    -map "[v]" -map "[a]" \
                    -c:v libx264 \
                    $AudioEncoded128 \
                    "$outputfile"                       
                
            """.trimIndent()
                    cmd
                }


                else -> AT3.never()
            }

            val prcs = run_process_b(cmd)
            loga_warn(prcs.code == 0) { "err21891 err:${prcs.stderr}" }
            return prcs.drop_on_failure()

        }


        fun f将视频按照时间截取(
            input_file: File, output_file: File,
            trim_start: Long = 0,
            trim_duration: Long,
        ): ProcessResult? {
            /*
            这个格式似乎跟outputfile的扩展名称无关？

            使用秒数表示时间
            ffmpeg -i input.mp4 -t 1800 -c copy output.mp4

            将某个文件 截取一段 生成新的文件 视频与音频数据都直接拷贝 不用转码或者其他处理
            start应该是0开始？

            file, start,end outputfile

            -c:v copy -c:a copy

             */
//            assert(trim_duration > 1)
            assert(input_file.exists()) { "err74041" }
            assert(output_file.exists().not()) { "err43579" }
            assert(trim_duration > 1) { "err84466 $trim_duration" }

            val cmd = """
                ffmpeg -i "${input_file.absolutePath}" -ss $trim_start -t $trim_duration -c copy "${output_file.absolutePath}"
                
            """.trimIndent()

            val prcs = run_process_b(cmd)

            loga_warn(prcs.code == 0) { "err53735 err:${prcs.stderr}" }
            loga_warn(output_file.exists()) { "err31918 $output_file" }

            return prcs.drop_on_failure()

        }

        fun f_concat简单合并多个参数格式完全一致的m4a文件(
            input_files: List<File>,
            output_file: File,
            logeb: LoggingEventBuilder? = null,
        ): ProcessResult? {

            /*
            可以合并mp4文件 m4a文件 or mp3文件。
            输入文件和输出文件必须是同一个类型。扩展名保持一致。

file '/path/to/video1.mp4'
file '/path/to/video2.mp4'
file '/path/to/video3.mp4'

ffmpeg -f concat -safe 0 -i list.txt -c copy output.mp4

             */
            assert(input_files.isNotEmpty())
            assert(output_file.exists().not())

            val prcs = tmp_file().delete_finally { tmpf_a ->

                log2_debug("step73059 join files. ${input_files.map { it.absolutePath }.printLines()}")

                val ctt = input_files.map { "file '${it.absolutePath}'" }.joinToString(separator = "\n")
                tmpf_a.writeText(ctt)
                sleep_milliseconds(300)

                val cmd = """
                    ffmpeg -n -f concat -safe 0 -i "$tmpf_a" -c copy "$output_file"
                    
                """.trimIndent()

                val prcs = run_process_b(cmd)

                assert(prcs.code == 0) { "err71327 err:${prcs.stderr}" }
                sleep_milliseconds(300)

                prcs


            }

            logeb?.log("step67145 ffmpeg join end. ok:${prcs.code == 0} output:$output_file")

            return prcs.drop_on_failure()// if (prcs.code_ok) prcs else null


        }


        fun f_mp4_视频规范化为480p_av1_音频不变_不填充(
            inputfile: File,
            outputfile: File,
            res: Int? = null,
            logFile: File? = null,
        ): ProcessResult? {
            /*

如果希望将视频的画面比率保持不变，但是，较低分辨率的维度（高或者宽）的分辨率降低到480 应该如何写

ffmpeg -i input.mp4 -vf "scale=w=854:h=840:force_original_aspect_ratio=decrease" \
-c:v libx264 -preset medium -crf 23 \
-c:a aac -b:a 128k -ar 44100 -ac 2 \
output.mp4


-c:v libx264 -crf 23 \
-c:a aac -b:a 128k \




             */
            require(inputfile.exists())
            require(!(outputfile.exists()))


            val cmdV2 = run {
                /*

AV1 的 CRF 数值越小：
CRF 24 → 质量高，文件大
CRF 28 → 较高质量
CRF 30 → 推荐起点
CRF 32 → 较小
CRF 35 → 更小，但画质明显下降

SVT-AV1：
preset 越小 → 编码慢，压缩效率更好
preset 越大 → 编码快，压缩效率稍差

preset 4 → 质量/压缩率好，慢
preset 6 → ⭐ 平衡
preset 8 → 快
preset 10 → 很快，但压缩效率下降

用于web/shaka
-movflags +faststart

音频方面，ytb提供的音频已经很好。大概是20KB/s的数据。似乎没有什么问题。保持不变即可。
-c:a copy      音频直接复制，不重新编码
    音频不重新编码 也是考虑到减少一个内容，可以提高程序运行的稳定性。

为了网络播放

ffmpeg -i input.mp4 \
  -vf "scale='if(gt(iw,ih),-2,min(480,ih))':'if(gt(iw,ih),min(480,iw),-2)'" \
  -c:v libsvtav1 \
  -preset 6 \
  -crf 34 \
  -pix_fmt yuv420p \
  -c:a aac \
  -b:a 64k \
  -movflags +faststart \
  output.mp4

如果希望控制 bit rate在某个范围内
  -b:v 200k \
  -preset 6 \
  -pix_fmt yuv420p \
  -c:a aac \
  -b:a 64k \
  output.mp4


                 */

                """
                
ffmpeg \
-hide_banner -loglevel warning \
-i "$inputfile" \
${VFScaleKeepRatioV1(res)} \
-c:v libsvtav1 \
-b:v 200k \
-preset 6 \
-pix_fmt yuv420p \
${AudioEncoded096} \
-movflags +faststart \
"$outputfile"      
                
            """.trimIndent().trim()
            }

            val cmd: String = cmdV2

            val prcs = run_process_b(
                cmd = cmd,
                logFile = logFile,
            )

            loga_warn(prcs.code == 0) {
                """
err89445 
$cmd

std-err:
${prcs.stderr}

--

                   """.trimIndent().trim()
            }

            return prcs.drop_on_failure()

        }

        fun f_mp4_视频规范化为H264_480p_音频不变_不填充(
            inputfile: File,
            outputfile: File,
            res: Int? = null,
        ): ProcessResult? {
            /*

如果希望将视频的画面比率保持不变，但是，较低分辨率的维度（高或者宽）的分辨率降低到480 应该如何写

ffmpeg -i input.mp4 -vf "scale=w=854:h=840:force_original_aspect_ratio=decrease" \
-c:v libx264 -preset medium -crf 23 \
-c:a aac -b:a 128k -ar 44100 -ac 2 \
output.mp4


-c:v libx264 -crf 23 \
-c:a aac -b:a 128k \




             */
            require(inputfile.exists())
            require(!(outputfile.exists()))

            val cmdV1 = """
                
ffmpeg -i "$inputfile" \
${VFScaleKeepRatioV1(res)} \
-c:v libx264 -preset medium -crf 23 \
$AudioEncoded096 \
"$outputfile"
                    
                """.trimIndent().trim()

            val cmdV2 = run {
                /*
-preset	medium	編碼速度/壓縮率平衡
-pix_fmt	yuv420p	播放兼容性最好

音频方面，ytb提供的音频已经很好。大概是20KB/s的数据。似乎没有什么问题。保持不变即可。
-c:a copy      音频直接复制，不重新编码

                 */

                """
                
ffmpeg -i "$inputfile" \
${VFScaleKeepRatioV1(res)} \
-c:v libx264 -preset medium -crf 20 \
-pix_fmt yuv420p \
-c:a copy \
"$outputfile"      
                
            """.trimIndent().trim()
            }

            val cmd: String = cmdV2

            val prcs = run_process_b(cmd)

            loga_warn(prcs.code == 0) { "err30312 err:${prcs.stderr}" }

            return prcs.drop_on_failure()

        }


        fun f_mp4_视频规范化为840分辨率_音频不变_黑色填充(inputfile: File, outputfile: File): ProcessResult? {
            /*

将各种来源的mp4文件 转化为854x840的分辨率 扩展的时候保持原始分辨率的比例不变。ffmpeg命令怎么写

ffmpeg -i input.mp4 -vf "scale=w=854:h=840:force_original_aspect_ratio=decrease,pad=854:840:(854-iw)/2:(840-ih)/2:black" -c:a copy output.mp4

参数解释

scale=w=854:h=840:force_original_aspect_ratio=decrease
把视频按比例缩放，保证 宽 ≤ 854，高 ≤ 840，不拉伸。

pad=854:840:(854-iw)/2:(840-ih)/2:black
把缩放后的视频放到 854×840 的画布中，居中显示，空白部分填充为黑色。

854:840 → 目标画布分辨率

(854-iw)/2 → 左右居中

(840-ih)/2 → 上下居中

black → 填充颜色，可换成 white 或其他颜色

-c:a copy
音频直接复制，不重新编码。

==== 性能问题

在 Ubuntu22 中用 ffmpeg -c:v libx264 时，默认就会利用多核 CPU 进行并行编码，不是单核。
如果你希望更精细地控制，可以加 -threads N 参数。

ffmpeg -i input.mp4 -c:v libx264 -preset fast -threads 8 output.mp4

关键点：

性能与参数的关系
-preset 越快（ultrafast, superfast…），利用多核的效率越高，但压缩率差。
-preset 越慢（slow, veryslow），单核效率高，但线程利用率可能下降（因为更多时间花在复杂的压缩算法上）。

libx264 是多线程编码器
它会把视频分块（slices/frames）并行处理。
默认情况下 ffmpeg 会调用多线程，通常能跑满你的 CPU 核心。

控制线程数的参数
-threads N：手动指定线程数（一般设为 CPU 核数或核数的 1–1.5 倍）。
默认是自动（0），x264 会根据检测到的核心数选择合理的线程数。


             */

            assert(inputfile.exists())
            assert(!(outputfile.exists()))

            val cmd = """
                
                ffmpeg -i "$inputfile" \
                -vf "scale=w=854:h=840:force_original_aspect_ratio=decrease,pad=854:840:(854-iw)/2:(840-ih)/2:black" \
                -c:a copy \
                "$outputfile"
                    
                """.trimIndent()

            val prcs = run_process_b(cmd)

            loga_warn(prcs.code == 0) { "err50917 err:${prcs.stderr}" }
//            sleep_millis(1000)

            return prcs.drop_on_failure()

        }

        fun f_mp4_gen_m4afile(inputfile: File, outputfile: File, copy_audio: Boolean = true): ProcessResult? {
            /*
            除了mp4文件 还可以将wav等文件转化为m4a文件？


            如果需要重新编码
            ffmpeg -f concat -safe 0 -i list.txt -c:a aac -b:a 256k output.m4a

            ffmpeg -f concat -safe 0 -i file_list.txt -c copy "最终 合并 音频.m4a"


            需要用命令将3个m4a文件合并成一个m4a文件，文件名称有中文和空格。如何用ffmpeg写命令呢

            这个命令将3个m4a文件进行合并 生成一个输出文件 可以吗
            ffmpeg -f concat -i input1.m4a -i input2.m4a -i input3.m4a -c:a aac -b:a 256k output.m4a

             */

            assert(inputfile.exists())
            assert(outputfile.exists().not() && outputfile.extension == "m4a")

            log2_debug("step26479 start gen audio file. from:$inputfile to:$outputfile")

            //本应用中 mp4在导出的时候已经将音频都统一处理到aac 128k。

            // -vn 不要视频流。
            // -n 是所有是否覆盖目标文件的问题 都是No的自动回答
            val version = 0
//            assert(copy_audio)

            //如果要加-f参数 应该是 -f mp4
            val cmd = when {
                copy_audio -> """
                
                ffmpeg -i "$inputfile" -vn -c:a copy "$outputfile"
                
            """.trimIndent()

                !copy_audio -> """
                
                ffmpeg -i "$inputfile" -vn $AudioEncoded128 "$outputfile"
                    
                """.trimIndent()

                else -> AT3.never()

            }
            val prcs = run_process_b(cmd = cmd, sleepAfter = 200)

            loga_warn(outputfile.exists()) { "err66319" }

            return prcs.drop_on_failure()

        }

        //        val LoudNormPara = "I=-23:TP=-2:LRA=11"
        val LoudNormPara = "I=-23:TP=-1:LRA=7"


        fun VFScaleKeepRatioV1(r: Int? = null): String {
            /*
            scale WIDTH : HEIGHT
            iw = input width
            ih = input height
            gt(iw,ih)判断是否横向视频

             */
            val r = r ?: 480
            require(r >= 300) { "err94432" }

            val r1 = """
-vf "scale='if(gt(iw,ih),-2,min($r,iw))':'if(gt(iw,ih),min($r,ih),-2)'"
                
            """.trimIndent().trim()

            val r2_wrong = """
                
-vf "scale='if(gt(iw,ih),-2,min($r,ih))':'if(gt(iw,ih),min($r,ih),-2)'"
                
                
            """.trimIndent().trim()

            return r1
        }

        val AudioEncoded128 by lazy {
            /*

            ffmpeg -i input.mp4 -c:v copy -c:a aac -b:a 128k -ar 48000 -ac 2 output.mp4

            ffmpeg -i input.wav -c:a aac -b:a 128k -ar 44100 -ac 2 output.mp4

             */
            "-c:a aac -b:a 128k -ar 44100 -ac 2 "
        }

        val AudioEncoded096 by lazy {
            /*

            ffmpeg -i input.mp4 -c:v copy -c:a aac -b:a 128k -ar 48000 -ac 2 output.mp4

            ffmpeg -i input.wav -c:a aac -b:a 128k -ar 44100 -ac 2 output.mp4

             */
            "-c:a aac -b:a 96k "
        }

        val AudioEncoded064 by lazy {
            /*

            ffmpeg -i input.mp4 -c:v copy -c:a aac -b:a 128k -ar 48000 -ac 2 output.mp4

            ffmpeg -i input.wav -c:a aac -b:a 128k -ar 44100 -ac 2 output.mp4

             */
            "-c:a aac -b:a 64k "
        }


        fun f_loudnorm_音频响度规范化(input_file: File, output_file: File): ProcessResult? {
            /*

    主要是面向mp4文件。 也可以处理mp3文件 m4a文件 wav文件。
    输出文件可以是 mp4 or m4a

    output_file 指向的文件必须不存在。
    响度规范化的时候，已经将音频都统一重新编码。


20250926 deepseek再次查阅资料
ffmpeg -i input.wav -af loudnorm=I=-23:TP=-1:LRA=7:print_format=summary -f null -
LRA=7: 设置目标响度范围为 7 LU。LRA 描述了音频动态范围的大小，对于语音可以设小一点（如 7），对于古典音乐可以设大一点（如 11+）。
-f null -: 不生成输出文件，将输出重定向到空（即丢弃）。

    ffmpeg 使用 loudnorm进行响度调节 如果是流行音乐 LRA应该设置为多少
    ffmpeg -i input.mp3 -af loudnorm=I=-14:TP=-1.5:LRA=7 -ar 44100 output.mp3


从第一遍的输出中，我们需要记录下以下几个关键值：
Input Integrated (例如: -17.1)
Input True Peak (例如: -1.5)
Input LRA (例如: 5.3)

然后在第二遍命令中，将这些值作为 measured_I, measured_TP, measured_LRA 参数传入。
ffmpeg -i input.wav -af loudnorm=I=-23:TP=-1:LRA=7:measured_I=-17.1:measured_TP=-1.5:measured_LRA=5.3:linear=true:print_format=summary output_normalized.wav


             */

            assert(input_file.exists()) { "err30896" }
            assert(output_file.exists().not()) {
                "err23343 output file exists. file:$output_file"
            }

            log2_debug("step92496 start loudnorm. from:$input_file to:$output_file")

            val cmd_a = """
        
        ffmpeg -i "${input_file}" \
            -af loudnorm=$LoudNormPara:print_format=json -f null -
        
    """.trimIndent().trim()

            val prcs = run_process_b(cmd = cmd_a)

            assert(prcs.stderr.contains(KeyLoudnorm)) { "err54232 bad output" }

            val pojof: SimpleFFmpegLoudnormParas = run {
                /*
                找到最后一行 Parsed_loudnorm

                不知为何 有时候有些文件会生成多个 KyeLoudnorm 片段。

                    ffmpeg -i "/mnt/w_hot/_DISC_H_BAK/100G_English_Download/zqd_podcasts/Audio.Book.-.The.Little.Prince/podcast_files/bk-TheLittlePrince_id-0011.mp3" \
                        -af loudnorm=I=-23:TP=-1:LRA=7:print_format=json -f null -

                 */

                val jsonstr = prcs.stderr.lines()
                    .let { lns ->
                        val idx = lns.indexOfLast { KeyLoudnorm in it }
                        assert(idx >= 0) { "err24754 idx:$idx " }
                        lns.drop(idx)
                            .drop(1)
                            .joinToString("\n")

                    }

                val pojof = JSON.parseObject(jsonstr, SimpleFFmpegLoudnormParas::class.java)!!

                pojof
            }

            val cvopt = when {
                output_file.extension == ext_mp4 -> "-c:v copy "
                else -> "-vn "
            }

            val cmd_b = """
        
                ffmpeg -i "$input_file" \
                $cvopt \
                -af ${pojof.to_measured_str()} \
                $AudioEncoded128 \
                "$output_file"        
        
            """.trimIndent().trim()

            val prcs2 = run_process_b(cmd = cmd_b)

            loga_warn(prcs2.code == 0 && output_file.exists()) { "err81965 bad rc code. ${prcs2.code}" }

            log2_debug("step99844 end loudnorm. from:$input_file to:$output_file")

            return prcs2.drop_on_failure()


            /*

        使用ffmpeg的loudnorm滤波器 对mp4文件中的音频的响度进行规范化处理 应该如何做？

        ffmpeg -i input.mp4 -af loudnorm=I=-23:TP=-2:LRA=11:print_format=json -f null -

        {
            "input_i" : "-27.53",
            "input_tp" : "-5.32",
            "input_lra" : "6.70",
            "input_thresh" : "-38.00",
            "target_offset" : "3.47"
        }

        将第一步生成的数值填写到第二步的命令中

        ffmpeg -i input.mp4 -c:v copy \
        -af loudnorm=I=-23:TP=-2:LRA=11:measured_I=-27.53:measured_TP=-5.32:measured_LRA=6.70:measured_thresh=-38.00:offset=3.47:linear=true:print_format=summary \
        -c:a aac -b:a 192k output.mp4
             */


        }

    }
}

fun loga_warn(pred: Boolean, c: () -> String) {
    if (!pred) {
        AT2.log_warn(c())
    }
}


private fun _f_test_loudnorm_音频响度规范化() {

    LogbackUtils.init_simple_trace()

    run {
        val srcf = File("/home/dkadmin/Downloads/bad01.m4a")
        val outputf = File("/home/dkadmin/Downloads/bad02.m4a")
        outputf.deleteIgnoreError()

        FFMpegUtils.f_loudnorm_音频响度规范化(srcf, outputf)
    }


    run {
        val srcf = File("/home/dkadmin/Downloads/good01.m4a")
        val outputf = File("/home/dkadmin/Downloads/good02.m4a")
        outputf.deleteIgnoreError()

        FFMpegUtils.f_loudnorm_音频响度规范化(srcf, outputf)
    }


}

/*

ffmpeg -i input.wav -c:a aac -b:a 128k -ar 44100 -ac 2 output.m4a





 */

