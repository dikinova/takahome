package com.takahome.server.jcommon.ffmpeg

import com.dkn.common.acommon.AT_fail
import kotlinx.serialization.Serializable


@Serializable
data class FfprobeResult(
    val streams: List<FfprobeStream> = emptyList(),
    val format: FfprobeFormat? = null,
)


@Serializable
data class FfprobeStream(
    val index: Int? = null,
    val codec_name: String? = null,
    val codec_long_name: String? = null,
    val profile: String? = null,
    val codec_type: String? = null,

    // video
    val width: Int? = null,
    val height: Int? = null,
    val pix_fmt: String? = null,
    val level: Int? = null,
    val r_frame_rate: String? = null,
    val avg_frame_rate: String? = null,

    // audio
    val sample_rate: String? = null,
    val channels: Int? = null,
    val channel_layout: String? = null,

    val duration: String? = null,
    val bit_rate: String? = null,
)

@Serializable
data class FfprobeFormat(
    val filename: String? = null,
    val format_name: String? = null,
    val format_long_name: String? = null,
    val duration: String? = null,
    val size: String? = null,
    val bit_rate: String? = null,
)


sealed interface MediaStream {
    val index: Int
    val codec_name: String
    val duration: Double?
}

data class VideoStream(
    override val index: Int,
    override val codec_name: String,
    override val duration: Double?,
    val width: Int?,
    val height: Int?,
    val frameRate: Double?,
    val pixelFormat: String?,
) : MediaStream

data class AudioStream(
    override val index: Int,
    override val codec_name: String,
    override val duration: Double?,
    val sampleRate: Int?,
    val channels: Int?,
    val channelLayout: String?,
) : MediaStream


private fun parseFrameRate(value: String?): Double? {
    if (value == null || value == "0/0") return null

    val p = value.split('/')
    if (p.size != 2) return null

    val numerator = p[0].toDoubleOrNull() ?: return null
    val denominator = p[1].toDoubleOrNull() ?: return null

    if (denominator == 0.0) return null

    return numerator / denominator
}

fun FfprobeStream.toMediaStream(): MediaStream? {
    val index = index ?: AT_fail("err17382 bad index")

    return when (codec_type) {
        "video" -> VideoStream(
            index = index,
            codec_name = codec_name!!,
            duration = duration?.toDoubleOrNull(),
            width = width,
            height = height,
            frameRate = parseFrameRate(avg_frame_rate ?: r_frame_rate),
            pixelFormat = pix_fmt,
        )

        "audio" -> AudioStream(
            index = index,
            codec_name = codec_name!!,
            duration = duration?.toDoubleOrNull(),
            sampleRate = sample_rate?.toIntOrNull(),
            channels = channels,
            channelLayout = channel_layout,
        )

        else -> null
    }
}