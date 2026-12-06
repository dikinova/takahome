package com.dkn.z_taka_etc1.p42etc

import com.alibaba.fastjson2.JSON
import com.dkn.common.acommon.MD_EYES
import com.dkn.common.acommon.ytb.to_yid_encoded
import com.dkn.dkmp.etc.UserMainmdAppend
import com.dkn.dkmp.ytb.IYtbidAndTitle
import com.dkn.jvm.bcommon.log2_trace
import com.dkn.jvm.bcommon.toMd5HexStringLower
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.dkn.jvm.ytbtool.toYtbIdJava
import org.example.project.p70ui.YtdMainJson
import java.io.File

private val tomversion = "0.0.4"
fun _f_打开编辑视频主目录文件(urlitem: IYtbidAndTitle) {
    /*
    如果没有文件 首先创建文件
    然后用editor打开该文件 两个文件
    todo 今后加上title的内容
     */
    val cfg = gbs.fileservice.cfgx

    val fname = "ytbid-${urlitem.ytbid.to_yid_encoded()}"
    val pta = urlitem.ytbid.toMd5HexStringLower().take(3)
    val pdir = File(cfg.personal_work_dir, "videos/$pta/$fname")
    pdir.mkdirs()
    val filemd = File(pdir, "$fname.com.takahome.installer.main.md")
    val filejson = File(pdir, "$fname.com.takahome.installer.main.json")
    log2_trace("mainmd file $filemd")

    if (filemd.exists().not()) {
        val urlstr = urlitem.ytbid.toYtbIdJava().to_ytb_https_video_url()

        val tomlsuffix = UserMainmdAppend(
            version = tomversion,
            url = urlstr,
            title = urlitem.title
        ).totoml()
//        make assure the format is ok
        parse_toml(tomlsuffix)


        val demostr = """
#### ${urlstr}


$MD_EYES
$tomlsuffix


            
        """.trimIndent()
        filemd.writeText(demostr)
    }

    if (filejson.exists().not()) {
        val demo = YtdMainJson(
            yvid = urlitem.ytbid,
            title = urlitem.title.orEmpty(),
            url = urlitem.url
        )
        filejson.writeText(JSON.toJSONString(demo))
    }

    /*
    kate L5files.txt 1>/dev/null 2>&1 &
    geany
     */
    val tool_kate = "kate"
    val tool_geany = "geany"
    val tool = tool_kate
    val cmd = """  $tool "${filemd}" 1>/dev/null 2>&1 & """
    val cr = CmdRunnerIfc.defaultCmdRunner
    cr.run_process_b(cmd)


}
