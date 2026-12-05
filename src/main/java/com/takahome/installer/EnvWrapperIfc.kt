package com.takahome.installer

import com.takahome.installer.EtcUtils.NN2
import com.takahome.installer.EtcUtils.listFilesAsList
import com.takahome.installer.EtcUtils.trimToNull
import java.io.File

interface EnvWrapperIfc {

    fun getProp(k: String): String?

    val tki_proxy: String
    val tki_port: Int

    val tki_tz: String get() = getProp(TkiName.tki_tz.name)?.trimToNull() ?: error("err35688 no tz")

    val tki_password: String get() = getProp("tki_password")?.trimToNull() ?: error("err40294 bad pwd")

    //应该是绝对路径
    val tki_home_dir: File

//    val tki_home_dir_tmp: File

    //应该是绝对路径
    val tki_save_dir: File


    fun check() {

        run {
            require(tki_password.isNotEmpty()) { "err45055 bad password" }

        }

        run {

            require(
                tki_proxy.isEmpty()
                        || tki_proxy.startsWith("http://")
                        || tki_proxy.startsWith("https://")
            ) {
                "err30033 only support http proxy or https proxy. $tki_proxy"
            }

        }


        run {
            require(tki_port in 3000..65000) {
                "err44182 Invalid TCP port: $tki_port"
            }


            val N = 5
            fun find_occupied(): Int? {
                return (0..<N).map { tki_port + it }
                    .firstOrNull { SysUtils.isTcpPortOccupied(it) }
            }

            val firstOccu = find_occupied()
            require(firstOccu == null) { "err42416 some port occupied [$firstOccu]" }
        }

        run {

            /*

    确定工作目录
        ~/takahome_120312
        目录如果不存在 则创建目录

        如果存在 必须是空目录

        将容器的simple目录拷贝到此目录下

        用户输入和确认


    确定存储目录
        目录如果不存在 则创建目录
        将目录owner递归 设置为当前用户

               */

            fun goodDirectoryA(dir: File): Boolean {
                return dir.exists() && dir.isDirectory
                        && dir.canWrite() && dir.canRead() && dir.canExecute()
            }


            fun handleDir(dir: File, checkEmpty: Boolean) {
                val emptyCon: Boolean by lazy {
                    when {
                        checkEmpty -> dir.listFilesAsList().isEmpty()
                        else -> true
                    }
                }

                when {
                    !dir.isAbsolute -> error("err97496 must be absolute path. $dir")
                    !dir.exists() -> {
                        //create dir ,and check exists
                        dir.mkdirs()
                        require(dir.exists()) { "err41640 create dir error. $dir" }
                        println("step50787 create dir $dir")

                        handleDir(dir, checkEmpty)

                    }

                    !emptyCon -> {
                        error("err76222 require the dir to be empty. $dir")
                    }

                    !goodDirectoryA(dir) -> {
                        //bad
                        error("err52576 bad dir. $dir")
                    }

                    else -> {
                        //ok
                        println("step50787 dir ok. $dir")

                    }

                }
            }

            handleDir(tki_home_dir, checkEmpty = true)

            handleDir(tki_save_dir, checkEmpty = false)

        }


    }


    companion object {
        val curr by lazy {

            val envIfc: EnvWrapperIfc = object : EnvWrapperIfc {

                val profile = InstallAppIfc.curr

                override fun getProp(k: String): String? {

                    return when {
//                        profile.dummyData != null -> {
//                            profile.dummyData!![k]
//                        }

                        else -> {
                            System.getProperty(k) ?: System.getenv(k)
                        }
                    }
                }

                override val tki_proxy: String
                    get() {
                        val p = getProp("tki_proxy")?.trimToNull() ?: ""
                        return p
                    }
                override val tki_port: Int
                    get() {
                        return getProp("tki_port")
                            .NN2("err90257 must config tki_port").toInt()
                    }
                override val tki_home_dir: File
                    get() {
                        val s = getProp("tki_home_dir")?.trimToNull() ?: error(
                            "err70614 must config tki_home_dir"
                        )
                        return File(s)
                    }

                //                override val tki_home_dir_tmp: File
//                    get() {
//                        val s = getenv("tki_home_dir_tmp")?.com.takahome.installer.trimToNull() ?: error(
//                            "err78291 must config tki_home_dir_tmp"
//                        )
//                        return File(s)
//                    }
                override val tki_save_dir: File
                    get() {
                        val s = getProp("tki_save_dir")?.trimToNull() ?: error(
                            "err24300 must config tki_save_dir"
                        )
                        return File(s)
                    }
            }

            envIfc
        }
    }
}