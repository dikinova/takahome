package com.takahome.installer.etc

import com.takahome.installer.InstallAppIfc
import com.takahome.installer.SubCmdType
import com.takahome.installer.mainRun
import picocli.CommandLine

/*

等待用户输入

进行变量替换

然后本地运行。




 */


/*
为这个picocli subcmd增加一个 --abc 这样的选项 如何写
 */
@CommandLine.Command(
    name = "simple",
    description = ["simple management"]
)
class SimpleCommand : Runnable {

    @CommandLine.Option(
        names = ["--all-default"],
        description = ["Enable abc option"]
    )
    var allDefault: Boolean = false


    override fun run() {
        _curr = this

        InstallAppIfc.curr = InstallAppIfc.prodProfile(subcmd = SubCmdType.simple)

        mainRun()
    }

    companion object {
        lateinit var _curr: SimpleCommand
    }
}