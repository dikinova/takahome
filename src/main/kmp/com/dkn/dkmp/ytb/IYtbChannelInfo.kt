package com.dkn.dkmp.ytb

import com.dkn.common.acommon.IToSimpleStr

interface IYtbChannelInfo: IToSimpleStr {

    val id: String

    val title: String


    /*
    频道内部可以配置自己的res数据。
    为了方便，也可以在文件中不配置。但仍然要返回系统的缺省值。

    不对。没法保证这个一定not-null
    如果是视频库中 一定会有res 但是在其他chans.md等文件中 是大概率没有分辨率的。
    所以这个res是有的情况下有 有的情况下是没有的。
     */
    val resolution: Int?

}

