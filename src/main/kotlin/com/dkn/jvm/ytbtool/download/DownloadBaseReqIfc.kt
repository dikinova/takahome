package com.dkn.jvm.ytbtool.download

//import com.takahome.p33download.starter.app_ssh_export_path_env
//import com.takahome.p33download.user_data.zqd.appYtdlpCmd
import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.ytbtool.appYtdlpCmd
import com.takahome.server.p33download.appPara
import com.takahome.server.p33download.config.AppProxyConfig.Companion.appNetworkHttpProxy
import com.takahome.server.p33download.config.sshN
import com.takahome.server.p33download.zetc.channel_tool.rate_limit_default_300KB

interface DownloadBaseReqIfc {
    /*

-c 或 --continue 明确要求“断点续传”。
（实际上默认就是 --continue，所以不写也行）

     */


    private val yt_dlp: String get() = appYtdlpCmd

    val baseProxyOpt: String
        get() {
            /*
            ytdlp可以使用空字符串表示没有proxy --proxy ""表示没有proxy
             */
            val proxy = appNetworkHttpProxy() ?: "" // "socks5://192.168.0.98:7890"
            return """ --proxy "$proxy" """
        }

    val retries get() = 20

    /*
    // bytes/s
    这个数值可以是运行的时候计算之后设置的。不是提前计算，也不是静态的。

     */
//    var _rate_limit: Long //get() = 1000 * 300

    var _rate_limit: Long
        get() = rate_limit_default_300KB
        set(value) {}


    val skip_download_video get() = true
    val baseSkipDownloadOpt
        get() = when {
            skip_download_video -> "--skip-download"
            else -> placeholderOpt
        }

    /*
-j, --dump-json                 Quiet, but print JSON information for each
                            video. Simulate unless --no-simulate is
                            used. See "OUTPUT TEMPLATE" for a
                            description of available keys
 */
    val dump_json get() = false

    val basePrintOpt: String
        get() {
            return when {
                skip_download_video && !dump_json -> {
                    val version = 1
                    when {
                        version == 1 -> {
                            /*
                            -j → 每个视频一行 JSON（适合逐行处理）
                             */
                            """ -j """
                        }

                        version == 0 -> {
                            AT3.unsupported()
                            //这个格式定义问题 解析容易出问题 解析看似简单 其实并不完善。
                            """ --print "${PQueryListItem.ParFmt}" """
                        }

                        else -> AT3.never()
                    }

                }

                else -> {
                    placeholderOpt
                }
            }
        }

    val socket_timeout get() = 120 //s

    val use_cookies_from_firefox: Boolean
        get() {
            /*

--cookies FILE                  Netscape formatted file to read cookies from
                                and dump cookie jar in

--no-cookies                    Do not read/dump cookies from/to file
                                (default)

--cookies-from-browser BROWSER[+KEYRING][:PROFILE][::CONTAINER]
                                The name of the browser to load cookies
                                from. Currently supported browsers are:
                                brave, chrome, chromium, edge, firefox,
                                opera, safari, vivaldi, whale. Optionally,
                                the KEYRING used for decrypting Chromium
                                cookies on Linux, the name/path of the
                                PROFILE to load cookies from, and the
                                CONTAINER name (if Firefox) ("none" for no
                                container) can be given with their
                                respective separators. By default, all
                                containers of the most recently accessed
                                profile are used. Currently supported
                                keyrings are: basictext, gnomekeyring,
                                kwallet, kwallet5, kwallet6

--no-cookies-from-browser       Do not load cookies from browser (default)

             */
            val use = appPara.sys_para_use_cookies_from_firefox
            return when {
                use != null -> use
                //配置ssh的情况下 缺省是使用firefox-cookies
                //
                appPara.sshN.isNotEmpty() -> true
                else -> false
            }
        }


    val continueOpt: String
        get() {
            /*
            -c, --continue                  Resume partially downloaded files/fragments
                                (default)
            --no-continue                   Do not resume partially downloaded
             */
            return if (false) "--continue" else "-c"
        }
    val placeholderOpt get() = continueOpt

    val baseCommonOpt: String
        get() {
            /*
            一行的内容不要太多，否则不容易观察日志。

            docker exec -it ytb-container yt-dlp --verbose ...


            yt-dlp --verbose \
  --js-runtimes node:/usr/bin/node \
  --remote-components ejs:github \
  --simulate \
  "https://www.youtube.com/watch?v=gf6v59c5yuY"


             */

            val useCookie = when {
                use_cookies_from_firefox -> "--cookies-from-browser firefox "
                else -> "--no-cookies-from-browser "
            }

            val jsRuntimes = when {
                true -> appPara.sys_para_jsruntimes_node
                else -> AT3.unsupported()
            }

            val ejsOpt = when {
                true -> "  --remote-components ejs:github "
                else -> AT3.unsupported()
            }

            val verboseOpt = when {
                appPara.sys_para_ytdlp_verbose -> "--verbose"
                else -> placeholderOpt
            }


            return """
--no-progress --ignore-config --continue --no-cache-dir --windows-filenames \
$verboseOpt $useCookie $jsRuntimes $ejsOpt \
--socket-timeout $socket_timeout --limit-rate ${_rate_limit / 1000}K --retries $retries

            """.trimIndent().trim()


        }

    /*
        cmd_ytb += f"--ignore-config  "
    cmd_ytb += f"--no-progress "
    cmd_ytb += f"--no-cache-dir --windows-filenames  "
     */

    val cmdYtdRunVersionKeyword: String get() = "YTD-RUN-VERSION"

    val base_cmd_: String
        get() {
            /*
            这儿的顺序有一定讲究。proxy-opt 写在最后面 是保证不会被trim掉的。

            因为很多时候要解析输出结果 stdout。ytdlp必须是最后一个命令。

             */
            val echoPath = $$""" echo PATH:$PATH """.trim()
            val cmd = """
            
#!/bin/bash
$appExportPathEnv
$echoPath

echo whereis-node:`whereis node`
echo node-version:`node --version`

echo $cmdYtdRunVersionKeyword `yt-dlp --version`

#注意变量 reqCttYtdlpBegin的存在 表示ytdlp stdout输出的开始。该行会用来过滤前面多余的行 用来提取可能的json输出。
#所以该行必须紧贴在ytdlp命令的前一行。中间不能有其他命令。
echo $cmdYtdlpBeginKeyword
$yt_dlp \
    $baseCommonOpt \
    $baseSkipDownloadOpt \
    $basePrintOpt \
    $baseProxyOpt
    
            
        """.trimIndent().trim()

            return cmd
        }

    private val appExportPathEnv: String
        get() {
            val sshParams = appPara.sshN
            val sshFirstPath by lazy { appPara.sshN[0].exportPath?.trimToNull() }
            return when {
                sshParams.isEmpty() -> appPara.sys_para_export_path_env_default

                sshFirstPath == null -> appPara.sys_para_export_path_env_default

                else -> sshFirstPath!!
            }
        }


}

val cmdYtdlpBeginKeyword = "yt-dlp begin"





