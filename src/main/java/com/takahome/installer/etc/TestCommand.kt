package com.takahome.installer.etc

import picocli.CommandLine

@CommandLine.Command(
    name = "test",

    description = ["test management"]
)
class TestCommand : Runnable {

    override fun run() {
        CommandLine.usage(this, System.out)
    }
}