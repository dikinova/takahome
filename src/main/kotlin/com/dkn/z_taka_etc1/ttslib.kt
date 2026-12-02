package com.dkn.z_taka_etc1

import com.dkn.jvm.bcommon.assure_file_exists
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.log2_debug
import com.dkn.jvm.bcommon.tmp_file
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.all_is_ascii
import com.dkn.jvm.ytbtool.download.cmdRunnerDefault
import com.dkn.jvm.ytbtool.to_normalize_fname_规范化文件名称中的字符2025
import com.github.houbb.heaven.util.secrect.Md5Util
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.p30service.etc.app_work_data_dir
import com.takahome.server.p30service.etc.work_cache_dir
import java.io.File

object TTSLib {

    fun gen_tts_m4a_audio_file(words: String): File {
        /*

espeak效果太差了 不再使用。改用piper软件。

    for i in $(seq 0 99); do
      espeak -w "${i}.wav" "$i"
    done


    for i in $(seq 0 99); do
      espeak "$i" --stdout | ffmpeg -i - -codec:a libmp3lame -q:a 2 "${i}.mp3"
    done

piper效果很好

    https://github.com/OHF-Voice/piper1-gpl

    demo
    https://rhasspy.github.io/piper-samples/demo.html

    模型在此处下载
    https://huggingface.co/rhasspy/piper-voices/tree/main


    python3 -m pip install piper-tts
        在0.35上运行
        python3.10 -m pip install piper-tts

        piper --version

    # 假设你在 Linux，并且已安装 Piper
    # 示例：生成 “Hello world” 语音
    echo "Hello world" | ./piper --model MODEL_FILE.onnx --output_file hello.wav

    # 针对编号 0 到 99 批量示例：
    for i in $(seq 0 99); do
      echo "$i" | ./piper --model MODEL_FILE.onnx --output_file "${i}.wav"
    done




         */
        val md5str = Md5Util.md5(words).lowercase().take(8)
        val fparts = words.to_normalize_fname_规范化文件名称中的字符2025()

        val fname = "gen_audio_v1_tt-${fparts.take(44)}_md5-$md5str.m4a"
        val tfile = File(work_cache_dir(), fname)
        if (tfile.exists()) {
            return tfile
        }

        val VerESpeak = 0
        val VerPiper = 1

        val version = VerPiper


        when (version) {
            VerESpeak -> {
                val tmpfa = tmp_file(ext = "wav")
                val tmpfb = tfile//tmp_file(ext = ext_m4a)
                val cmd = """
            espeak -w "$tmpfa" "$words"
        """.trimIndent()
                cmdRunnerDefault.run_process_b(cmd = cmd)
                    .takeIf { it.code_ok }
                    ?: AT3.fail("err83726")

                FFMpegUtils.f_mp4_gen_m4afile(
                    inputfile = tmpfa,
                    outputfile = tmpfb,
                    copy_audio = false
                )

                tmpfa.deleteIgnoreError()
            }

            VerPiper -> {
                val tmpfa = tmp_file(ext = "wav")
                ///mnt/s/_DISC_S_/2025etc/dev_v100/data/hfc_male/en_US-hfc_male-medium.onnx
                ///mnt/s/_DISC_S_/2025etc/prod_v100/data/zh_CN-huayan-medium.onnx
                val model_en_onnx = File(
                    app_work_data_dir(), "hfc_male/en_US-hfc_male-medium.onnx"
                ).assure_file_exists()
                val model_zh_onnx = File(
                    app_work_data_dir(), "huayan/zh_CN-huayan-medium.onnx"
                ).assure_file_exists()

                val model = when {
                    words.all_is_ascii() -> model_en_onnx
                    else -> model_zh_onnx
                }

                val cmd = """

echo "$words" | piper --model "$model" --output_file "$tmpfa"

        """.trimIndent()
//                log_info("$cmd")
                cmdRunnerDefault.run_process_b(cmd = cmd, verbose = true)
                    .takeIf { it.code_ok }
                    ?: AT3.fail("err83726")

                FFMpegUtils.f_mp4_gen_m4afile(
                    inputfile = tmpfa,
                    outputfile = tfile,
                    copy_audio = false
                )

                tmpfa.deleteIgnoreError()

            }

            else -> AT3.never()
        }


        log2_debug("step34418 gen file: $tfile")
        return tfile

    }


}