package com.takahome.installer.etc

import com.takahome.installer.InstallAppIfc
import com.takahome.installer.SubCmdType
import com.takahome.installer.downloadInstallScripts
import com.takahome.installer.mainRun
import picocli.CommandLine

/*

等待用户输入

进行变量替换

然后本地运行。




 */
@CommandLine.Command(
    name = "simple",
    description = ["simple management"]
)
class SimpleCommand : Runnable {

    override fun run() {
//        CommandLine.usage(this, System.out)


//        downloadInstallScripts()

        InstallAppIfc.curr = InstallAppIfc._prodProfile(subcmd= SubCmdType.simple)

        mainRun()
    }
}