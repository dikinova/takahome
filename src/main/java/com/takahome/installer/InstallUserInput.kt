package com.takahome.installer

import java.nio.file.Path

data class InstallUserInput(
    override val homeDir: Path,
    override val port: Int,
    override val httpProxy: String,
    override val zoneId: String,
    override val lang:LangItemObj,
) : InstallUserInputIfc