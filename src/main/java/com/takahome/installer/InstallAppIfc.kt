package com.takahome.installer

import com.takahome.installer.EtcUtils.never2
import com.takahome.installer.EtcUtils.tmpScriptFile
import com.takahome.installer.InstallerTools.findUserOptionDir
import com.takahome.installer.SysUtils.userHomeDir
import com.takahome.installer.etc.SimpleCommand
import com.takahome.installer.etc.TimeZoneUtils
import java.io.File
import java.net.URI


interface InstallAppIfc : UserInputHandleIfc, UserInputParaIfc {

    val version: String get() = "0.0.1"

//    val downloadBaseUrl: String
//        get() {
//            return "http://192.168.0.219:9450/dknova/takahome/raw/branch/dev/installer"
//        }

    val PortsLimitN get() = 8
    val portsSpan: IntRange get() = 5000..65000


    val fname_step100: String get() = "install_simple_step100.fish"
    val fname_step120 get() = "install_simple_step120.fish"


    val installTakaTakaDir: File
        get() {
            val r = userHomeDir.resolve(".install_takahome/takahome")
            check(r.exists() && r.isDirectory) { "err95367" }
            return r
        }
    val fishFileStep100: File get() = File(installTakaTakaDir, "installer/$fname_step100")

    val fishFileStep120: File get() = File(installTakaTakaDir, "installer/$fname_step120")


    fun stepScriptFile(step: StepType): File? {

        return when {
            step == StepType.s100_build_image ->
                fishFileStep100

            step == StepType.s110_edit -> null

            step == StepType.s120_start_container ->
                fishFileStep120

            else -> error("err71688")
        }
    }

    val subCmd: SubCmdType

    val ignoreSteps: Set<StepType> get() = emptySet()


    var userInput: InstallUserInputIfc? //get() = never("err17455")

    fun inputProperties(config: InstallUserInputIfc, password: String) {

        /*

         */
        userInput = config

        System.setProperty(
            TkiName.tki_home_dir.name,
            config.homeDir.toFile().absolutePath
        )
        System.setProperty(
            TkiName.tki_save_dir.name,
            File(config.homeDir.toFile(), "save").absolutePath
        )

        System.setProperty(TkiName.tki_port.name, config.port.toString())

        System.setProperty(TkiName.tki_proxy.name, config.httpProxy)

        System.setProperty(TkiName.tki_password.name, password)

        System.setProperty(TkiName.tki_tz.name, config.zoneId)


    }

    fun envMap(): Map<String, String> {
        val envWrapper = EnvWrapperIfc.curr


        if (false) {
            //------About Git--------------------------------------

            val takaGit: String? = System.getenv("takaGit")

            val devMyLanFile = File("/var/lib/lan_github.txt")
            val demoLanGitUrl: String? = when {
                devMyLanFile.exists() -> {
                    devMyLanFile.readText().trim()
                }

                else -> {
                    println("file not found $devMyLanFile")
                    null
                }
            }
            val urlGithub = "https://github.com/docker/v1.2.34/hello.git"
            val git_url = takaGit ?: demoLanGitUrl ?: urlGithub

            val uri = URI(git_url)
            val git_proxy = when {
                //        println(uri.scheme)    // http
                //        println(uri.host)      // 192.168.0.222
                uri.host.startsWith("192.168.") -> ""
                else -> envWrapper.tki_proxy
            }
            val git_branch = when {
                uri.host.startsWith("192.168.") -> "dev"
                else -> "main"

            }


        }

        fun _envMap() = System.getenv().toMutableMap()


        fun fsmall(): Map<String, String> {
            val r = listOf(

                TkiName.tki_subcmd to subCmd.name,
//                TkiName.tki_git_url to git_url,
//                TkiName.tki_git_branch to git_branch,
//                TkiName.tki_git_proxy to git_proxy,

            ).associate { (k, v) -> k.name to v }

            val m = _envMap()
            m.putAll(r)
            return m
        }


        fun fbig(): Map<String, String> {
            val tki_user = 1000

            val r = when {
                //dummyData可以直通
                false -> never2()//dummyData!!
                else -> {

                    /*
                    com.takahome.installer.TkiName.tki_password to "HelloHarry345",
                    com.takahome.installer.TkiName.tki_git_branch to "dev",
                    com.takahome.installer.TkiName.tki_git_url to "http://192.168.0.219:9450/dknova/takahome.git",
                     */

                    listOf(
                        TkiName.tki_subcmd to subCmd.name,

                        TkiName.tki_home_dir to envWrapper.tki_home_dir.absolutePath,

                        TkiName.tki_port to envWrapper.tki_port.toString(),

                        TkiName.tki_proxy to envWrapper.tki_proxy,

                        TkiName.tki_tz to envWrapper.tki_tz,

                        TkiName.tki_password to envWrapper.tki_password,

                        TkiName.tki_save_dir to envWrapper.tki_save_dir.absolutePath,

                        TkiName.tki_user to tki_user.toString(),

//                        TkiName.tki_git_branch to git_branch,
//
//                        TkiName.tki_git_url to git_url,
//
//                        TkiName.tki_git_proxy to git_proxy,


                    ).associate { (k, v) -> k.name to v }
                }
            }

            run check@{

                check(r.size == TkiName.entries.size) { "err23020 ${r.size} ${TkiName.entries.size}" }

            }

            val m = _envMap()
            m.putAll(r)
            return m
        }

        return when {
            subCmd == SubCmdType.build -> fsmall()
            else -> fbig()
        }
    }

    fun printEnv(step: StepType) {
        envMap().forEach { (k, v) ->
            println("step63609 $step env entry. $k: $v")
        }
    }

    override val allDefault: Boolean
        get() {
            return when {
                SimpleCommand._curr != null -> {
                    SimpleCommand._curr!!.allDefault
                }

                else -> false
            }
        }


    private fun versionAtLeast(
        lines: List<String>,
        key: String,
        reqMa: Int,
        reqMi: Int,
        reqPa: Int
    ): Boolean {
        // 查找 abcdefg 開頭的行
        val line = lines.firstOrNull { it.startsWith(key) }
            ?: return false

        // 提取版本號，例如 12.34.56
        val match = Regex("""\d+\.\d+\.\d+""").find(line)
            ?: return false

        val parts = match.value.split(".").map { it.toIntOrNull() ?: return false }

        val (ma, mi, pa) = parts

        // 逐級比較版本
        if (ma != reqMa) return ma > reqMa
        if (mi != reqMi) return mi > reqMi

        return pa >= reqPa
    }

    fun checkPodmanVersion() {

        fun String.splitInt() = this.split(".").map { it.toInt() }

        val podmanVersion = "4.9.0"
        val podmanVerInts = podmanVersion.splitInt()

        val podmanComposeVersion = "1.6.0"
        val podmanComposeVerInts = podmanComposeVersion.splitInt()


        run {
            val cmd = """
                sudo podman --version
            """.trimIndent()
            val stdout = SysUtils.runFishFile(tmpScriptFile(cmd)).stdout
            val versionOk = versionAtLeast(
                lines = stdout.lines(),
                key = "podman version",
                reqMa = podmanVerInts[0],
                reqMi = podmanVerInts[1],
                reqPa = podmanVerInts[2],
            )
            if (!versionOk) {
                error(
                    "err12624 podman version too low. " +
                            "Podman version $podmanVersion or later is required. $stdout "
                )
            } else {
                println("step44343 podman version check ok")
            }

        }

        run {
            /*
            debian13
                apt install podman-compose,version 1.3.0
                podman version 5.4.2
                podman-compose version 1.3.0

             */
            val cmd = """
                sudo /usr/local/bin/podman-compose --version
            """.trimIndent()
            val stdout = SysUtils.runFishFile(tmpScriptFile(cmd)).stdout
            val versionOk = versionAtLeast(
                lines = stdout.lines(),
                key = "podman-compose version",
                reqMa = podmanComposeVerInts[0],
                reqMi = podmanComposeVerInts[1],
                reqPa = podmanComposeVerInts[2],
            )
            if (!versionOk) {
                error(
                    "err87990 podman-compose version too low. " +
                            "Podman-Compose version $podmanComposeVersion or later is required. $stdout "
                )
            } else {
                println("step44343 podman-compose version check ok")

            }

        }


    }


    fun pmCheckVolume(): Boolean {

        val script = """

source "${installTakaTakaDir}/installer/install_common.fish"

pm_check_volume
            
            
        """.trimIndent()
        val sfile = tmpScriptFile(script = script)

        SysUtils.runFishFileSimple(scriptFile = sfile)
            .let { result ->
                when {
                    result == 1 -> return true//println("step31799 pmCheckVolume run script all ok")
                    result == 0 -> return false
                    else -> error("step58048 pmCheckVolume run script exit error. code:${result}")
                }
            }

    }

    fun pmRemoveVolume() {

        val script = """

source "${installTakaTakaDir}/installer/install_common.fish"

pm_remove_volume
            
            
        """.trimIndent()
        val sfile = tmpScriptFile(script = script)

        SysUtils.runFishFileSimple(scriptFile = sfile)
            .let { result ->
                when {
//                    result == 1 -> return true//println("step31799 pmCheckVolume run script all ok")
                    result == 0 -> {}
                    else -> error("step58048 pmRemoveVolume run script exit error. code:${result}")
                }
            }

    }


    fun DLVersion(): String {
        val downFish = installTakaTakaDir.resolve("installer/downloader.fish")
        check(downFish.exists()) { "err48856" }
        val r = downFish.readText()
            .lines()
            .first { it.contains("export DLVersion=") }
            .drop("export".length)
            .trim()
        return r
    }

    companion object {

        const val RunLevel10_INIT = 10
        const val RunLevel49_InitCommonOK = 49
        const val RunLevel59_InitDownloaderOK = 59
        const val RunLevel69_InitParserOK = 69

        /*
        这个常量表示初始化完全成功的完成。脚本中会用到。永不改动。
         */
        const val RunLevel99_AllOK = 99

        fun demo10Profile(): InstallAppIfc {

            /*
                set -l branch "$tki_git_branch"
    set -l git_url "http://192.168.0.219:9450/dknova/takahome.git"
    set -l git_proxy ""
    tki_home_dir_tmp
             */

//            val _dummyData: Map<String, String> = listOf(
////                "tki_proxy" to "http://192.168.8.80:7894",
//                TkiName.tki_proxy to "",
//                TkiName.tki_port to "2232",
//                TkiName.tki_password to "HelloHarry345",
//                TkiName.tki_home_dir to "/home/dkadmin/tmp/taka-home-dir",
//                TkiName.tki_save_dir to "/home/dkadmin/tmp/taka-save-dir",
//                TkiName.tki_git_branch to "dev",
//                TkiName.tki_git_url to "http://192.168.0.219:9450/dknova/takahome.git",
//                TkiName.tki_git_proxy to "",
////                com.takahome.installer.TkiName.tki_home_dir_tmp to "/home/dkadmin/tmp/taka-work-dir-tmp",
//            )
//                .map { (k, v) -> k.name to v }
//                .toMap()


            val demo = object : InstallAppIfc {

                override fun readInstallConfig(): InstallUserInput {

                    val abc = File("/home/dkadmin/tmp/takahome_999")
                    abc.mkdirs()

                    val ports = SysUtils.findSequencelPorts(
                        startPort = portsSpan.first,
                        n = PortsLimitN
                    )

                    val fdir = findUserOptionDir()

                    val shanghai = TimeZoneUtils.normalize("Asia/Shanghai")

                    val lang = LangItemObj.langs.first()

                    return InstallUserInput(
                        homeDir = fdir.toPath(),
                        port = ports[0],
                        httpProxy = "http://192.168.8.80:7894",
                        lang = lang,
                        zoneId = shanghai,
                    )

                }

//                override val demoMode: Boolean
//                    get() = true

                override fun stepScriptFile(step: StepType): File? {
                    return super.stepScriptFile(step)

                    return when {
                        step == StepType.s100_build_image -> {
                            val demo_filename = fname_step100
                            File(demoWorkDir, "installer/$demo_filename")
                            //                com.takahome.installer.tmpScriptFile(step100_script_user_fetch_build_image)

                        }

                        step == StepType.s110_edit -> {
                            null
                        }

                        step == StepType.s120_start_container -> {
                            val demo_filename = fname_step120
                            File(demoWorkDir, "installer/$demo_filename")
                        }

                        else -> error("err26320")
                    }
                }

                override val subCmd: SubCmdType
                    get() = SubCmdType.demo10
                override var userInput: InstallUserInputIfc? = null

                val demoWorkDir: File
                    get() = File("/media/f/UDIKIB/takahome")
            }

            return demo
        }

        fun prodProfile(subcmd: SubCmdType): InstallAppIfc {
            return object : InstallAppIfc {

                override var userInput: InstallUserInputIfc? = null


                override fun readInstallConfig(): InstallUserInputIfc {
                    return InstallerTools.readInstallConfig(this)
                }


//                override fun stepScriptFile(step: StepType): File? {
//
//                    return when {
//                        step == StepType.s100_build_image ->
//                            tmpScriptFile(step100_script_build_image)
//
//                        step == StepType.s110_edit -> null
//
//                        step == StepType.s120_start_container ->
//                            tmpScriptFile(step120_script_start_container)
//
//                        else -> error("err71688")
//                    }
//                }

                override val subCmd: SubCmdType
                    get() = subcmd
            }
        }

        lateinit var curr: InstallAppIfc
    }

}