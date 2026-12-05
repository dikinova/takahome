package com.takahome.installer

//import com.dkn.jvm.dcommon.AT3
import com.takahome.installer.EtcUtils.never2
import com.takahome.installer.EtcUtils.tmpScriptFile
import com.takahome.installer.SysUtils.userHomeDir
import com.takahome.installer.etc.mainPicocli
import java.io.File


fun main(args: Array<String>) {
    /*
    本文件只能依赖自己本身。
    不能依赖任何第三方类库和本项目之中的其他源代码文件。

    installer如何发现新版本的存在？

    获取自己的文件的存在时间？
        build的时候 在代码中写入版本信息。或者build日期。或者写epoch时间是最准确的。
        然后跟 baseUrl/versions.txt文档内容对比，就可以发现是否有新的版本发布。

     */

    println("step14485 console ${System.console() != null}")

    mainPicocli(args)


}


enum class SubCmdType {
    build, demo10, simple

}

fun downloadInstallScripts() {
    /*
    最新版本的github url
    直接下载

     */

    val tp = InstallAppIfc.demo10Profile()


    fun download(url: String, fname: String) {
        val script = $$"""
            
function curl_download
    set -l url "$argv[1]"
    set -l output "$argv[2]"
    echo "url:$url output:$output"
    curl -fL --retry 5 --retry-delay 2 \
        -o "$output" "$url"
    or return $status
end
            
mkdir -p "$HOME/tmp" && cd "$HOME/tmp" &&\
rm -f "$$fname" &&\
curl_download "$$url" "$$fname"
or exit 56
            
        """.trimIndent()

        SysUtils.runFishFileSimple(tmpScriptFile(script = script)).let {
            check(it == 0) { "err96052 download script error $url" }
            check(File(userHomeDir, "tmp/$fname").exists()) { "err10781 download script error $url" }


        }

    }

    val downloadBaseUrl = never2()// tp.downloadBaseUrl
    val url100: String = "$downloadBaseUrl/${tp.fname_step100}"
    val url120: String = "$downloadBaseUrl/${tp.fname_step120}"

    download(url = url100, fname = tp.fname_step100)
    download(url = url120, fname = tp.fname_step120)

    check(tp.fishFileStep100.exists() && tp.fishFileStep120.exists()) { "err43267 fish file error" }


}


/*

export tki_proxy=""
export tki_port=123
export tki_work_dir=~/abc/def
export tki_save_dir=~/taka-save-data
java -jar takahome_installer.jar simple

 */

