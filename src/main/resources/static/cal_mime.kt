import java.io.File
import kotlinx.serialization.json.*


/*

用kotlin编写一个函数。输入变量是文件a 输出mime字符串
函数功能是，调用ffprobe命令 生成一个mp4文件的mime字符串


用python编写一个函数。输入变量是文件a 输出mime字符串
函数功能是，调用ffprobe命令 生成一个mp4文件的mime字符串



 */

fun getMp4Mime(file: File): String {
    require(file.isFile) {
        "文件不存在: ${file.absolutePath}"
    }

    val process = ProcessBuilder(
        "ffprobe",
        "-v", "error",
        "-show_entries",
        "stream=codec_name,profile,level",
        "-of", "json",
        file.absolutePath
    )
        .redirectErrorStream(true)
        .start()

    val output = process.inputStream.bufferedReader().use {
        it.readText()
    }

    val exitCode = process.waitFor()

    require(exitCode == 0) {
        "ffprobe 执行失败: $output"
    }

    val streams = Json.parseToJsonElement(output)
        .jsonObject["streams"]!!
        .jsonArray

    var videoCodec: String? = null
    var audioCodec: String? = null

    var videoProfile: String? = null
    var videoLevel: Int? = null

    for (streamElement in streams) {
        val stream = streamElement.jsonObject

        when (stream["codec_name"]?.jsonPrimitive?.content) {

            "h264" -> {
                videoCodec = "h264"
                videoProfile =
                    stream["profile"]?.jsonPrimitive?.content

                videoLevel =
                    stream["level"]?.jsonPrimitive
                        ?.content
                        ?.toIntOrNull()
            }

            "aac" -> {
                audioCodec = "aac"
            }
        }
    }

    require(videoCodec != null) {
        "MP4 中没有找到 H.264 视频流"
    }

    val profileHex = when (videoProfile) {
        "Baseline" -> "42"
        "Main" -> "4D"
        "High" -> "64"
        else -> throw IllegalArgumentException(
            "不支持的 H.264 Profile: $videoProfile"
        )
    }

    val level = requireNotNull(videoLevel) {
        "没有找到 H.264 Level"
    }

    val levelHex = level
        .toString(16)
        .uppercase()
        .padStart(2, '0')

    val codecs = mutableListOf<String>()

    // H.264
    codecs += "avc1.${profileHex}00$levelHex"

    // AAC-LC
    if (audioCodec == "aac") {
        codecs += "mp4a.40.2"
    }

    return """video/mp4; codecs="${codecs.joinToString(",")}""""
}