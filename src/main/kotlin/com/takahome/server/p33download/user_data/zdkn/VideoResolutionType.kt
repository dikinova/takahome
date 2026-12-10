package com.takahome.server.p33download.user_data.zdkn

enum class VideoResolutionType(val res: Int) {
    RES360(360),
    RES480(480),
    RES720(720),
    RES1080(1080);

    companion object {
        fun fromValue(res: Int): VideoResolutionType? {
            return when (res) {
                360 -> RES360
                480 -> RES480
                720 -> RES720
                1080 -> RES1080
                else -> null
            }
        }

        fun Int.toVideoResType() = fromValue(this)
    }


}