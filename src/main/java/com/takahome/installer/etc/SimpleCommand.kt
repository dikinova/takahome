package com.takahome.installer.etc

import picocli.CommandLine

@CommandLine.Command(
    name = "simple",
//    subcommands = [
//        DockerBuildCommand::class,
//        DockerPsCommand::class,
//        DockerStartCommand::class,
//        DockerStopCommand::class
//    ],
    description = ["simple management"]
)
class SimpleCommand : Runnable {

    override fun run() {
        CommandLine.usage(this, System.out)
    }
}