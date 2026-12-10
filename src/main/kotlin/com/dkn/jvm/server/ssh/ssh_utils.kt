@file:OptIn(ExperimentalAtomicApi::class)

package com.dkn.jvm.server.ssh

import com.dkn.common.acommon.SysBaseIfc
import com.dkn.common.acommon.trimToNull
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.build_atsys_demo_jvm
import com.dkn.jvm.server.process.CmdRunnerIfc
import com.takahome.server.p33download.user_data.zdkn.appSshParams
import java.io.File
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement


suspend fun main() {
    SysBaseIfc.curr = SysBaseIfc.build_atsys_demo_jvm()
    AT3._tmp_dir = File("/tmp")

    faa()
}

val _ssh_cmdid = AtomicLong(1000)

private fun app_ssh_remotedir() = "/home/dknova/ytdlp"
private fun app_ssh_localclientdir() = "/home/dkadmin/tmpx"

private fun app_ssh_cmddir() = "/home/dknova/.local/bin"

suspend fun ssh_exec_cmd_demo(cmd: String): SSHExecuteResult {
//        val cmdid = _ssh_cmdid.fetchAndIncrement()
    val nowms = System.currentTimeMillis()
    val cmdid = "${_ssh_cmdid.fetchAndIncrement()}_$nowms"

    val result = SSHExecutor.execute(object : SSHCommandParamsIfc {
        override val host: String
            get() = "192.168.0.143"
        override val username: String
            get() = "dknova"
        override val password: String
            get() = "pwdzh96"
        override val command: String
            get() = cmd
        override val id: Long = SSHCommandParamsIfc._cmd_id.fetchAndIncrement()
        override val remoteDataDir: String
            get() = app_ssh_remotedir()
        override val localClientDir: String
            get() = app_ssh_localclientdir()
        override val autoDeleteDir: Boolean
            get() = false
        override val onStdout: ((String) -> Unit)?
            get() = { line -> println(line) }
        override val onStderr: ((String) -> Unit)?
            get() = { line -> println(line) }
    })



    println("执行结果: ${result.message}")
    println("是否成功: ${result.success}")
    println("退出码: ${result.exitCode}")

    return result


}

fun app_next_ssh_cmd_id(): Long {
    return SSHCommandParamsIfc._cmd_id.fetchAndIncrement()
}


suspend fun sshExecCmd(cmd: String, params: SSHCommandParamsIfc): SSHExecuteResult {
//        val cmdid = _ssh_cmdid.fetchAndIncrement()
    val now = System.currentTimeMillis()
    val cmdid = "${_ssh_cmdid.fetchAndIncrement()}_$now"

    val result = SSHExecutor.execute(object : SSHCommandParamsIfc by params {
        override val command: String = cmd
        override val id: Long = app_next_ssh_cmd_id()
    })

    println("执行结果: ${result.message}")
    println("是否成功: ${result.success}")
    println("退出码: ${result.exitCode}")

    return result


}

fun bashScriptUrlConnect(httpsProxy: String?, url: String): String {

    /*

https_proxy=socks5://192.168.8.30:1080 curl -fsSL https://www.google.com
上面是不可行的 因为dns没有走代理，必然连不上。只有http-proxy才能支持dns查询走代理。

curl --connect-timeout 10 --max-time 60 https://example.com

     */
    val proxy = httpsProxy?.trimToNull() ?: ""

    return $$"""

#!/bin/bash

# 探测URL
#URL="https://www.google.com"
URL="$$url"
proxy="$$proxy"
timeout=30

# 执行curl请求 限制最大执行时间为 15 秒
#all_proxy=$proxy curl -s -f -o /dev/null "$URL"
https_proxy=$proxy curl -fsSL --connect-timeout 11 --max-time $timeout "$URL"


# 检查curl退出码
if [ $? -eq 0 ]; then
    echo "连接成功: $URL"
    exit 0
else
    echo "连接失败: $URL"
    exit 1  # shell中-1会被转为255，所以用1表示失败
fi
        
    """.trimIndent()

}


/*



 */

suspend fun faa() {
    /*
    服务端locale设置为 UTF-8
     */
    val remoteDataDir = "/home/dknova/ytdlp"
    val localClientDir = "/home/dkadmin/tmpx"

    assert(ssh_exec_cmd_demo("echo abc").stdout == "abc")

    ssh_exec_cmd_demo("ls -lha ~")

    ssh_exec_cmd_demo("df -h")

    ssh_exec_cmd_demo("echo abc大家好 > $remoteDataDir/abc大家好hello.txt")

    ssh_exec_cmd_demo("locale; ffmpeg -version; ")


    ssh_exec_cmd_demo(testcmd_ytdlp_002())

    ssh_exec_cmd_demo(testcmd_ytdlp_003())

    if (false)
        ssh_exec_cmd_demo(
            """
        
set -m        
# 当脚本接收到 EXIT, HUP, INT, TERM 等信号时，杀死所有子进程
trap 'kill $(jobs -p) 2>/dev/null' EXIT HUP INT TERM

# 在后台启动你的程序
echo abc
sleep 100s
    
        
    """.trimIndent()
        )

    if (false)
        ssh_exec_cmd_demo(
            """
        
set -m        
# 当脚本接收到 EXIT, HUP, INT, TERM 等信号时，杀死所有子进程
trap 'kill $(jobs -p) 2>/dev/null' EXIT HUP INT TERM

# 在后台启动你的程序
echo abc
sleep 100s &

# 等待程序运行结束
wait        
        
    """.trimIndent()
        )

    if (false)
        ssh_exec_cmd_demo(
            gen_test_ytdlp_cmd_20260101(
                cmdDir = app_ssh_cmddir(),
                outputDir = remoteDataDir,
                url = ytb_url_ctt_Wft4,
                limitrate = "30K"
            ).let {
                """
                    
set -m        
# 当脚本接收到 EXIT, HUP, INT, TERM 等信号时，杀死所有子进程
trap 'kill $(jobs -p) 2>/dev/null' EXIT HUP INT TERM

# 在后台启动你的程序
echo abc                    
                    
$it &

wait
                """.trimIndent()
            }
        )

    if (true)
        ssh_exec_cmd_demo(
            gen_test_ytdlp_cmd_20260101(
                cmdDir = app_ssh_cmddir(),
                outputDir = remoteDataDir,
                url = ytb_url_ctt_Wft4,
                limitrate = "300K"
            ).let {
                """
               
pkill -u dknova -f yt-dlp 2>/dev/null || true
                    
$it
                """.trimIndent()
            }
        )

    AT3._tmp_dir = File("/tmp")
    val cr = CmdRunnerIfc.defaultCmdRunner
    val pr = cr.run_process_b("ls $localClientDir -R -lh")
    println(pr.stdout)



    return


//    AT3._tmp_dir = File("/tmp")
//    val cr = ICmdRunner.defaultCmdRunner
//    val pr = cr.run_process_b("ls /tmp/client -R -lh")
//    println(pr.stdout)


}


fun testcmd_ytdlp_002(): String {
    return """
        
/home/dknova/.local/bin/yt-dlp \
    --no-progress --ignore-config --continue --no-cache-dir --windows-filenames  --cookies-from-browser firefox --socket-timeout 120 --limit-rate 204K --retries 20  \
     \
     \
     --proxy "" \
    --part --max-filesize 500M --write-description --write-info-json   \
 --output "/home/dknova/takahome_server/remote-data/%(id)s/[%(playlist_index)s]-%(title).60s.[%(id)s].%(ext)s"   \
--format "bestvideo*[ext=mp4][filesize<=500M]+bestaudio[ext=m4a][filesize<=500M]/best[ext=mp4][filesize<=500M]"  \
 --format-sort "res:480"  \
--write-thumbnail --convert-thumbnails webp \
    "https://www.youtube.com/watch?v=zps11q5quSw"         
        
        
    """.trimIndent()
}

fun testcmd_ytdlp_003(): String {
    return """
        

/home/dknova/.local/bin/yt-dlp \
    --no-progress --ignore-config --continue --no-cache-dir --windows-filenames  --cookies-from-browser firefox --socket-timeout 120 --limit-rate 204K --retries 20  \
     \
     \
     --proxy "" \
    --part --max-filesize 3000M --write-description --write-info-json   \
 --output "/home/dknova/takahome_server/remote-data/%(id)s/[%(playlist_index)s]-%(title).60s.[%(id)s].%(ext)s"   \
--format "bestvideo*[ext=mp4][filesize<=3000M]+bestaudio[ext=m4a][filesize<=3000M]/best[ext=mp4][filesize<=3000M]"  \
 --format-sort "res:480"  \
--write-thumbnail --convert-thumbnails webp \
    "https://www.youtube.com/watch?v=gf6v59c5yuY"

        
    """.trimIndent()
}


val ytb_url_ctt_Wft4 = "https://www.youtube.com/watch?v=-Wft4acmHNA"
fun gen_test_ytdlp_cmd_20260101(
    cmdDir: String = "./yt-dlp",
    outputDir: String,
    url: String,
    proxy: String = "",
    limitrate: String = "300K"
): String {

    /*
    "https://www.youtube.com/watch?v=-Wft4acmHNA"

     */

    val cmd = """
$cmdDir \
--no-progress --ignore-config --continue --no-cache-dir --windows-filenames  \
--cookies-from-browser firefox --socket-timeout 120 --limit-rate $limitrate --retries 20  \
\
\
--proxy "$proxy" \
--part --max-filesize 3000M --write-description --write-info-json   \
--output "$outputDir/%(id)s/[%(playlist_index)s]-%(title).60s.[%(id)s].%(ext)s"   \
--format "bestvideo*[ext=mp4][filesize<=3000M]+bestaudio[ext=m4a][filesize<=3000M]/best[ext=mp4][filesize<=3000M]"  \
--format-sort "res:480"  \
--write-thumbnail --convert-thumbnails webp \
"$url"    
    
    
    
""".trimIndent()

    /*

yt-dlp \
--no-progress --ignore-config --continue --no-cache-dir --windows-filenames  \
--cookies-from-browser firefox --socket-timeout 120 --limit-rate 20K --retries 20  \
\
\
--proxy "" \
--part --max-filesize 3000004123 --write-description --write-info-json   \
--output "~/ytdlp-out/%(id)s/[%(playlist_index)s]-%(title).60s.[%(id)s].%(ext)s"   \
--format "bestvideo*[ext=mp4][filesize<=3000M]+bestaudio[ext=m4a][filesize<=3000M]/best[ext=mp4][filesize<=3000M]"  \
--format-sort "res:480"  \
--write-thumbnail --convert-thumbnails webp \
"https://www.youtube.com/watch?v=-Wft4acmHNA"

     */

    return cmd

}

fun ssh_cmd_清理过期文件(dir: File, n: Int = 1): String {
    /*
用find删除目录内 size> 1M的 mtime超过1天的数据



#删除目录内的空目录 这个也是存在问题的
#find "$dir" -type d -empty -delete

 */
    return """
        
#删除目录内  mtime>1天 的文件
find "$dir" -type f -mtime +$n -delete || true

    
        
        
    """.trimIndent().trim()
}

val bashScriptSshKillProcess: String
    get() {
        val uOpt = appSshParams?.username?.let { " -u $it " } ?: ""
        return """
echo            
pkill $uOpt -f yt-dlp 1>/dev/null 2>/dev/null || true 
sleep 2s
echo
""".trimIndent().trim()

        /*

        # 只匹配当前用户的进程
        pkill -u $USER -f "1231231"

        # 或指定用户名
        pkill -u username -f "1231231"

        # 先查看要杀的进程
        pgrep -u $USER -f "1231231"

        pkill -u "$username" -f "$pattern" 2>/dev/null || true

         */

    }

