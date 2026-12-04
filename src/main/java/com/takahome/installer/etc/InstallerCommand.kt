package com.takahome.installer.etc

import picocli.CommandLine
import java.util.concurrent.Callable
import kotlin.system.exitProcess

@CommandLine.Command(
    name = "install",
    subcommands = [
        SimpleCommand::class,
        Demo10Command::class,
//        BuildCommand::class,
        TestCommand::class
    ],
    mixinStandardHelpOptions = true,
    version = ["takahome installer v0.1.0"],
    description = ["install takahome app into your ubuntu system."]
)
class InstallerCommand : Callable<Int> {

    override fun call(): Int {

        CommandLine.usage(this, System.out)


        return 0
    }
}


fun mainPicocli(args: Array<String>) {


    val exitCode = CommandLine(InstallerCommand()).execute(*args)
    exitProcess(exitCode)

}
