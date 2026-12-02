package com.takahome.server.p33download.etc

import com.dkn.common.acommon.size_1KB
import com.dkn.jvm.bcommon.file.deleteIgnoreError
import com.dkn.jvm.bcommon.random_number_str
import com.dkn.jvm.dcommon.ATAssert
import com.takahome.server.jcommon.ffmpeg.FFMpegUtils
import com.takahome.server.p30service.etc.appDirLayout
import com.takahome.server.p30service.pgsql.log_pg_b
import com.takahome.server.p30service.pgsql.require_dev
import org.apache.commons.io.FileUtils
import java.io.File

data class Point2D(
    val x: Double,
    val y: Double,
)


private val small_quality: List<Int> by lazy {

    fun quality(): List<Int> {
        val XMax = 10.0
        val YMax = 99.0
        /*
        用简单的分段函数
        (0,99)
        (5,30)
        (10,10)

        */
        val p0 = Point2D(0.0, YMax)
        val p1 = Point2D(5.0, 30.0)
        val p2 = Point2D(XMax, 10.0)
        fun fq(x: Int): Int {
            require(x in 0..XMax.toInt())
            val x = x.toDouble()
            return when {
                x < 5.0 -> {
                    val y = p0.y + ((p1.y - p0.y) / (p1.x - p0.x) * (x - p0.x))
                    y
                }

                else -> {
                    val y = p1.y + ((p2.y - p1.y) / (p2.x - p1.x) * (x - p1.x))
                    y
                }
            }.toInt()
        }

        val qs: List<Int> = (0..XMax.toInt()).map { x -> fq(x) }
        return qs
    }

    quality()

}

fun gen_small_webp(
    webp: File,
    target: File,
    sizeLimit: Long = size_1KB * 20
): Boolean {
    require_dev(webp.exists() && !target.exists()) { "err45858" }
    /*
                kotlin 写函数
            对于某个webp文件 希望生成size小于20KB的文件 用ffmpeg生成。
            具体过程是，从 -quality 50开始 步长为5 逐步减小到20
                ffmpeg -i input.webp -vf "scale=480:-1" -c:v libwebp -quality 45 output.webp
            如果文件size偏大，则逐步降低quality
            直到最后生成合适的文件。
     */


    val tmpfile = File(
        appDirLayout.work_tmp_tmp_dir,
        "_tmp_${random_number_str()}.webp"
    )

    when {
        webp.length() <= sizeLimit -> {
            FileUtils.copyFile(webp, tmpfile)
            ATAssert(tmpfile.exists()) { "err72847" }
        }

        else -> {

            for (q in small_quality) {
                tmpfile.deleteIgnoreError()

                /*
                需要生成webp缩略图。希望将 等比例scale 宽或者高的分辨率较小者缩小到480p 如何写

                等比例缩放，使原图的宽、高中较小的那个边缩小到 480；较大的边按比例计算。
                “较小边最多 480，不要放大”

                 */

//        val cmdOLD = """
//        ffmpeg -i "$webp" -vf "scale=480:-1" -c:v libwebp -quality $q "$tmpfile"
//
//        """.trimIndent().trim()

                val r = 480

                val cmdV2 = """
ffmpeg \
-i "$webp" \
${FFMpegUtils.VFScaleKeepRatioV1(r = r)} \
-c:v libwebp -quality $q \
"$tmpfile"
""".trimIndent().trim()

                FFMpegUtils.run_process_b(cmdV2).drop_on_failure() ?: return run {
                    log_pg_b.log("err18292 file:$webp quality:$q")
                    false
                }

                ATAssert(tmpfile.exists()) { "err36080" }
                if (tmpfile.length() < sizeLimit) {
                    break
                }
            }
        }
    }


    File(target.parentFile, tmpfile.name).let { midfile ->
        FileUtils.copyFile(tmpfile, midfile)
        midfile.renameTo(target)
        ATAssert(target.exists()) { "err91210" }
    }

    tmpfile.deleteIgnoreError()
    return true

}