package com.dkn.jvm.ytbtool.download

import java.io.File

open class VideoParaSimpleA(
    override val yvid: String,
    override var _video_local_cache_dir: File = File("/tmp/cache"),
    override var _remote_dir: String = "",
    override val dest_dir: File,
    override val channel_id: String,
    override val ytb_resolution: String,
    override val maxsize: String = VideoParaIfc.maxsize_default_3G,
    override val skip_download_video: Boolean = false,
    override val dump_json: Boolean = false,
    //此处写作var 所以要求接口中也使用var来定义。
    // 虽然开始使用的val定义，后来改成var，破坏了接口定义，增加了setter函数，需要适当修改代码，不过改动不大。
    override var _rate_limit: Long = -1L,
//    override val remote_dir: String,
    override val ignore_msg_dir: Boolean = false,
    override val tag_audio: Boolean = false,
    override val infos: MutableList<String> = mutableListOf(),
) : VideoParaIfc {
    /*

    该类应该成为接口编程的一个示例代码。

    这个类的主要作用之一，是重新实现 reate_limit的逻辑。这个数值需要在实际允许的时候来计算，然后不再变动。
    原来还使用了比较复杂的写法。现在已经改成更简单的 var变量即可。kotlin在支持接口编程方面真是优秀。

//        var _rate_limit: Long = -1L
//        override fun fix_rate_limit_etc(rlimit: Long) {
//            _rate_limit = rlimit// cal_download_video_ratelimit_now()
//        }

//        override val rate_limit: Long get() = _rate_limit

     */


}