package com.dkn.dkmp.etc


//import io.ktor.util.PlatformUtils
//import io.ktor.util.platform


interface IDesktopAppStarter {
    val dev_check_api:Boolean// get() = false


    val is_android :Boolean//get() = PlatformUtils.platform.

    companion object {
        lateinit var curr: IDesktopAppStarter
    }
}



//fun getPlatformInfo(): String {
//    return "${PlatformUtils.platform} v${PlatformUtils.OS_VERSION} on ${PlatformUtils.ARCH}"
//}


/*
- 用 `PlatformUtils.IS_ANDROID` 判断 Android
- 用 `PlatformUtils.IS_LINUX && !PlatformUtils.IS_ANDROID` 判断 Linux 桌面
 */