package com.takahome.server.zetc

import com.dkn.jvm.server.etc.SoftLinkCmd
import com.dkn.jvm.server.etc.app_repo_scan_dirs_all
import com.dkn.jvm.server.etc.f_gen_softlinks
import com.dkn.z_taka_etc1.p42etc.YtbRepoBag
import com.dkn.z_taka_etc1.p42etc.f_build_core_simple_202509a
import com.takahome.server.p33download.appCtx
import java.io.File
import java.text.MessageFormat
import java.util.Locale
import java.util.ResourceBundle




private fun f_build_softlinks_dummy(ddir: File, lks: List<SoftLinkCmd>) {
    /*
    用kotlin语言实现该函数。在linux下运行。该函数的功能是，在特定目录下，对其中的软链接进行维护。
    在目标目录ddir下，遍历文件系统,仅仅关心其下的软链接文件。
    不在lks集合中的所有软链接，都unlink。
    在lks集合中，但是target不一致，都unlink。
    lks集合中，不在文件系统中存在的软链接，都建立连接。
        如果readonly，那么确保该软链接的权限是只读的。

     */
}


fun fdemo_softlinks() {

    run{
        // TKH_LANG
        val locale: Locale = Locale.forLanguageTag("zh-CN")

        val bundle = ResourceBundle.getBundle("i18n.messages", locale)

        val value = bundle.getString("app.name")
    }

    val locale: Locale = Locale.forLanguageTag("zh-CN")

    val bundle: ResourceBundle =
        ResourceBundle.getBundle("i18n.messages", locale)

    val name = bundle.getString("app.name")
    val welcome = bundle.getString("user.welcome")

    val result: String? = MessageFormat.format(welcome, "Tom")


    val scandirs = app_repo_scan_dirs_all().filter { true }
    val bpair = f_build_core_simple_202509a(
        scan_dirs = scandirs,
        fetch_files_url = appCtx.fetch_files_url,
    )
    var repo_core: YtbRepoBag = bpair.first

    val goodMp4Files = repo_core.FGoodmp4

    f_gen_softlinks(goodMp4Files)

}

