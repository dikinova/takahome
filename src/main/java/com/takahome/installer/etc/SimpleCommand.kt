package com.takahome.installer.etc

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
        CommandLine.usage(this, System.out)
    }
}