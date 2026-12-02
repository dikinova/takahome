package com.takahome.installer.etc

import com.takahome.installer.InstallAppIfc
import com.takahome.installer.downloadInstallScripts
import com.takahome.installer.mainRun
import picocli.CommandLine

@CommandLine.Command(
    name = "demo10",

    description = ["demo10 management"]
)
class Demo10Command : Runnable {

    override fun run() {
//        CommandLine.usage(this, System.out)

        println("step65167 console ${System.console() != null}")

        downloadInstallScripts()

        InstallAppIfc.curr = InstallAppIfc.demo10Profile()

        mainRun()


    }
}