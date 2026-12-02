package com.takahome.server.p30service

import com.dkn.dkmp.ytb.IYtbChannelInfo
import com.dkn.jvm.ytbtool.YtbIdJava
import com.takahome.server.p33download.pojo.ChanId
import com.takahome.server.p33download.user_data.config.UserConfigJson
import java.io.File


interface UserDataServiceIfc {

    fun channel_lib(): Map<ChanId, IYtbChannelInfo>

    fun plist_files(): List<File>

    fun user_config(): UserConfigJson = user_para

    fun curr_user_dir(): File


    val user_para: UserConfigJson

    val video_blacklist: List<YtbIdJava>

    companion object {

        lateinit var _curr:UserDataServiceIfc

//        private val _zac_impl: IUserDataService by lazy {
//            UserDataServiceImplA().also { it.service_init() }
//        }
    }

}

/*

有哪些channel 列表


playlist列表


评论和备注数据的格式和内容


ssh-server列表？

既可以引用内部资源，也可以引用外部资源。


各种书签文件？各种独立的资源文件？
    书签类型？firefox书签？其中的某个bookmark子目录？

    tag定义

 */