package com.takahome.installer.etc

import com.takahome.installer.InstallAppIfc
import com.takahome.installer.downloadInstallScripts
import com.takahome.installer.mainRun
import picocli.CommandLine

@CommandLine.Command(
    name = "build",

    description = ["build latest image"]
)
class BuildCommand : Runnable {

    override fun run() {
//        CommandLine.usage(this, System.out)

        println("step14485 console ${System.console() != null}")

        downloadInstallScripts()

        InstallAppIfc.curr = InstallAppIfc._prodProfile(subcmd="build")

        mainRun()


    }
}