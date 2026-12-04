package com.takahome.installer.etc

import com.takahome.installer.InstallAppIfc
import com.takahome.installer.SubCmdType
import com.takahome.installer.downloadInstallScripts
import com.takahome.installer.mainRun
import picocli.CommandLine


/*

20261203 该子命令已经不再使用。功能改动到downloader-fish脚本之中了。


 */
@CommandLine.Command(
    name = "build",

    description = ["build latest image"]
)
class BuildCommand : Runnable {

    override fun run() {
//        CommandLine.usage(this, System.out)

        println("step14485 console ${System.console() != null}")

        downloadInstallScripts()

        InstallAppIfc.curr = InstallAppIfc._prodProfile(subcmd= SubCmdType.build)

        mainRun()


    }
}