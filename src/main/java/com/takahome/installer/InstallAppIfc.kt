package com.takahome.installer

//import com.dkn.jvm.dcommon.AT3
import com.takahome.installer.EtcUtils.never
import com.takahome.installer.EtcUtils.tmpScriptFile
//import com.takahome.installer.InstallerTools.InstallUserInput
import com.takahome.installer.InstallerTools.findUserOptionDir
import com.takahome.installer.SysUtils.userHomeDir
import com.takahome.installer.etc.TimeZoneUtils
import com.takahome.installer.install_scripts.step100_script_build_image
import com.takahome.installer.install_scripts.step120_script_start_container
import java.io.File
import java.net.URI


interface InstallAppIfc : UserInputHandleIfc {

    val version: String get() = "0.0.1"

    val downloadBaseUrl: String
        get() {
            return "http://192.168.0.219:9450/dknova/takahome/raw/branch/dev/installer"
        }

    val PortsLimitN get() = 8
    val portsSpan: IntRange get() = 5000..65000


    val fname_step100: String get() = "install_simple_step100.fish"
    val fname_step120 get() = "install_simple_step120.fish"


    val installDir: File
        get() {
            val r = userHomeDir.resolve(".install_takahome/takahome")
            check(r.exists() && r.isDirectory) { "err95367" }
            return r
        }
    val fishFileStep100: File get() = File(installDir, "installer/$fname_step100")

    val fishFileStep120: File get() = File(installDir, "installer/$fname_step120")

//    fun stepScriptFile(step: StepType): File?

    fun stepScriptFile(step: StepType): File? {

        return when {
            step == StepType.s100_build_image ->
                tmpScriptFile(step100_script_build_image)

            step == StepType.s110_edit -> null

            step == StepType.s120_start_container ->
                tmpScriptFile(step120_script_start_container)

            else -> error("err71688")
        }
    }

    val subCmd: SubCmdType


//    val demoMode: Boolean get() = false//demoData != null


//    val demoWorkDir: File? get() = null

    val ignoreSteps: Set<StepType> get() = emptySet()

//    val dummyData: Map<String, String>? get() = null


    var userInput: InstallUserInputIfc? //get() = never("err17455")

    fun inputProperties(config: InstallUserInputIfc, password: String) {

        /*
            com.takahome.installer.TkiName.tki_home_dir to envWrapper.tki_home_dir.absolutePath,

            com.takahome.installer.TkiName.tki_port to envWrapper.tki_port.toString(),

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


        //------About Git--------------------------------------

        val takaGit: String? = System.getenv("takaGit")

        val demoLanFile = File("/var/lib/lan_github.txt")
        val demoLanGitUrl: String? = when {
            demoLanFile.exists() -> {
                demoLanFile.readText().trim()
            }

            else -> {
                println("file not found $demoLanFile")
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

        fun _envMap() = System.getenv().toMutableMap()


        fun fsmall(): Map<String, String> {
            val r = listOf(

                TkiName.tki_subcmd to subCmd.name,
                TkiName.tki_git_url to git_url,
                TkiName.tki_git_branch to git_branch,


                TkiName.tki_git_proxy to git_proxy,


            ).associate { (k, v) -> k.name to v }

            val m = _envMap()
            m.putAll(r)
            return m
        }


        fun fbig(): Map<String, String> {
            val tki_user = 1000

            val r = when {
                //dummyData可以直通
                false -> never()//dummyData!!
                else -> {

                    /*
                    com.takahome.installer.TkiName.tki_password to "HelloHarry345",
                    com.takahome.installer.TkiName.tki_git_branch to "dev",
                    com.takahome.installer.TkiName.tki_git_url to "http://192.168.0.219:9450/dknova/takahome.git",
                     */

                    listOf(
                        TkiName.tki_home_dir to envWrapper.tki_home_dir.absolutePath,

                        TkiName.tki_port to envWrapper.tki_port.toString(),

                        TkiName.tki_proxy to envWrapper.tki_proxy,

                        TkiName.tki_tz to envWrapper.tki_tz,

                        TkiName.tki_password to envWrapper.tki_password,

                        TkiName.tki_save_dir to envWrapper.tki_save_dir.absolutePath,

                        TkiName.tki_user to tki_user.toString(),

//                    com.takahome.installer.TkiName.tki_home_dir_tmp to envWrapper.tki_home_dir_tmp.absolutePath,

                        TkiName.tki_git_branch to git_branch,

                        TkiName.tki_git_url to git_url,

                        TkiName.tki_git_proxy to git_proxy,

                        TkiName.tki_subcmd to subCmd.name,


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

    companion object {

        const val RunLevel10_INIT = 10
        const val RunLevel49_InitCommonOK = 49
        const val RunLevel59_InitDownloaderOK = 59
        const val RunLevel69_InitParserOK = 69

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


            val test = object : InstallAppIfc {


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
//                    get() = TODO("Not yet implemented")
//                    set(value) {}


                val demoWorkDir: File
                    get() = File("/media/f/UDIKIB/takahome")
            }

            return test
        }

        fun _prodProfile(subcmd: SubCmdType): InstallAppIfc {
            return object : InstallAppIfc {

                override var userInput: InstallUserInputIfc? = null


                override fun readInstallConfig(): InstallUserInputIfc {
                    return InstallerTools.readInstallConfig()
                }


                override fun stepScriptFile(step: StepType): File? {

                    return when {
                        step == StepType.s100_build_image ->
                            tmpScriptFile(step100_script_build_image)

                        step == StepType.s110_edit -> null

                        step == StepType.s120_start_container ->
                            tmpScriptFile(step120_script_start_container)

                        else -> error("err71688")
                    }
                }

                override val subCmd: SubCmdType
                    get() = subcmd
            }
        }

        lateinit var curr: InstallAppIfc
    }

}